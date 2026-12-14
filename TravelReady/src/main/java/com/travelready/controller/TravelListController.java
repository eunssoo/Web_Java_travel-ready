package com.travelready.controller;

import java.sql.SQLException;

import com.travelready.service.TravelService;
import com.travelready.util.CsrfToken;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public final class TravelListController implements Controller {
    private final TravelService travelService;

    public TravelListController(TravelService travelService) {
        this.travelService = travelService;
    }

    @Override
    public String handleRequest(HttpServletRequest request, HttpServletResponse response) {
        HttpSession session = request.getSession(false);
        String memberId = (String) session.getAttribute("loginMemberId");
        CsrfToken.getOrCreate(session);

        try {
            request.setAttribute("travels", travelService.list(memberId));
        } catch (SQLException e) {
            request.getServletContext().log("여행 목록 조회 실패", e);
            request.setAttribute("listError", "여행 목록을 불러오지 못했습니다.");
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }

        return "/WEB-INF/views/travel/list.jsp";
    }
}
