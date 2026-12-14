<%@ page pageEncoding="UTF-8" %>
<%@ include file="start.jspf" %>
<h1>내 다른 여행에서 가져오기</h1>
<p>저장할 여행 · <a href="${pageContext.request.contextPath}/travel/detail.do?travelNo=${travel.travelNo}"><c:out value="${travel.title}"/></a></p>
<c:if test="${trips.size() lt 2}"><p>준비물을 가져올 다른 여행이 없습니다.</p></c:if>
<form method="get">
    <input type="hidden" name="travelNo" value="${travel.travelNo}">
    <label>원본 여행
        <select name="source" required>
            <option value="">여행 선택</option>
            <c:forEach var="trip" items="${trips}">
                <c:if test="${trip.travelNo ne travel.travelNo}">
                    <option value="${trip.travelNo}" ${origin.travelNo eq trip.travelNo ? 'selected' : ''}><c:out value="${trip.title}"/> · ${trip.startDate} (#${trip.travelNo})</option>
                </c:if>
            </c:forEach>
        </select>
    </label>
    <button>준비물 보기</button>
</form>
<c:if test="${not empty origin}">
    <h2><c:out value="${origin.title}"/></h2>
    <form method="post" action="${pageContext.request.contextPath}/checklist/copy.do">
        <input type="hidden" name="travelNo" value="${travel.travelNo}">
        <input type="hidden" name="source" value="${origin.travelNo}">
        <%@ include file="items.jspf" %>
        <c:if test="${not empty items}"><button>중복을 제외하고 미완료로 가져오기</button></c:if>
    </form>
</c:if>
<%@ include file="end.jspf" %>
