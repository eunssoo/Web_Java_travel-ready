<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <title>내 여행 | TravelReady</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/layout.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/board.css">
</head>
<body>
    <header>
        <jsp:include page="/include/topMenu.jsp" />
    </header>
    <main>
        <h1>내 여행</h1>
        <p><c:out value="${sessionScope.loginMemberId}" />님</p>
        <p><a href="${pageContext.request.contextPath}/travel/write.do">여행 등록</a></p>

        <c:choose>
            <c:when test="${not empty requestScope.listError}">
                <p role="alert"><c:out value="${requestScope.listError}" /></p>
            </c:when>
            <c:when test="${empty requestScope.travels}">
                <p>등록한 여행이 없습니다.</p>
            </c:when>
            <c:otherwise>
                <table>
                    <thead>
                        <tr>
                            <th scope="col">여행명</th>
                            <th scope="col">여행지</th>
                            <th scope="col">여행 기간</th>
                            <th scope="col">여행 유형</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="travel" items="${requestScope.travels}">
                            <c:url var="detailUrl" value="/travel/detail.do">
                                <c:param name="travelNo" value="${travel.travelNo}" />
                            </c:url>
                            <tr>
                                <td><a href="<c:out value='${detailUrl}' />"><c:out value="${travel.title}" /></a></td>
                                <td><c:out value="${travel.destination}" /></td>
                                <td><c:out value="${travel.startDate}" /> ~ <c:out value="${travel.endDate}" /></td>
                                <td><c:out value="${travel.travelType.label}" /></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </c:otherwise>
        </c:choose>
    </main>
    <footer>
        <jsp:include page="/include/footer.jsp" />
    </footer>
</body>
</html>
