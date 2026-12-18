package com.santaescape.dto.api;

import java.util.List;

/**
 * [DTO / API 응답] 게임(JS)이 시작할 때 받아 가는 판 설정.
 *
 * <p>모양을 예전 게임의 설정 객체와 똑같이 맞췄다.
 * 그래서 게임 쪽은 localStorage 대신 이 응답을 쓰기만 하면 된다.</p>
 *
 * <pre>
 * {
 *   "title": "우리 집 크리스마스",
 *   "rooms": [{"name":"거실","icon":"sofa"}, ...],
 *   "code": "123",
 *   "giftPlace": "피아노 의자 밑",
 *   "questions": [{"id":"Q1","before":"가는 말이 고와야","after":" 말이 곱다","answer":"오는","wrong":["가는","먹는"]}]
 * }
 * </pre>
 */
public record GameSettingsResponse(
        String title,
        List<Room> rooms,
        String code,
        String giftPlace,
        List<Quiz> questions
) {

    /** 공간 하나 */
    public record Room(String name, String icon) {
    }

    /** 빈칸 퀴즈 하나. 게임의 PROVERBS 데이터와 같은 모양이다. */
    public record Quiz(String id, String before, String after, String answer, List<String> wrong) {
    }
}
