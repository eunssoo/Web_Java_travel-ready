package com.travelready.controller;

import java.sql.SQLException;
import java.util.Map;

import com.travelready.service.MemberService;
import com.travelready.util.CsrfToken;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public final class MemberSignupController {
    private static final String VIEW = "/WEB-INF/views/member/signup.jsp";
    private final MemberService memberService;

    public MemberSignupController(MemberService memberService) {
        this.memberService = memberService;
    }

    public String showForm(HttpServletRequest request, HttpServletResponse response) {
        CsrfToken.getOrCreate(request.getSession());
        return VIEW;
    }

    public String submit(HttpServletRequest request, HttpServletResponse response) {
        String memberId = request.getParameter("memberId");
        String name = request.getParameter("name");
        String email = request.getParameter("email");

        try {
            Map<String, String> errors = memberService.signup(
                    memberId, request.getParameter("password"), name, email);
            if (errors.isEmpty()) {
                request.getSession().setAttribute("flashMessage", "회원가입이 완료되었습니다. 로그인해 주세요.");
                return "redirect:/member/login.do";
            }
            request.setAttribute("fieldErrors", errors);
        } catch (SQLException e) {
            request.getServletContext().log("회원가입 중 DB 처리에 실패했습니다.", e);
            request.setAttribute("error", "가입을 처리하지 못했습니다. 잠시 후 다시 시도해 주세요.");
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }

        request.setAttribute("memberId", memberId);
        request.setAttribute("name", name);
        request.setAttribute("email", email);
        return showForm(request, response);
    }
}
