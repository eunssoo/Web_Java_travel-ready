<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <title>여행 수정 | TravelReady</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/layout.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/board.css">
</head>
<body>
    <header>
        <jsp:include page="/include/topMenu.jsp" />
    </header>
    <main>
        <h1>여행 수정</h1>
        <c:if test="${not empty requestScope.saveError}">
            <p role="alert"><c:out value="${requestScope.saveError}" /></p>
        </c:if>

        <c:url var="detailUrl" value="/travel/detail.do">
            <c:param name="travelNo" value="${requestScope.travelNo}" />
        </c:url>
        <c:set var="travelTypeGuide" value="여행 유형을 변경해도 기존 체크리스트는 유지됩니다." />
        <form method="post" action="${pageContext.request.contextPath}/travel/update.do">
            <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
            <input type="hidden" name="travelNo" value="${requestScope.travelNo}">
            <%@ include file="fields.jspf" %>
            <button type="submit">저장</button>
            <a href="<c:out value='${detailUrl}' />">취소</a>
        </form>
    </main>
    <footer>
        <jsp:include page="/include/footer.jsp" />
    </footer>
</body>
</html>
