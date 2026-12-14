package com.travelready.controller;

import java.sql.SQLException;

import com.travelready.service.TravelService;
import com.travelready.service.TravelValidationException;
import com.travelready.util.CsrfToken;
import com.travelready.vo.TravelType;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public final class TravelWriteController {
    private final TravelService travelService;

    public TravelWriteController(TravelService travelService) {
        this.travelService = travelService;
    }

    public String showForm(HttpServletRequest request, HttpServletResponse response) {
        CsrfToken.getOrCreate(request.getSession(false));
        request.setAttribute("travelTypes", TravelType.values());
        return "/WEB-INF/views/travel/write.jsp";
    }

    public String submit(HttpServletRequest request, HttpServletResponse response) {
        String memberId = (String) request.getSession(false).getAttribute("loginMemberId");
        String title = request.getParameter("title");
        String destination = request.getParameter("destination");
        String startDate = request.getParameter("startDate");
        String endDate = request.getParameter("endDate");
        String travelType = request.getParameter("travelType");

        try {
            long travelNo = travelService.create(memberId, title, destination, startDate, endDate, travelType);
            return "redirect:/travel/detail.do?travelNo=" + travelNo;
        } catch (TravelValidationException e) {
            request.setAttribute("fieldErrors", e.getFieldErrors());
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        } catch (SQLException e) {
            request.getServletContext().log("여행 등록 실패", e);
            request.setAttribute("saveError", "여행을 등록하지 못했습니다. 잠시 후 다시 시도해 주세요.");
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }

        request.setAttribute("title", title);
        request.setAttribute("destination", destination);
        request.setAttribute("startDate", startDate);
        request.setAttribute("endDate", endDate);
        request.setAttribute("travelType", travelType);
        return showForm(request, response);
    }
}
