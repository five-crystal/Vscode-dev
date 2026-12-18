<%--
  빈칸 퀴즈 만들기 / 고치기. Model: board, form (QuestionForm), questionId (고치기일 때만)
  아래 미리보기는 입력하는 대로 게임 화면 모양을 보여 준다 (작은 자바스크립트).
--%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="editing" value="${not empty questionId}"/>
<c:set var="pageTitle" value="${editing ? '문제 고치기' : '문제 추가'}"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<p class="crumbs"><a href="<c:url value='/boards/${board.id}'/>"><c:out value="${board.title}"/></a> ›
    <a href="<c:url value='/boards/${board.id}/questions'/>">빈칸 퀴즈</a> ›</p>
<h1><c:out value="${pageTitle}"/></h1>

<c:set var="base" value="/boards/${board.id}/questions"/>
<c:url var="action" value="${editing ? base.concat('/').concat(questionId).concat('/edit') : base}"/>
<form class="card" method="post" action="${action}">
    <ui:csrf/>
    <ui:globalError/>

    <div class="quiz-preview" aria-live="polite">
        <span id="pv-before"></span> <span class="blank">[ ? ]</span><span id="pv-after"></span>
    </div>

    <label>빈칸 앞 문장 <small>예) 가는 말이 고와야</small>
        <input type="text" name="beforeText" id="beforeText" value="${fn:escapeXml(form.beforeText)}" maxlength="100" required>
    </label>
    <ui:fieldError field="beforeText"/>

    <label>빈칸 뒤 문장 <small>없으면 비워 두세요. 띄어쓰기가 필요하면 앞에 한 칸 띄워 주세요. 예) " 말이 곱다"</small>
        <input type="text" name="afterText" id="afterText" value="${fn:escapeXml(form.afterText)}" maxlength="100">
    </label>
    <ui:fieldError field="afterText"/>

    <div class="grid3">
        <label>정답 <input type="text" name="answer" value="${fn:escapeXml(form.answer)}" maxlength="20" required></label>
        <label>오답 1 <input type="text" name="wrong1" value="${fn:escapeXml(form.wrong1)}" maxlength="20" required></label>
        <label>오답 2 <input type="text" name="wrong2" value="${fn:escapeXml(form.wrong2)}" maxlength="20" required></label>
    </div>
    <ui:fieldError field="answer"/>
    <ui:fieldError field="wrong1"/>
    <ui:fieldError field="wrong2"/>

    <div class="actions">
        <button type="submit" class="button">저장</button>
        <a class="button ghost" href="<c:url value='${base}'/>">취소</a>
    </div>
</form>

<script>
    // 입력하는 대로 게임 화면에 보일 문장을 미리 보여 준다 (textContent라서 HTML이 해석되지 않는다)
    (function () {
        const before = document.getElementById('beforeText');
        const after = document.getElementById('afterText');
        const render = () => {
            document.getElementById('pv-before').textContent = before.value || '빈칸 앞 문장';
            document.getElementById('pv-after').textContent = after.value;
        };
        before.addEventListener('input', render);
        after.addEventListener('input', render);
        render();
    })();
</script>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
