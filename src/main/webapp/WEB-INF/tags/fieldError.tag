<%--
  입력 칸 하나의 검증 오류 문구. 사용법: <ui:fieldError field="title"/>
  Controller의 BindingResult는 요청 속성 "org.springframework.validation.BindingResult.form" 에 들어 있다.
--%>
<%@ tag pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="field" required="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="br" value="${requestScope['org.springframework.validation.BindingResult.form']}"/>
<c:if test="${br != null and br.hasFieldErrors(field)}">
    <p class="error"><c:out value="${br.getFieldError(field).defaultMessage}"/></p>
</c:if>
