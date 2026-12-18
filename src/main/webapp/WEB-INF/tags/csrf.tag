<%--
  CSRF 토큰 숨은 칸. POST 폼마다 <ui:csrf/> 한 줄을 넣는다.
  Spring Security가 요청마다 _csrf 값을 만들어 두고, 폼을 받을 때 같은 값인지 확인한다.
--%>
<%@ tag pageEncoding="UTF-8" body-content="empty" %>
<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
