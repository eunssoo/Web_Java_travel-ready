package com.travelready.controller;

import java.sql.SQLException;

import com.travelready.service.TravelService;
import com.travelready.service.TravelValidationException;
import com.travelready.util.CsrfToken;
import com.travelready.vo.TravelType;
import com.travelready.vo.TravelVO;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public final class TravelUpdateController {
    private final TravelService travelService;

    public TravelUpdateController(TravelService travelService) {
        this.travelService = travelService;
    }

    public String showForm(HttpServletRequest request, HttpServletResponse response) {
        TravelVO travel = getOwnedTravel(request, response);
        if (travel == null) {
            return TravelRequest.ERROR_VIEW;
        }
        return showEdit(request, response, travel.getTravelNo(), travel.getTitle(), travel.getDestination(),
                travel.getStartDate().toString(), travel.getEndDate().toString(), travel.getTravelType().getCode());
    }

    public String submit(HttpServletRequest request, HttpServletResponse response) {
        TravelVO owned = getOwnedTravel(request, response);
        if (owned == null) {
            return TravelRequest.ERROR_VIEW;
        }

        long travelNo = owned.getTravelNo();
        String title = request.getParameter("title");
        String destination = request.getParameter("destination");
        String startDate = request.getParameter("startDate");
        String endDate = request.getParameter("endDate");
        String travelType = request.getParameter("travelType");

        try {
            if (travelService.update(TravelRequest.memberId(request), travelNo, title, destination,
                    startDate, endDate, travelType)) {
                return "redirect:" + TravelRequest.detailPath(travelNo);
            }
            return TravelRequest.showError(request, response, HttpServletResponse.SC_NOT_FOUND,
                    "여행을 찾을 수 없습니다.");
        } catch (TravelValidationException e) {
            request.setAttribute("fieldErrors", e.getFieldErrors());
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        } catch (SQLException e) {
            request.getServletContext().log("여행 수정 실패", e);
            if (getOwnedTravel(request, response) == null) {
                return TravelRequest.ERROR_VIEW;
            }
            request.setAttribute("saveError", "여행을 수정하지 못했습니다. 잠시 후 다시 시도해 주세요.");
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }

        return showEdit(request, response, travelNo, title, destination, startDate, endDate, travelType);
    }

    private TravelVO getOwnedTravel(HttpServletRequest request, HttpServletResponse response) {
        long travelNo = TravelRequest.readNumber(request.getParameter("travelNo"));
        if (travelNo == 0) {
            TravelRequest.showError(request, response, HttpServletResponse.SC_BAD_REQUEST, "여행 번호를 확인해 주세요.");
            return null;
        }

        try {
            TravelVO travel = travelService.getOwned(TravelRequest.memberId(request), travelNo);
            if (travel == null) {
                TravelRequest.showError(request, response, HttpServletResponse.SC_NOT_FOUND,
                        "여행을 찾을 수 없습니다.");
            }
            return travel;
        } catch (SQLException e) {
            request.getServletContext().log("수정할 여행 조회 실패", e);
            TravelRequest.showError(request, response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "여행 정보를 불러오지 못했습니다.");
            return null;
        }
    }

    private String showEdit(HttpServletRequest request, HttpServletResponse response, long travelNo, String title,
            String destination, String startDate, String endDate, String travelType) {
        CsrfToken.getOrCreate(request.getSession(false));
        request.setAttribute("travelNo", travelNo);
        request.setAttribute("title", title);
        request.setAttribute("destination", destination);
        request.setAttribute("startDate", startDate);
        request.setAttribute("endDate", endDate);
        request.setAttribute("travelType", travelType);
        request.setAttribute("travelTypes", TravelType.values());
        return "/WEB-INF/views/travel/edit.jsp";
    }
}
