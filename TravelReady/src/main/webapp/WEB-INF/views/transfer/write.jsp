<%@ page pageEncoding="UTF-8" %>
<%@ include file="start.jspf" %>
<h1>준비물 공유하기</h1>
<p>원본 여행 · <c:out value="${travel.title}"/></p>
<p>제목, 국가, 도시와 선택한 준비물 이름이 모든 회원에게 공개됩니다. 원본 여행을 삭제해도 게시글은 남습니다.</p>
<form method="post" action="${pageContext.request.contextPath}/post/write.do">
    <input type="hidden" name="travelNo" value="${travel.travelNo}">
    <p><label>제목 <input name="title" required maxlength="80"></label></p>
    <p><label>국가 <input name="country" required maxlength="40"></label></p>
    <p><label>도시 <input name="city" required maxlength="60"></label></p>
    <%@ include file="items.jspf" %>
    <c:if test="${not empty items}"><button>선택 항목 공개하기</button></c:if>
</form>
<a href="${pageContext.request.contextPath}/travel/detail.do?travelNo=${travel.travelNo}">여행으로 돌아가기</a>
<%@ include file="end.jspf" %>
