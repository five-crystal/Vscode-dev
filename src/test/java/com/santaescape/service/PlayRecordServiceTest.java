package com.santaescape.service;

import com.santaescape.dto.GameBoardForm;
import com.santaescape.dto.MemberJoinForm;
import com.santaescape.dto.RecordStats;
import com.santaescape.dto.StageLogResponse;
import com.santaescape.exception.ForbiddenException;
import com.santaescape.exception.NotFoundException;
import com.santaescape.support.MutableClock;
import com.santaescape.support.TestClockConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Service 테스트: 업무 규칙(걸린 시간 계산, 통계, 접근 권한)을 확인한다.
 * 시계를 테스트용으로 바꿔서 "3분 뒤" 같은 상황을 바로 만든다.
 */
@SpringBootTest
@ActiveProfiles("test")
@Import(TestClockConfig.class)
@Transactional
class PlayRecordServiceTest {

    @Autowired MemberService memberService;
    @Autowired GameBoardService gameBoardService;
    @Autowired PlayRecordService playRecordService;
    @Autowired MutableClock clock;

    Long memberId;
    Long boardId;
    String shareCode;

    @BeforeEach
    void 판_하나를_준비한다() {
        memberId = memberService.join(new MemberJoinForm("mom1", "password1", "password1", "엄마"));
        boardId = gameBoardService.create(memberId, GameBoardForm.defaults());
        shareCode = gameBoardService.getDetail(boardId, memberId).shareCode();
    }

    @Test
    void 단계마다_걸린_시간은_직전_단계부터_잰다() {
        Long playId = playRecordService.start(shareCode, "together");

        clock.advance(Duration.ofMinutes(3));
        playRecordService.clearStage(shareCode, playId, "find", 1);
        clock.advance(Duration.ofMinutes(2));
        playRecordService.clearStage(shareCode, playId, "collect", 2);
        clock.advance(Duration.ofSeconds(30));
        playRecordService.finish(shareCode, playId);

        List<StageLogResponse> stages = playRecordService.stageLogs(boardId, playId, memberId);
        assertThat(stages).extracting(StageLogResponse::spent).containsExactly("3분 0초", "2분 0초");
        assertThat(stages).extracting(StageLogResponse::stageLabel).containsExactly("과일 찾기", "재료 모으기");

        var summary = playRecordService.getSummary(boardId, playId, memberId);
        assertThat(summary.elapsed()).isEqualTo("5분 30초");
        assertThat(summary.wrongCount()).isEqualTo(3); // 단계별 틀린 횟수의 합
    }

    @Test
    void 끝을_두_번_알려도_처음_끝난_시각이_남는다() {
        Long playId = playRecordService.start(shareCode, "easy");
        clock.advance(Duration.ofMinutes(10));
        playRecordService.finish(shareCode, playId);
        clock.advance(Duration.ofMinutes(5));
        playRecordService.finish(shareCode, playId); // 성공 QR을 한 번 더 찍음

        assertThat(playRecordService.getSummary(boardId, playId, memberId).elapsed()).isEqualTo("10분 0초");
    }

    @Test
    void 통계는_끝낸_판만으로_최고_기록과_평균을_낸다() {
        Long fast = playRecordService.start(shareCode, "together");
        clock.advance(Duration.ofMinutes(8));
        playRecordService.clearStage(shareCode, fast, "find", 2);
        playRecordService.finish(shareCode, fast);

        Long slow = playRecordService.start(shareCode, "together");
        clock.advance(Duration.ofMinutes(15));
        playRecordService.finish(shareCode, slow);

        playRecordService.start(shareCode, "hard"); // 끝나지 않은 판

        RecordStats stats = playRecordService.stats(boardId, memberId);
        assertThat(stats.totalPlays()).isEqualTo(3);
        assertThat(stats.finishedPlays()).isEqualTo(2);
        assertThat(stats.bestTime()).isEqualTo("8분 0초");
        assertThat(stats.averageWrong()).isEqualTo("1.0"); // (2 + 0) / 2
    }

    @Test
    void 다른_판의_공유_코드로는_기록을_건드릴_수_없다() {
        Long playId = playRecordService.start(shareCode, "together");
        Long otherBoard = gameBoardService.create(memberId, GameBoardForm.defaults());
        String otherCode = gameBoardService.getDetail(otherBoard, memberId).shareCode();

        assertThatThrownBy(() -> playRecordService.finish(otherCode, playId))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void 남의_판_기록은_볼_수_없다() {
        Long otherMember = memberService.join(new MemberJoinForm("dad1", "password1", "password1", "아빠"));

        assertThatThrownBy(() -> playRecordService.list(boardId, otherMember))
                .isInstanceOf(ForbiddenException.class);
    }
}
