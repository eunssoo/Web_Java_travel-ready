package com.travelready.controller;

import java.sql.SQLException;

import com.travelready.service.TravelService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public final class TravelDeleteController implements Controller {
    private final TravelService travelService;
    private final TravelDetailController detail;

    public TravelDeleteController(TravelService travelService, TravelDetailController detail) {
        this.travelService = travelService;
        this.detail = detail;
    }

    @Override
    public String handleRequest(HttpServletRequest request, HttpServletResponse response) {
        long travelNo = TravelRequest.readNumber(request.getParameter("travelNo"));
        if (travelNo == 0) {
            return TravelRequest.showError(request, response, HttpServletResponse.SC_BAD_REQUEST, "여행 번호를 확인해 주세요.");
        }

        try {
            if (travelService.delete(TravelRequest.memberId(request), travelNo)) {
                return "redirect:/travel/list.do";
            }
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        } catch (SQLException e) {
            request.getServletContext().log("여행 삭제 실패", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
        request.setAttribute("deleteError", "여행을 삭제하지 못했습니다.");
        return detail.showDetail(request, response, travelNo);
    }
}
