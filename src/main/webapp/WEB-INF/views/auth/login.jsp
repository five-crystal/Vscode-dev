<%-- 로그인 화면. 폼 제출(POST /login)은 Spring Security가 처리한다. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="로그인"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<section class="narrow card">
    <h1>로그인</h1>
    <%-- 로그인 실패 시 SecurityConfig의 failureUrl("/login?error")로 돌아온다 --%>
    <c:if test="${param.error != null}">
        <p class="error box">아이디 또는 비밀번호가 올바르지 않아요.</p>
    </c:if>
    <form method="post" action="<c:url value='/login'/>">
        <ui:csrf/>
        <label>아이디 <input type="text" name="loginId" autocomplete="username" required autofocus></label>
        <label>비밀번호 <input type="password" name="password" autocomplete="current-password" required></label>
        <button type="submit" class="button wide">로그인</button>
    </form>
    <p class="muted">처음이신가요? <a href="<c:url value='/join'/>">회원가입</a></p>
</section>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
