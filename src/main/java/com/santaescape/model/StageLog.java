package com.santaescape.model;

import java.time.LocalDateTime;

/**
 * [Model] 한 판 안에서 단계 하나를 통과한 기록.
 *
 * <p>게임 단계: find(과일 찾기) → collect(재료 모으기) → maze(미로)
 * → quiz(퀴즈) → lock(자물쇠). 단계를 통과할 때마다 한 줄씩 쌓인다.
 * 이 기록으로 "어느 단계에서 오래 걸렸는지"를 보여 줄 수 있다.</p>
 */
public class StageLog {

    private Long id;
    /** 어느 플레이 기록에 속하는지 (FK → play_record.id) */
    private Long playId;
    /** 단계 이름 (find / collect / maze / quiz / lock) */
    private String stage;
    /** 이 단계에서 틀린 횟수 */
    private int wrongCount;
    /** 이 단계를 통과한 시각 */
    private LocalDateTime clearedAt;

    public StageLog() {
    }

    public StageLog(Long playId, String stage, int wrongCount, LocalDateTime clearedAt) {
        this.playId = playId;
        this.stage = stage;
        this.wrongCount = wrongCount;
        this.clearedAt = clearedAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPlayId() { return playId; }
    public void setPlayId(Long playId) { this.playId = playId; }

    public String getStage() { return stage; }
    public void setStage(String stage) { this.stage = stage; }

    public int getWrongCount() { return wrongCount; }
    public void setWrongCount(int wrongCount) { this.wrongCount = wrongCount; }

    public LocalDateTime getClearedAt() { return clearedAt; }
    public void setClearedAt(LocalDateTime clearedAt) { this.clearedAt = clearedAt; }
}
