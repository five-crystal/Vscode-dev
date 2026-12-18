<%-- 회원가입 화면. AuthController.joinForm() / join() --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="회원가입"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<section class="narrow card">
    <h1>회원가입</h1>
    <%-- 입력값은 fn:escapeXml로 감싸서 HTML로 해석되지 않게 한다 (XSS 방어) --%>
    <form method="post" action="<c:url value='/join'/>">
        <ui:csrf/>
        <label>아이디 <small>영문 소문자와 숫자 4~20자</small>
            <input type="text" name="loginId" value="${fn:escapeXml(form.loginId)}" autocomplete="username" required>
        </label>
        <ui:fieldError field="loginId"/>

        <label>비밀번호 <small>8자 이상</small>
            <input type="password" name="password" autocomplete="new-password" required>
        </label>
        <ui:fieldError field="password"/>

        <label>비밀번호 확인
            <input type="password" name="passwordConfirm" autocomplete="new-password" required>
        </label>
        <ui:fieldError field="passwordConfirm"/>

        <label>이름 <small>화면에 보일 이름</small>
            <input type="text" name="nickname" value="${fn:escapeXml(form.nickname)}" required>
        </label>
        <ui:fieldError field="nickname"/>

        <button type="submit" class="button wide">가입하기</button>
    </form>
</section>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
