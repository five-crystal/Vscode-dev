package com.santaescape.model;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * [Model] 게임 한 판의 플레이 기록.
 *
 * <p>아이가 시작 QR을 찍으면 한 줄이 생기고(startedAt),
 * 상자 안의 성공 QR을 찍으면 끝난 시각(finishedAt)이 채워진다.
 * 끝나지 않은 판은 finishedAt이 null이다.</p>
 */
public class PlayRecord {

    /** 기록 번호 (PK) */
    private Long id;
    /** 어느 게임 판을 플레이했는지 (FK → game_board.id) */
    private Long boardId;
    /** 난이도: together(함께) / easy(쉬움) / hard(어려움) */
    private String mode;
    private LocalDateTime startedAt;
    /** 끝난 시각. 아직 플레이 중이면 null */
    private LocalDateTime finishedAt;
    /** 이번 판에서 틀린 횟수 합계 */
    private int wrongCount;

    public PlayRecord() {
    }

    public PlayRecord(Long boardId, String mode, LocalDateTime startedAt) {
        this.boardId = boardId;
        this.mode = mode;
        this.startedAt = startedAt;
    }

    /** 끝까지 마친 판인지 */
    public boolean isFinished() {
        return finishedAt != null;
    }

    /**
     * 걸린 시간. 끝나지 않은 판은 null.
     * 계산은 모델이 스스로 하게 두어서, 화면과 통계가 같은 규칙을 쓰게 한다.
     */
    public Duration elapsed() {
        return isFinished() ? Duration.between(startedAt, finishedAt) : null;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getBoardId() { return boardId; }
    public void setBoardId(Long boardId) { this.boardId = boardId; }

    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }

    public LocalDateTime getStartedAt() { return startedAt; }
    public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }

    public LocalDateTime getFinishedAt() { return finishedAt; }
    public void setFinishedAt(LocalDateTime finishedAt) { this.finishedAt = finishedAt; }

    public int getWrongCount() { return wrongCount; }
    public void setWrongCount(int wrongCount) { this.wrongCount = wrongCount; }
}
