package com.santaescape.dto.api;

/**
 * [DTO / API 응답] 플레이 시작 결과. 게임은 이 playId를 기억했다가
 * 단계 통과와 게임 끝을 알릴 때 함께 보낸다.
 */
public record PlayStartResponse(Long playId) {
}
