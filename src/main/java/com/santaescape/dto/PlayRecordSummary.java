package com.santaescape.dto;

import com.santaescape.model.GameMode;
import com.santaescape.model.PlayRecord;
import com.santaescape.support.TimeFormat;

/**
 * [DTO] 플레이 기록 목록의 한 줄.
 */
public record PlayRecordSummary(
        Long id,
        /* 난이도 한글 이름. 예) 함께 하기 */
        String modeLabel,
        String startedAt,
        boolean finished,
        /* 걸린 시간. 예) 12분 30초 (끝나지 않았으면 "-") */
        String elapsed,
        int wrongCount
) {

    public static PlayRecordSummary of(PlayRecord r) {
        return new PlayRecordSummary(r.getId(),
                GameMode.fromCode(r.getMode()).label(),
                TimeFormat.dateTime(r.getStartedAt()),
                r.isFinished(),
                TimeFormat.duration(r.elapsed()),
                r.getWrongCount());
    }
}
