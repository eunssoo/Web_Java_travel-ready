package com.travelready.framework;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import com.travelready.controller.Controller;
import com.travelready.util.CsrfToken;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("*.do")
public final class DispatcherServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private static final Set<String> GUEST_ONLY = Set.of("/member/signup.do", "/member/login.do");
    private static final Set<String> LOGIN_REQUIRED = Set.of(
            "/checklist/copy.do",
            "/post/list.do", "/post/detail.do", "/post/write.do", "/post/copy.do",
            "/travel/list.do", "/travel/write.do", "/travel/detail.do",
            "/travel/update.do", "/travel/delete.do", "/member/logout.do", "/member/info.do",
            "/checklist/add.do", "/checklist/check.do", "/checklist/delete.do");

    private HandlerMapping mappings;

    @Override
    public void init() {
        mappings = new HandlerMapping();
    }

    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String path = request.getServletPath();
        Map<String, Controller> methods = mappings.getMethods(path);
        if (methods == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        String method = request.getMethod();
        Controller controller = methods.get(method);
        if (controller == null) {
            response.setHeader("Allow", String.join(", ", new TreeSet<>(methods.keySet())));
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }

        HttpSession session = request.getSession(false);
        boolean loggedIn = session != null && session.getAttribute("loginMemberId") != null;
        if (GUEST_ONLY.contains(path) || LOGIN_REQUIRED.contains(path)) {
            response.setHeader("Cache-Control", "no-store");
        }
        if (LOGIN_REQUIRED.contains(path) && !loggedIn) {
            redirectToGet(request, response, "/member/login.do");
            return;
        }
        if (GUEST_ONLY.contains(path) && loggedIn) {
            redirectToGet(request, response, "/travel/list.do");
            return;
        }

        // POST를 처리하기 전에 제출한 토큰을 기존 세션의 토큰과 비교한다.
        if ("POST".equals(method) && !CsrfToken.matches(session,
                request.getParameter("csrfToken"))) {
            response.setHeader("Cache-Control", "no-store");
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            request.getRequestDispatcher("/WEB-INF/views/csrf-error.jsp").forward(request, response);
            return;
        }

        String callPage = controller.handleRequest(request, response);
        if (callPage.startsWith("redirect:")) {
            redirectToGet(request, response, callPage.substring("redirect:".length()));
        } else {
            request.getRequestDispatcher(callPage).forward(request, response);
        }
    }

    private static void redirectToGet(HttpServletRequest request, HttpServletResponse response, String path) {
        response.setStatus(HttpServletResponse.SC_SEE_OTHER);
        response.setHeader("Location", request.getContextPath() + path);
    }
}
