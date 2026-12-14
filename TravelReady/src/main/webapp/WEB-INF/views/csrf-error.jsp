<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<!doctype html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <title>요청을 확인할 수 없습니다</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/layout.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/board.css">
</head>
<body>
    <main>
        <h1>요청을 확인할 수 없습니다.</h1>
        <p>페이지를 다시 열고 다시 시도해 주세요.</p>
        <a href="${pageContext.request.contextPath}/">메인으로</a>
    </main>
    <footer>
        <jsp:include page="/include/footer.jsp" />
    </footer>
</body>
</html>
