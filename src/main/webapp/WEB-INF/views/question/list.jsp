<%-- 빈칸 퀴즈 목록. QuestionController.list() → Model: board, questions (List<QuestionResponse>) --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="빈칸 퀴즈"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<p class="crumbs"><a href="<c:url value='/boards'/>">내 게임 판</a> ›
    <a href="<c:url value='/boards/${board.id}'/>"><c:out value="${board.title}"/></a> ›</p>
<div class="page-head">
    <h1>빈칸 퀴즈</h1>
    <a class="button" href="<c:url value='/boards/${board.id}/questions/new'/>">+ 문제 추가</a>
</div>
<p class="muted">문제를 하나라도 만들면, 게임의 퀴즈 단계에서 기본 속담 대신 이 문제 중 하나가 나와요.</p>

<c:choose>
    <c:when test="${empty questions}">
        <div class="card empty"><p>아직 직접 만든 문제가 없어요. 기본 속담 문제로 진행돼요.</p></div>
    </c:when>
    <c:otherwise>
        <table class="table">
            <thead><tr><th>문제</th><th>오답 보기</th><th></th></tr></thead>
            <tbody>
            <c:forEach var="q" items="${questions}">
                <tr>
                    <td><c:out value="${q.preview}"/></td>
                    <td><c:out value="${q.wrong1}"/>, <c:out value="${q.wrong2}"/></td>
                    <td class="row-actions">
                        <a href="<c:url value='/boards/${board.id}/questions/${q.id}/edit'/>">고치기</a>
                        <form class="inline" method="post"
                              action="<c:url value='/boards/${board.id}/questions/${q.id}/delete'/>"
                              onsubmit="return confirm('이 문제를 지울까요?');">
                            <ui:csrf/>
                            <button type="submit" class="link danger">지우기</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
