<%@ page pageEncoding="UTF-8" %>
<%@ include file="start.jspf" %>
<h1>체크리스트 공유 게시판</h1>
<p>내 여행 상세에서 준비물을 선택해 공유할 수 있습니다.</p>
<form method="get">
    <label>국가·도시 <input name="keyword" maxlength="101" placeholder="예) 일본 오사카" value="<c:out value='${keyword}'/>"></label>
    <button>검색</button>
    <a href="${pageContext.request.contextPath}/post/list.do">전체 보기</a>
</form>
<c:if test="${empty posts}"><p>표시할 게시글이 없습니다.</p></c:if>
<c:if test="${not empty posts}">
<table>
    <thead><tr><th>국가</th><th>도시</th><th>제목</th></tr></thead>
    <tbody>
    <c:forEach var="entry" items="${posts}">
        <tr>
            <td><c:out value="${entry.country}"/></td>
            <td><c:out value="${entry.city}"/></td>
            <td><a href="${pageContext.request.contextPath}/post/detail.do?postNo=${entry.postNo}"><c:out value="${entry.title}"/></a></td>
        </tr>
    </c:forEach>
    </tbody>
</table>
</c:if>
<%@ include file="end.jspf" %>
