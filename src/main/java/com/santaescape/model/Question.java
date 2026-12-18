package com.santaescape.model;

import java.time.LocalDateTime;

/**
 * [Model] 부모가 직접 만든 빈칸 퀴즈 문제.
 *
 * <p>게임의 퀴즈 단계는 "문장 앞부분 + [빈칸] + 문장 뒷부분"을 보여 주고
 * 보기 3개(정답 1 + 오답 2) 중에서 고르게 한다.</p>
 *
 * <pre>
 * 예) 앞: "가는 말이 고와야"  정답: "오는"  뒤: " 말이 곱다"
 *     오답1: "가는"  오답2: "먹는"
 *     → 화면: 가는 말이 고와야 [ ? ] 말이 곱다
 * </pre>
 *
 * <p>판에 직접 만든 문제가 있으면 게임은 기본 속담 대신 이 문제를 낸다.</p>
 */
public class Question {

    /** 문제 번호 (PK) */
    private Long id;
    /** 어느 게임 판의 문제인지 (FK → game_board.id) */
    private Long boardId;
    /** 빈칸 앞 문장 */
    private String beforeText;
    /** 빈칸에 들어갈 정답 */
    private String answer;
    /** 빈칸 뒤 문장 (없어도 된다) */
    private String afterText;
    /** 오답 보기 두 개 */
    private String wrong1;
    private String wrong2;
    private LocalDateTime createdAt;

    public Question() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getBoardId() { return boardId; }
    public void setBoardId(Long boardId) { this.boardId = boardId; }

    public String getBeforeText() { return beforeText; }
    public void setBeforeText(String beforeText) { this.beforeText = beforeText; }

    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }

    public String getAfterText() { return afterText; }
    public void setAfterText(String afterText) { this.afterText = afterText; }

    public String getWrong1() { return wrong1; }
    public void setWrong1(String wrong1) { this.wrong1 = wrong1; }

    public String getWrong2() { return wrong2; }
    public void setWrong2(String wrong2) { this.wrong2 = wrong2; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
