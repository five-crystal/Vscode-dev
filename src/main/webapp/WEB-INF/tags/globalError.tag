<%--
  특정 칸이 아닌 폼 전체의 오류 문구 (예: "보기 3개는 모두 달라야 해요"). 사용법: <ui:globalError/>
--%>
<%@ tag pageEncoding="UTF-8" body-content="empty" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="br" value="${requestScope['org.springframework.validation.BindingResult.form']}"/>
<c:if test="${br != null and br.hasGlobalErrors()}">
    <c:forEach var="err" items="${br.globalErrors}">
        <p class="error box"><c:out value="${err.defaultMessage}"/></p>
    </c:forEach>
</c:if>
