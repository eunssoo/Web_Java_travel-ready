package com.travelready.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

final class TravelRequest {
    static final String ERROR_VIEW = "/WEB-INF/views/travel/error.jsp";

    private TravelRequest() {
    }

    static long readNumber(String value) {
        return value != null && value.matches("[0-9]{1,10}") ? Long.parseLong(value) : 0;
    }

    static String memberId(HttpServletRequest request) {
        return (String) request.getSession(false).getAttribute("loginMemberId");
    }

    static String detailPath(long travelNo) {
        return "/travel/detail.do?travelNo=" + travelNo;
    }

    static String showError(HttpServletRequest request, HttpServletResponse response, int status, String message) {
        response.setStatus(status);
        request.setAttribute("errorMessage", message);
        return ERROR_VIEW;
    }
}
