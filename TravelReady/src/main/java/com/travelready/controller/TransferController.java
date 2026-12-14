package com.travelready.controller;

import java.sql.SQLException;
import java.util.*;
import com.travelready.service.*;
import com.travelready.util.CsrfToken;
import com.travelready.vo.TravelVO;
import jakarta.servlet.http.*;

public final class TransferController {
    private final TravelService travels = new TravelService();
    private final ChecklistService checklist = new ChecklistService();
    private final TransferService service = new TransferService();

    private long number(HttpServletRequest req, String key) {
        long id = TravelRequest.readNumber(req.getParameter(key));
        if (id == 0) throw new IllegalArgumentException("번호를 확인해 주세요.");
        return id;
    }

    private Set<Long> selection(HttpServletRequest req) {
        Set<Long> ids = new HashSet<>();
        String[] values = req.getParameterValues("itemId");
        if (values != null) {
            for (String value : values) ids.add(TravelRequest.readNumber(value));
        }
        return ids;
    }

    private TravelVO owned(String member, long id) throws SQLException {
        TravelVO travel = travels.getOwned(member, id);
        if (travel == null) throw new IllegalArgumentException("내 여행을 찾을 수 없습니다.");
        return travel;
    }

    public String handle(HttpServletRequest req, HttpServletResponse res) {
        String member = TravelRequest.memberId(req);
        String path = req.getServletPath();
        CsrfToken.getOrCreate(req.getSession(false));
        try {
            if (path.equals("/post/list.do")) {
                String keyword = Objects.toString(req.getParameter("keyword"), "").strip();
                if (keyword.length() > 101) throw new IllegalArgumentException("검색어가 너무 깁니다.");
                req.setAttribute("keyword", keyword);
                req.setAttribute("posts", service.search(keyword));
                return "/WEB-INF/views/transfer/list.jsp";
            }
            if (path.equals("/post/detail.do")) {
                long no = number(req, "postNo");
                req.setAttribute("post", service.find(no));
                req.setAttribute("items", service.publicItems(no));
                req.setAttribute("trips", travels.list(member));
                return "/WEB-INF/views/transfer/detail.jsp";
            }
            long target = number(req, "travelNo");
            if (path.equals("/post/write.do")) {
                if ("POST".equals(req.getMethod())) {
                    long no = service.publish(member, target, selection(req), req.getParameter("title"),
                            req.getParameter("country"), req.getParameter("city"));
                    return "redirect:/post/detail.do?postNo=" + no;
                }
                req.setAttribute("travel", owned(member, target));
                req.setAttribute("items", checklist.listOwned(member, target));
                return "/WEB-INF/views/transfer/write.jsp";
            }
            if ("POST".equals(req.getMethod())) {
                boolean fromPost = path.equals("/post/copy.do");
                String result = service.copy(member, target, number(req, "source"), selection(req), fromPost);
                req.getSession().setAttribute("copyResult" + target, result);
                return "redirect:" + TravelRequest.detailPath(target);
            }
            req.setAttribute("travel", owned(member, target));
            req.setAttribute("trips", travels.list(member));
            if (req.getParameter("source") != null) {
                long source = number(req, "source");
                if (source == target) throw new IllegalArgumentException("다른 여행을 선택해 주세요.");
                req.setAttribute("origin", owned(member, source));
                req.setAttribute("items", checklist.listOwned(member, source));
            }
            return "/WEB-INF/views/transfer/copy.jsp";
        } catch (IllegalArgumentException e) {
            return TravelRequest.showError(req, res, 400, e.getMessage());
        } catch (SQLException e) {
            req.getServletContext().log("준비물 처리 실패", e);
            return TravelRequest.showError(req, res, 500, "준비물을 처리하지 못했습니다. DB 설정을 확인해 주세요.");
        }
    }
}
