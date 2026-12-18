<%-- 404 에러 화면. ViewExceptionHandler가 보여 준다. Model: message --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="페이지를 찾을 수 없어요"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<section class="narrow card empty">
    <h1>페이지를 찾을 수 없어요</h1>
    <p><c:out value="${message}"/></p>
    <a class="button" href="<c:url value='/boards'/>">내 게임 판으로</a>
</section>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
