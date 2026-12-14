package com.travelready.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.travelready.dao.ChecklistDAO;
import com.travelready.dao.TravelDAO;
import com.travelready.util.ConnectionFactory;
import com.travelready.vo.TravelType;
import com.travelready.vo.TravelVO;

public final class TravelService {
    private final TravelDAO travelDAO = new TravelDAO();
    private final ChecklistDAO checklistDAO = new ChecklistDAO();

    public List<TravelVO> list(String memberId) throws SQLException {
        return travelDAO.findByMember(memberId);
    }

    public TravelVO getOwned(String memberId, long travelNo) throws SQLException {
        return travelDAO.findOwned(memberId, travelNo);
    }

    public long create(String memberId, String title, String destination, String start, String end,
            String type) throws TravelValidationException, SQLException {
        TravelVO form = validate(0, title, destination, start, end, type);

        List<String> defaults = switch (form.getTravelType()) {
            case DOMESTIC -> List.of("신분증", "충전기", "보조배터리", "의류", "세면도구");
            case OVERSEAS -> List.of("여권", "항공권 관련 준비", "환전", "여행자보험", "충전기", "어댑터");
        };

        // 두 DAO가 이 연결을 함께 사용해야 여행과 준비물을 함께 취소할 수 있다.
        try (Connection connection = ConnectionFactory.getConnection()) {
            connection.setAutoCommit(false);
            try {
                long travelNo = travelDAO.nextTravelNo(connection);
                TravelVO travel = new TravelVO(travelNo, form.getTitle(), form.getDestination(),
                        form.getStartDate(), form.getEndDate(), form.getTravelType());
                if (travelDAO.insert(connection, memberId, travel) != 1) {
                    throw new SQLException("여행 한 건을 저장하지 못했습니다.");
                }
                checklistDAO.insertDefaults(connection, travelNo, defaults);
                connection.commit();
                return travelNo;
            } catch (SQLException | RuntimeException failure) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackFailure) {
                    failure.addSuppressed(rollbackFailure);
                }
                throw failure;
            }
        }
    }

    public boolean update(String memberId, long travelNo, String title, String destination,
            String startDate, String endDate, String type) throws TravelValidationException, SQLException {
        TravelVO travel = validate(travelNo, title, destination, startDate, endDate, type);
        return travelDAO.updateOwned(memberId, travel) == 1;
    }

    public boolean delete(String memberId, long travelNo) throws SQLException {
        return travelDAO.deleteOwned(memberId, travelNo) == 1;
    }

    private TravelVO validate(long travelNo, String title, String destination, String start, String end,
            String type) throws TravelValidationException {
        Map<String, String> errors = new HashMap<>();
        String travelTitle = validateText(title, "title", "여행명은", 80, errors);
        String travelDestination = validateText(destination, "destination", "여행지는", 100, errors);
        LocalDate startDate = validateDate(start, "startDate", "출발일", errors);
        LocalDate endDate = validateDate(end, "endDate", "도착일", errors);
        if (startDate != null && endDate != null && endDate.isBefore(startDate)) {
            errors.put("endDate", "도착일은 출발일과 같거나 이후여야 합니다.");
        }

        TravelType travelType = null;
        try {
            travelType = TravelType.valueOf(type == null ? "" : type);
        } catch (IllegalArgumentException e) {
            errors.put("travelType", "국내여행 또는 해외여행을 선택해 주세요.");
        }
        if (!errors.isEmpty()) {
            throw new TravelValidationException(errors);
        }
        return new TravelVO(travelNo, travelTitle, travelDestination, startDate, endDate, travelType);
    }

    private String validateText(String input, String field, String label, int max, Map<String, String> errors) {
        String value = input == null ? "" : input.strip();
        if (value.isEmpty() || value.codePointCount(0, value.length()) > max) {
            errors.put(field, label + " 1~" + max + "자로 입력해 주세요.");
        }
        return value;
    }

    private LocalDate validateDate(String input, String field, String label, Map<String, String> errors) {
        if (input != null && input.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) {
            try {
                LocalDate date = LocalDate.parse(input);
                if (date.getYear() >= 1) {
                    return date;
                }
            } catch (DateTimeParseException e) {
                // 날짜 형식이 맞아도 현실에 없는 날짜는 아래에서 오류를 표시한다.
            }
        }

        errors.put(field, label + "을 올바르게 입력해 주세요.");
        return null;
    }
}
