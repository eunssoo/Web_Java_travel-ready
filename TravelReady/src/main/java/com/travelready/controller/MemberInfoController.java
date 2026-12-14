package com.travelready.controller;

import java.sql.SQLException;

import com.travelready.service.MemberService;
import com.travelready.util.CsrfToken;
import com.travelready.vo.MemberVO;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public final class MemberInfoController implements Controller {
    private final MemberService memberService;

    public MemberInfoController(MemberService memberService) {
        this.memberService = memberService;
    }

    @Override
    public String handleRequest(HttpServletRequest request, HttpServletResponse response) {
        // DispatcherServlet에서 로그인 여부를 확인한 뒤 이 메서드를 호출한다.
        HttpSession session = request.getSession(false);
        String memberId = (String) session.getAttribute("loginMemberId");
        CsrfToken.getOrCreate(session);

        try {
            MemberVO profile = memberService.getProfile(memberId);
            if (profile == null) {
                showError(request, response, HttpServletResponse.SC_NOT_FOUND);
            } else {
                request.setAttribute("profile", profile);
            }
        } catch (SQLException e) {
            request.getServletContext().log("회원 정보 조회 실패", e);
            showError(request, response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }

        return "/WEB-INF/views/member/info.jsp";
    }

    private void showError(HttpServletRequest request, HttpServletResponse response, int status) {
        response.setStatus(status);
        request.setAttribute("profileError", "회원 정보를 불러오지 못했습니다.");
    }
}
