<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <title>내 정보 | TravelReady</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/layout.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/board.css">
</head>
<body>
    <header>
        <jsp:include page="/include/topMenu.jsp" />
    </header>
    <main>
        <h1>내 정보</h1>

        <c:choose>
            <c:when test="${not empty requestScope.profileError}">
                <p role="alert"><c:out value="${requestScope.profileError}" /></p>
            </c:when>
            <c:otherwise>
                <dl>
                    <dt>아이디</dt>
                    <dd><c:out value="${requestScope.profile.memberId}" /></dd>
                    <dt>이름</dt>
                    <dd><c:out value="${requestScope.profile.name}" /></dd>
                    <dt>이메일</dt>
                    <dd><c:out value="${requestScope.profile.email}" /></dd>
                </dl>
            </c:otherwise>
        </c:choose>
    </main>
    <footer>
        <jsp:include page="/include/footer.jsp" />
    </footer>
</body>
</html>
