<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<a class="brand" href="${pageContext.request.contextPath}/">TravelReady</a>
<nav aria-label="공통 메뉴">
    <a href="${pageContext.request.contextPath}/">홈</a>
    <c:choose>
        <c:when test="${empty sessionScope.loginMemberId}">
            <a href="${pageContext.request.contextPath}/member/login.do">로그인</a>
            <a href="${pageContext.request.contextPath}/member/signup.do">회원가입</a>
        </c:when>
        <c:otherwise>
            <a href="${pageContext.request.contextPath}/travel/list.do">내 여행</a>
            <a href="${pageContext.request.contextPath}/post/list.do">공유 게시판</a>
            <a href="${pageContext.request.contextPath}/member/info.do">내 정보</a>
            <form method="post" action="${pageContext.request.contextPath}/member/logout.do">
                <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
                <button type="submit">로그아웃</button>
            </form>
        </c:otherwise>
    </c:choose>
</nav>
