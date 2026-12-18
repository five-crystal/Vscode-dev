<%-- 플레이 기록 목록. PlayRecordController.list() → Model: board, stats (RecordStats), records (List<PlayRecordSummary>) --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="플레이 기록"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<p class="crumbs"><a href="<c:url value='/boards'/>">내 게임 판</a> ›
    <a href="<c:url value='/boards/${board.id}'/>"><c:out value="${board.title}"/></a> ›</p>
<h1>플레이 기록</h1>

<section class="stats">
    <div class="card stat"><span class="label">시작한 판</span><span class="value">${stats.totalPlays}</span></div>
    <div class="card stat"><span class="label">끝까지 마친 판</span><span class="value">${stats.finishedPlays}</span></div>
    <div class="card stat"><span class="label">최고 기록</span><span class="value">${stats.bestTime}</span></div>
    <div class="card stat"><span class="label">평균 틀린 횟수</span><span class="value">${stats.averageWrong}</span></div>
</section>

<c:choose>
    <c:when test="${empty records}">
        <div class="card empty"><p>아직 기록이 없어요. 아이가 게임 링크로 시작 QR을 찍으면 여기에 쌓여요.</p></div>
    </c:when>
    <c:otherwise>
        <table class="table">
            <thead><tr><th>시작</th><th>난이도</th><th>걸린 시간</th><th>틀린 횟수</th><th></th></tr></thead>
            <tbody>
            <c:forEach var="r" items="${records}">
                <tr>
                    <td>${r.startedAt}</td>
                    <td>${r.modeLabel}</td>
                    <td>
                        <c:choose>
                            <c:when test="${r.finished}">${r.elapsed}</c:when>
                            <c:otherwise><span class="badge">진행 중</span></c:otherwise>
                        </c:choose>
                    </td>
                    <td>${r.wrongCount}</td>
                    <td><a href="<c:url value='/boards/${board.id}/records/${r.id}'/>">단계별 보기</a></td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
