package com.travelready.service;

import java.sql.SQLException;
import java.util.List;

import com.travelready.dao.ChecklistDAO;
import com.travelready.vo.ChecklistVO;

public final class ChecklistService {
    private final ChecklistDAO checklistDAO = new ChecklistDAO();

    public List<ChecklistVO> listOwned(String memberId, long travelNo) throws SQLException {
        return checklistDAO.findByOwnedTravel(memberId, travelNo);
    }

    public boolean add(String memberId, long travelNo, String name)
            throws ChecklistValidationException, SQLException {
        String itemName = name == null ? "" : name.strip();
        if (itemName.isEmpty() || itemName.codePointCount(0, itemName.length()) > 60) {
            throw new ChecklistValidationException("준비물 이름을 1~60자로 입력해 주세요.");
        }
        return checklistDAO.insertOwned(memberId, travelNo, itemName) == 1;
    }

    public boolean setChecked(String memberId, long travelNo, long checkNo, String state)
            throws ChecklistValidationException, SQLException {
        if (!"0".equals(state) && !"1".equals(state)) {
            throw new ChecklistValidationException("준비물 완료 상태를 확인해 주세요.");
        }
        return checklistDAO.updateCheckedOwned(memberId, travelNo, checkNo, "1".equals(state)) == 1;
    }

    public boolean delete(String memberId, long travelNo, long checkNo) throws SQLException {
        return checklistDAO.deleteOwned(memberId, travelNo, checkNo) == 1;
    }
}
