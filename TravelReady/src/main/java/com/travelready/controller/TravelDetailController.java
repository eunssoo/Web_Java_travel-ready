package com.travelready.controller;

import java.sql.SQLException;
import java.util.List;

import com.travelready.service.ChecklistService;
import com.travelready.service.TravelService;
import com.travelready.util.CsrfToken;
import com.travelready.vo.ChecklistVO;
import com.travelready.vo.TravelVO;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public final class TravelDetailController implements Controller {
    private final TravelService travelService;
    private final ChecklistService checklistService;

    public TravelDetailController(TravelService travelService, ChecklistService checklistService) {
        this.travelService = travelService;
        this.checklistService = checklistService;
    }

    @Override
    public String handleRequest(HttpServletRequest request, HttpServletResponse response) {
        long travelNo = TravelRequest.readNumber(request.getParameter("travelNo"));
        if (travelNo == 0) {
            return TravelRequest.showError(request, response, HttpServletResponse.SC_BAD_REQUEST, "여행 번호를 확인해 주세요.");
        }
        return showDetail(request, response, travelNo);
    }

    String showDetail(HttpServletRequest request, HttpServletResponse response, long travelNo) {
        String memberId = TravelRequest.memberId(request);
        TravelVO travel;
        try {
            travel = travelService.getOwned(memberId, travelNo);
        } catch (SQLException e) {
            request.getServletContext().log("여행 상세 조회 실패", e);
            return TravelRequest.showError(request, response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "여행 정보를 불러오지 못했습니다.");
        }
        if (travel == null) {
            return TravelRequest.showError(request, response, HttpServletResponse.SC_NOT_FOUND, "여행을 찾을 수 없습니다.");
        }

        CsrfToken.getOrCreate(request.getSession(false));
        request.setAttribute("travel", travel);
        String key = "copyResult" + travelNo;
        request.setAttribute("copyResult", request.getSession().getAttribute(key));
        request.getSession().removeAttribute(key);
        try {
            List<ChecklistVO> items = checklistService.listOwned(memberId, travelNo);
            long completed = items.stream().filter(ChecklistVO::isChecked).count();
            request.setAttribute("items", items);
            request.setAttribute("completedCount", completed);
            request.setAttribute("totalCount", items.size());
        } catch (SQLException e) {
            request.getServletContext().log("준비물 목록 조회 실패", e);
            request.setAttribute("checklistError", "준비물 목록을 불러오지 못했습니다.");
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
        return "/WEB-INF/views/travel/detail.jsp";
    }
}
