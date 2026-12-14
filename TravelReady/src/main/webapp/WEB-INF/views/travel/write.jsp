<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <title>여행 등록 | TravelReady</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/layout.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/board.css">
</head>
<body>
    <header>
        <jsp:include page="/include/topMenu.jsp" />
    </header>
    <main>
        <h1>여행 등록</h1>
        <c:if test="${not empty requestScope.saveError}">
            <p role="alert"><c:out value="${requestScope.saveError}" /></p>
        </c:if>

        <c:set var="travelTypeGuide" value="선택한 여행 유형에 맞춰 기본 준비물이 추가됩니다." />
        <form method="post" action="${pageContext.request.contextPath}/travel/write.do">
            <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
            <%@ include file="fields.jspf" %>
            <button type="submit">등록</button>
            <a href="${pageContext.request.contextPath}/travel/list.do">취소</a>
        </form>
    </main>
    <footer>
        <jsp:include page="/include/footer.jsp" />
    </footer>
</body>
</html>
