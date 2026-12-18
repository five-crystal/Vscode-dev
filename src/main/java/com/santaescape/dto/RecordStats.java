package com.santaescape.dto;

/**
 * [DTO] 한 게임 판의 기록 통계 (기록 목록 화면 위쪽에 표시).
 *
 * @param totalPlays     시작한 판 수
 * @param finishedPlays  끝까지 마친 판 수
 * @param bestTime       가장 빨리 끝낸 시간. 마친 판이 없으면 "-"
 * @param averageWrong   마친 판의 평균 틀린 횟수 (소수 첫째 자리까지)
 */
public record RecordStats(int totalPlays, int finishedPlays, String bestTime, String averageWrong) {
}
