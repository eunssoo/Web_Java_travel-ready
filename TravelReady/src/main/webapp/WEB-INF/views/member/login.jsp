<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <title>로그인 | TravelReady</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/layout.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/board.css">
</head>
<body>
    <header>
        <jsp:include page="/include/topMenu.jsp" />
    </header>
    <main>
        <h1>로그인</h1>
        <c:if test="${not empty requestScope.notice}">
            <p role="status"><c:out value="${requestScope.notice}" /></p>
        </c:if>
        <c:if test="${not empty requestScope.error}">
            <p role="alert"><c:out value="${requestScope.error}" /></p>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/member/login.do">
            <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
            <p>
                <label for="memberId">아이디</label><br>
                <input id="memberId" name="memberId" autocomplete="username" required
                       value="<c:out value='${requestScope.memberId}' />">
            </p>
            <p>
                <label for="password">비밀번호</label><br>
                <input type="password" id="password" name="password" autocomplete="current-password" required>
            </p>
            <button type="submit">로그인</button>
        </form>
    </main>
    <footer>
        <jsp:include page="/include/footer.jsp" />
    </footer>
</body>
</html>
