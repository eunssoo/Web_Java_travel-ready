<%@ page pageEncoding="UTF-8" %>
<%@ include file="start.jspf" %>
<h1><c:out value="${post.title}"/></h1>
<p><c:out value="${post.country}"/> · <c:out value="${post.city}"/></p>
<form method="post" action="${pageContext.request.contextPath}/post/copy.do">
    <input type="hidden" name="source" value="${post.postNo}">
    <%@ include file="items.jspf" %>
    <c:if test="${empty trips}"><p>가져오려면 <a href="${pageContext.request.contextPath}/travel/write.do">내 여행을 먼저 등록</a>해 주세요.</p></c:if>
    <c:if test="${not empty trips}">
        <label>저장할 내 여행
            <select name="travelNo" required>
                <option value="">여행 선택</option>
                <c:forEach var="trip" items="${trips}">
                    <option value="${trip.travelNo}"><c:out value="${trip.title}"/> · ${trip.startDate} (#${trip.travelNo})</option>
                </c:forEach>
            </select>
        </label>
        <button>중복을 제외하고 미완료로 가져오기</button>
    </c:if>
</form>
<p><a href="${pageContext.request.contextPath}/post/list.do">게시판 목록</a></p>
<%@ include file="end.jspf" %>
