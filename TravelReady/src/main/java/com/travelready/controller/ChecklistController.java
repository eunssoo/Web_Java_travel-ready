package com.travelready.controller;

import java.sql.SQLException;

import com.travelready.service.ChecklistService;
import com.travelready.service.ChecklistValidationException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public final class ChecklistController {
    private final ChecklistService checklistService;
    private final TravelDetailController detail;

    public ChecklistController(ChecklistService checklistService, TravelDetailController detail) {
        this.checklistService = checklistService;
        this.detail = detail;
    }

    public String add(HttpServletRequest request, HttpServletResponse response) {
        String itemName = request.getParameter("itemName");
        request.setAttribute("itemName", itemName);
        return change(request, response, "추가",
                (memberId, travelNo) -> checklistService.add(memberId, travelNo, itemName));
    }

    public String setChecked(HttpServletRequest request, HttpServletResponse response) {
        return change(request, response, "상태 변경", (memberId, travelNo) ->
                checklistService.setChecked(memberId, travelNo, readCheckNo(request), request.getParameter("isChecked")));
    }

    public String delete(HttpServletRequest request, HttpServletResponse response) {
        return change(request, response, "삭제",
                (memberId, travelNo) -> checklistService.delete(memberId, travelNo, readCheckNo(request)));
    }

    private String change(HttpServletRequest request, HttpServletResponse response, String action, Mutation mutation) {
        long travelNo = TravelRequest.readNumber(request.getParameter("travelNo"));
        if (travelNo == 0) {
            return TravelRequest.showError(request, response, HttpServletResponse.SC_BAD_REQUEST, "여행 번호를 확인해 주세요.");
        }

        try {
            if (mutation.apply(TravelRequest.memberId(request), travelNo)) {
                return "redirect:" + TravelRequest.detailPath(travelNo);
            }
            request.setAttribute("checklistActionError", "선택한 여행 또는 준비물을 찾을 수 없습니다.");
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        } catch (ChecklistValidationException e) {
            request.setAttribute("checklistActionError", e.getMessage());
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        } catch (SQLException e) {
            request.getServletContext().log("준비물 " + action + " 실패", e);
            request.setAttribute("checklistActionError", "준비물 " + action + "에 실패했습니다.");
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
        return detail.showDetail(request, response, travelNo);
    }

    private long readCheckNo(HttpServletRequest request) throws ChecklistValidationException {
        long checkNo = TravelRequest.readNumber(request.getParameter("checkNo"));
        if (checkNo == 0) {
            throw new ChecklistValidationException("준비물 번호를 확인해 주세요.");
        }
        return checkNo;
    }

    @FunctionalInterface
    private interface Mutation {
        boolean apply(String memberId, long travelNo) throws ChecklistValidationException, SQLException;
    }
}
