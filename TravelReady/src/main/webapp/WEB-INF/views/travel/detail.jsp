<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <title>여행 상세 | TravelReady</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/layout.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/board.css">
</head>
<body>
    <header>
        <jsp:include page="/include/topMenu.jsp" />
    </header>
    <main>
        <c:set var="travel" value="${requestScope.travel}" />
        <h1><c:out value="${travel.title}" /></h1>
        <dl>
            <dt>여행지</dt>
            <dd><c:out value="${travel.destination}" /></dd>
            <dt>여행 기간</dt>
            <dd><c:out value="${travel.startDate}" /> ~ <c:out value="${travel.endDate}" /></dd>
            <dt>여행 유형</dt>
            <dd><c:out value="${travel.travelType.label}" /></dd>
        </dl>

        <c:url var="editUrl" value="/travel/update.do">
            <c:param name="travelNo" value="${travel.travelNo}" />
        </c:url>
        <p><a href="<c:out value='${editUrl}' />">여행 수정</a></p>
        <form method="post" action="${pageContext.request.contextPath}/travel/delete.do"
              onsubmit="return confirm('여행을 삭제하면 준비물도 함께 삭제됩니다. 삭제할까요?');">
            <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
            <input type="hidden" name="travelNo" value="${travel.travelNo}">
            <button type="submit">여행 삭제</button>
        </form>
        <c:if test="${not empty requestScope.deleteError}">
            <p role="alert"><c:out value="${requestScope.deleteError}" /></p>
        </c:if>

        <section aria-labelledby="checklist-title">
            <h2 id="checklist-title">준비물</h2>
            <p><a href="${pageContext.request.contextPath}/checklist/copy.do?travelNo=${travel.travelNo}">내 다른 여행에서 가져오기</a></p>
            <p><a href="${pageContext.request.contextPath}/post/write.do?travelNo=${travel.travelNo}">준비물 선택해 공유하기</a></p>
            <c:if test="${not empty copyResult}"><p role="status"><c:out value="${copyResult}"/></p></c:if>
            <c:if test="${not empty requestScope.checklistActionError}">
                <p role="alert"><c:out value="${requestScope.checklistActionError}" /></p>
            </c:if>
            <c:if test="${empty requestScope.checklistError}">
                <p>완료 ${requestScope.completedCount} / 전체 ${requestScope.totalCount}</p>
            </c:if>
            <c:choose>
                <c:when test="${not empty requestScope.checklistError}">
                    <p role="alert"><c:out value="${requestScope.checklistError}" /></p>
                </c:when>
                <c:when test="${empty requestScope.items}">
                    <p>등록된 준비물이 없습니다.</p>
                </c:when>
                <c:otherwise>
                    <ul>
                        <c:forEach var="item" items="${requestScope.items}">
                            <li>
                                <c:out value="${item.itemName}" /> · ${item.checked ? '완료' : '미완료'}
                                <form method="post" action="${pageContext.request.contextPath}/checklist/check.do"
                                      style="display: inline;">
                                    <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
                                    <input type="hidden" name="travelNo" value="${travel.travelNo}">
                                    <input type="hidden" name="checkNo" value="${item.checkNo}">
                                    <input type="hidden" name="isChecked" value="${item.checked ? '0' : '1'}">
                                    <button type="submit">${item.checked ? '완료 취소' : '완료'}</button>
                                </form>
                                <form method="post" action="${pageContext.request.contextPath}/checklist/delete.do"
                                      style="display: inline;">
                                    <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
                                    <input type="hidden" name="travelNo" value="${travel.travelNo}">
                                    <input type="hidden" name="checkNo" value="${item.checkNo}">
                                    <button type="submit">삭제</button>
                                </form>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>

            <form method="post" action="${pageContext.request.contextPath}/checklist/add.do">
                <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
                <input type="hidden" name="travelNo" value="${travel.travelNo}">
                <label for="itemName">준비물 이름</label>
                <input id="itemName" name="itemName" required value="<c:out value='${requestScope.itemName}' />">
                <button type="submit">추가</button>
            </form>
        </section>
    </main>
    <footer>
        <jsp:include page="/include/footer.jsp" />
    </footer>
</body>
</html>
