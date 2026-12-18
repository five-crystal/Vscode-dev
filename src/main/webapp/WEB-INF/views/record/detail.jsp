<%-- 플레이 기록 상세. Model: board, record (PlayRecordSummary), stages (List<StageLogResponse>) --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="단계별 기록"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<p class="crumbs"><a href="<c:url value='/boards/${board.id}'/>"><c:out value="${board.title}"/></a> ›
    <a href="<c:url value='/boards/${board.id}/records'/>">플레이 기록</a> ›</p>
<h1>${record.startedAt} 플레이</h1>

<dl class="card facts">
    <dt>난이도</dt><dd>${record.modeLabel}</dd>
    <dt>걸린 시간</dt><dd>${record.finished ? record.elapsed : '아직 진행 중'}</dd>
    <dt>틀린 횟수</dt><dd>${record.wrongCount}번</dd>
</dl>

<c:choose>
    <c:when test="${empty stages}">
        <div class="card empty"><p>아직 통과한 단계가 없어요.</p></div>
    </c:when>
    <c:otherwise>
        <table class="table">
            <thead><tr><th>단계</th><th>걸린 시간</th><th>틀린 횟수</th></tr></thead>
            <tbody>
            <c:forEach var="s" items="${stages}" varStatus="st">
                <tr><td>${st.count}. ${s.stageLabel}</td><td>${s.spent}</td><td>${s.wrongCount}</td></tr>
            </c:forEach>
            </tbody>
        </table>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
