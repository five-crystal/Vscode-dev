package com.santaescape.dto;

import com.santaescape.model.Question;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * [DTO] 빈칸 퀴즈 만들기 / 고치기 화면의 입력값.
 *
 * <p>"정답과 오답이 서로 달라야 한다" 같은 여러 칸을 함께 보는 규칙은
 * {@link #choicesAreDistinct()}로 확인한다.</p>
 */
public record QuestionForm(

        @NotBlank(message = "빈칸 앞 문장을 입력해 주세요.")
        @Size(max = 100, message = "100자 이내로 입력해 주세요.")
        String beforeText,

        @NotBlank(message = "정답을 입력해 주세요.")
        @Size(max = 20, message = "보기는 20자 이내로 입력해 주세요.")
        String answer,

        /* 빈칸 뒤 문장은 없어도 된다. 예) "티끌 모아 [태산]" */
        @Size(max = 100, message = "100자 이내로 입력해 주세요.")
        String afterText,

        @NotBlank(message = "오답 보기 1을 입력해 주세요.")
        @Size(max = 20, message = "보기는 20자 이내로 입력해 주세요.")
        String wrong1,

        @NotBlank(message = "오답 보기 2를 입력해 주세요.")
        @Size(max = 20, message = "보기는 20자 이내로 입력해 주세요.")
        String wrong2
) {

    public static QuestionForm empty() {
        return new QuestionForm("", "", "", "", "");
    }

    /** Model → DTO */
    public static QuestionForm from(Question q) {
        return new QuestionForm(q.getBeforeText(), q.getAnswer(), q.getAfterText(), q.getWrong1(), q.getWrong2());
    }

    /** 보기 3개(정답, 오답1, 오답2)가 모두 다른지 */
    public boolean choicesAreDistinct() {
        String a = strip(answer), w1 = strip(wrong1), w2 = strip(wrong2);
        return !a.equals(w1) && !a.equals(w2) && !w1.equals(w2);
    }

    /** DTO → Model */
    public void applyTo(Question q) {
        q.setBeforeText(strip(beforeText));
        q.setAnswer(strip(answer));
        q.setAfterText(afterText == null ? "" : afterText.stripTrailing());
        q.setWrong1(strip(wrong1));
        q.setWrong2(strip(wrong2));
    }

    private static String strip(String s) {
        return s == null ? "" : s.strip();
    }
}
