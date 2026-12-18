<%-- 첫 화면 (로그인 전). HomeController.home() --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="환영해요"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<section class="hero">
    <h1>집 안이 방탈출 게임장이 돼요</h1>
    <p>QR 카드를 집 안 곳곳에 숨기고, 아이가 휴대폰으로 찍으며 문제를 풀어 자물쇠를 열어요.
        부모님은 여기서 게임 판을 만들고, 문제를 직접 내고, 아이의 기록을 볼 수 있어요.</p>
    <div class="actions">
        <a class="button" href="<c:url value='/join'/>">시작하기</a>
        <a class="button ghost" href="<c:url value='/login'/>">로그인</a>
    </div>
</section>

<section class="steps">
    <div class="card"><h3>1. 판 만들기</h3><p>공간 3곳의 이름, 자물쇠 비밀번호, 진짜 선물 위치를 정해요.</p></div>
    <div class="card"><h3>2. 문제 내기</h3><p>우리 아이에게 맞는 빈칸 퀴즈를 직접 만들어요.</p></div>
    <div class="card"><h3>3. 기록 보기</h3><p>몇 분 걸렸는지, 어느 단계에서 헤맸는지 확인해요.</p></div>
</section>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
