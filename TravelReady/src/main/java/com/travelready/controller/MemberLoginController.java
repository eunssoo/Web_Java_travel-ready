package com.travelready.controller;

import java.sql.SQLException;

import com.travelready.service.MemberService;
import com.travelready.util.CsrfToken;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public final class MemberLoginController {
    private static final String VIEW = "/WEB-INF/views/member/login.jsp";
    private final MemberService memberService;

    public MemberLoginController(MemberService memberService) {
        this.memberService = memberService;
    }

    public String showForm(HttpServletRequest request, HttpServletResponse response) {
        HttpSession session = request.getSession();
        CsrfToken.getOrCreate(session);

        synchronized (session) {
            request.setAttribute("notice", session.getAttribute("flashMessage"));
            session.removeAttribute("flashMessage");
        }

        return VIEW;
    }

    public String submit(HttpServletRequest request, HttpServletResponse response) {
        String memberId = request.getParameter("memberId");
        try {
            String authenticatedId = memberService.authenticate(memberId, request.getParameter("password"));
            if (authenticatedId != null) {
                HttpSession session = request.getSession();
                request.changeSessionId();
                CsrfToken.rotate(session);
                session.setAttribute("loginMemberId", authenticatedId);
                return "redirect:/travel/list.do";
            }
            request.setAttribute("error", "아이디 또는 비밀번호를 확인해 주세요.");
        } catch (SQLException e) {
            request.getServletContext().log("로그인 중 DB 조회에 실패했습니다.", e);
            request.setAttribute("error", "로그인을 처리하지 못했습니다. 잠시 후 다시 시도해 주세요.");
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }

        request.setAttribute("memberId", memberId);
        return VIEW;
    }
}
