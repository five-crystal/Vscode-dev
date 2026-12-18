<%-- 게임 판 상세. GameBoardController.detail() → Model: board (GameBoardResponse) --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="${board.title}"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<p class="crumbs"><a href="<c:url value='/boards'/>">내 게임 판</a> ›</p>
<div class="page-head">
    <h1><c:out value="${board.title}"/></h1>
    <a class="button ghost" href="<c:url value='/boards/${board.id}/edit'/>">고치기</a>
</div>

<%-- 아이 휴대폰에서 열 게임 링크 --%>
<c:url var="gameUrl" value="/game/"><c:param name="board" value="${board.shareCode}"/></c:url>
<section class="card highlight">
    <h2>게임 링크</h2>
    <p>아이 휴대폰에서 이 링크를 열어 주세요. 공유 코드: <strong class="code">${board.shareCode}</strong></p>
    <p><a class="button" href="${gameUrl}" target="_blank" rel="noopener">게임 열기</a></p>
</section>

<section class="card">
    <h2>게임 설정</h2>
    <ol class="room-steps">
        <c:forEach var="r" items="${board.rooms}">
            <li><span class="emoji">${r.emoji}</span> <strong><c:out value="${r.name}"/></strong>
                <span class="muted">— <c:out value="${r.role}"/></span></li>
        </c:forEach>
    </ol>
    <dl class="facts">
        <dt>자물쇠 비밀번호</dt><dd class="code">${board.lockCode}</dd>
        <dt>진짜 선물 위치</dt><dd><c:out value="${board.giftPlace}"/></dd>
        <dt>마지막 수정</dt><dd>${board.updatedAt}</dd>
    </dl>
</section>

<section class="menu-grid">
    <a class="card menu" href="<c:url value='/boards/${board.id}/questions'/>">
        <h3>✏️ 빈칸 퀴즈</h3><p>직접 만든 문제 ${board.questionCount}개</p>
    </a>
    <a class="card menu" href="<c:url value='/boards/${board.id}/records'/>">
        <h3>⏱️ 플레이 기록</h3><p>걸린 시간과 틀린 횟수</p>
    </a>
</section>

<form method="post" action="<c:url value='/boards/${board.id}/delete'/>"
      onsubmit="return confirm('이 판과 문제, 기록을 모두 지울까요?');">
    <ui:csrf/>
    <button type="submit" class="button danger">이 판 지우기</button>
</form>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
