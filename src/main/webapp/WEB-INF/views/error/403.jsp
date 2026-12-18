<%-- 403 에러 화면. ViewExceptionHandler가 보여 준다. Model: message --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="볼 수 없는 페이지예요"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<section class="narrow card empty">
    <h1>볼 수 없는 페이지예요</h1>
    <p><c:out value="${message}"/></p>
    <a class="button" href="<c:url value='/boards'/>">내 게임 판으로</a>
</section>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
