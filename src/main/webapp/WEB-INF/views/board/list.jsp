<%-- 내 게임 판 목록. GameBoardController.list() → Model: boards (List<GameBoardResponse>) --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="내 게임 판"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="page-head">
    <h1>내 게임 판</h1>
    <a class="button" href="<c:url value='/boards/new'/>">+ 새 판 만들기</a>
</div>

<c:choose>
    <c:when test="${empty boards}">
        <div class="card empty">
            <p>아직 만든 게임 판이 없어요.</p>
            <a class="button" href="<c:url value='/boards/new'/>">첫 판 만들기</a>
        </div>
    </c:when>
    <c:otherwise>
        <ul class="board-list">
            <c:forEach var="b" items="${boards}">
                <li class="card">
                    <a class="title" href="<c:url value='/boards/${b.id}'/>"><c:out value="${b.title}"/></a>
                    <p class="rooms">
                        <c:forEach var="r" items="${b.rooms}" varStatus="s">
                            ${r.emoji} <c:out value="${r.name}"/><c:if test="${not s.last}"> → </c:if>
                        </c:forEach>
                    </p>
                    <p class="muted">직접 만든 문제 ${b.questionCount}개 · 마지막 수정 ${b.updatedAt}</p>
                </li>
            </c:forEach>
        </ul>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
