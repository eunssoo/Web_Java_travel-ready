<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <title>회원가입 | TravelReady</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/layout.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/board.css">
</head>
<body>
    <header>
        <jsp:include page="/include/topMenu.jsp" />
    </header>
    <main>
        <h1>회원가입</h1>
        <c:if test="${not empty requestScope.error}">
            <p role="alert"><c:out value="${requestScope.error}" /></p>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/member/signup.do">
            <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">

            <p>
                <label for="memberId">아이디</label><br>
                <input id="memberId" name="memberId" autocomplete="username" required
                       value="<c:out value='${requestScope.memberId}' />" aria-describedby="id-guide">
                <br><small id="id-guide">영문, 숫자, 밑줄을 사용해 4~20자로 입력하세요. 영문 대문자는 소문자로 저장됩니다.</small>
            </p>
            <c:if test="${not empty requestScope.fieldErrors.memberId}">
                <p role="alert"><c:out value="${requestScope.fieldErrors.memberId}" /></p>
            </c:if>

            <p>
                <label for="password">비밀번호</label><br>
                <input type="password" id="password" name="password" autocomplete="new-password" required
                       aria-describedby="password-guide">
                <br><small id="password-guide">8~64자로 입력하세요. 공백만으로 만들 수 없습니다.</small>
            </p>
            <c:if test="${not empty requestScope.fieldErrors.password}">
                <p role="alert"><c:out value="${requestScope.fieldErrors.password}" /></p>
            </c:if>

            <p>
                <label for="name">이름</label><br>
                <input id="name" name="name" autocomplete="name" required
                       value="<c:out value='${requestScope.name}' />">
            </p>
            <c:if test="${not empty requestScope.fieldErrors.name}">
                <p role="alert"><c:out value="${requestScope.fieldErrors.name}" /></p>
            </c:if>

            <p>
                <label for="email">이메일</label><br>
                <input type="email" id="email" name="email" autocomplete="email" required
                       value="<c:out value='${requestScope.email}' />">
            </p>
            <c:if test="${not empty requestScope.fieldErrors.email}">
                <p role="alert"><c:out value="${requestScope.fieldErrors.email}" /></p>
            </c:if>

            <button type="submit">가입하기</button>
        </form>
    </main>
    <footer>
        <jsp:include page="/include/footer.jsp" />
    </footer>
</body>
</html>
