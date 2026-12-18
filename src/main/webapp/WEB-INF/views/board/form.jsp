<%--
  게임 판 만들기 / 고치기 화면 (한 JSP를 같이 쓴다).
  Model: form (GameBoardForm), roomIcons (RoomIcon[]), boardId (고치기일 때만)
--%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="editing" value="${not empty boardId}"/>
<c:set var="pageTitle" value="${editing ? '게임 판 고치기' : '새 게임 판'}"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<h1><c:out value="${pageTitle}"/></h1>

<c:url var="action" value="${editing ? '/boards/'.concat(boardId).concat('/edit') : '/boards'}"/>
<form class="card" method="post" action="${action}">
    <ui:csrf/>

    <label>판 이름
        <input type="text" name="title" value="${fn:escapeXml(form.title)}" maxlength="50" required>
    </label>
    <ui:fieldError field="title"/>

    <fieldset>
        <legend>공간 3곳</legend>
        <p class="muted">카드를 숨길 장소예요. 게임은 ① → ② → ③ 순서로 진행돼요.</p>

        <%-- 같은 모양의 칸이 3번 반복되므로 반복문으로 만든다. name은 room1Name, room2Name ... --%>
        <c:forEach var="i" begin="1" end="3">
            <c:set var="nameField" value="room${i}Name"/>
            <c:set var="iconField" value="room${i}Icon"/>
            <div class="room-row">
                <span class="room-no">${i == 1 ? '① 과일 찾기' : (i == 2 ? '② 재료·미로·퀴즈' : '③ 자물쇠 상자')}</span>
                <input type="text" name="${nameField}" value="${fn:escapeXml(form[nameField])}" maxlength="20" required>
                <select name="${iconField}">
                    <c:forEach var="icon" items="${roomIcons}">
                        <option value="${icon.code}" ${icon.code == form[iconField] ? 'selected' : ''}>${icon.emoji} ${icon.label}</option>
                    </c:forEach>
                </select>
            </div>
            <ui:fieldError field="${nameField}"/>
            <ui:fieldError field="${iconField}"/>
        </c:forEach>
    </fieldset>

    <label>자물쇠 비밀번호 <small>숫자 3자리. 실제 자물쇠도 이 번호로 맞춰 주세요.</small>
        <input type="text" name="lockCode" value="${fn:escapeXml(form.lockCode)}"
               inputmode="numeric" pattern="\d{3}" maxlength="3" required>
    </label>
    <ui:fieldError field="lockCode"/>

    <label>진짜 선물 위치 <small>게임을 마치면 아이에게 보여 줘요.</small>
        <input type="text" name="giftPlace" value="${fn:escapeXml(form.giftPlace)}" maxlength="100" required>
    </label>
    <ui:fieldError field="giftPlace"/>

    <div class="actions">
        <button type="submit" class="button">저장</button>
        <a class="button ghost" href="<c:url value='${editing ? "/boards/".concat(boardId) : "/boards"}'/>">취소</a>
    </div>
</form>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
