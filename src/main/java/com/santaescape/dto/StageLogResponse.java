package com.santaescape.dto;

/**
 * [DTO] 기록 상세 화면의 단계별 한 줄.
 *
 * @param stageLabel  단계 한글 이름. 예) 미로 탈출
 * @param wrongCount  이 단계에서 틀린 횟수
 * @param spent       이 단계에 걸린 시간 (이전 단계를 통과한 때부터). 예) 2분 10초
 */
public record StageLogResponse(String stageLabel, int wrongCount, String spent) {
}
