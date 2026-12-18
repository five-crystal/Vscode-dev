package com.santaescape.dto;

import com.santaescape.model.Question;

/**
 * [DTO] 문제 목록 화면에 보여 줄 값.
 * preview는 게임 화면에 보일 모습: "가는 말이 고와야 [오는] 말이 곱다"
 */
public record QuestionResponse(Long id, String preview, String answer, String wrong1, String wrong2) {

    public static QuestionResponse of(Question q) {
        String preview = q.getBeforeText() + " [" + q.getAnswer() + "]" + q.getAfterText();
        return new QuestionResponse(q.getId(), preview, q.getAnswer(), q.getWrong1(), q.getWrong2());
    }
}
