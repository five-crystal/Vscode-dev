package com.santaescape.service;

import com.santaescape.dao.GameBoardDao;
import com.santaescape.dao.PlayRecordDao;
import com.santaescape.dao.StageLogDao;
import com.santaescape.dto.PlayRecordSummary;
import com.santaescape.dto.RecordStats;
import com.santaescape.dto.StageLogResponse;
import com.santaescape.exception.NotFoundException;
import com.santaescape.model.GameBoard;
import com.santaescape.model.GameMode;
import com.santaescape.model.PlayRecord;
import com.santaescape.model.Stage;
import com.santaescape.model.StageLog;
import com.santaescape.support.TimeFormat;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * [Service] 플레이 기록 업무.
 *
 * <p>두 쪽에서 쓴다.</p>
 * <ul>
 *   <li>게임(JS) → API: 시작, 단계 통과, 끝 (로그인 없이 공유 코드로)</li>
 *   <li>부모 → 화면: 기록 목록, 통계, 단계별 상세 (로그인 + 내 판만)</li>
 * </ul>
 */
@Service
@Transactional(readOnly = true)
public class PlayRecordService {

    private final PlayRecordDao playRecordDao;
    private final StageLogDao stageLogDao;
    private final GameBoardDao gameBoardDao;
    private final GameBoardService gameBoardService;
    private final Clock clock;

    public PlayRecordService(PlayRecordDao playRecordDao, StageLogDao stageLogDao, GameBoardDao gameBoardDao,
                             GameBoardService gameBoardService, Clock clock) {
        this.playRecordDao = playRecordDao;
        this.stageLogDao = stageLogDao;
        this.gameBoardDao = gameBoardDao;
        this.gameBoardService = gameBoardService;
        this.clock = clock;
    }

    // ===================== 게임(API)에서 쓰는 기능 =====================

    /** 플레이 시작. 새 기록 번호를 돌려준다. */
    @Transactional
    public Long start(String shareCode, String modeCode) {
        GameBoard board = findBoardByShareCode(shareCode);
        GameMode mode = GameMode.fromCode(modeCode);
        PlayRecord record = new PlayRecord(board.getId(), mode.code(), LocalDateTime.now(clock));
        playRecordDao.insert(record);
        return record.getId();
    }

    /** 단계 하나 통과. 틀린 횟수는 판 전체 합계에도 더한다. */
    @Transactional
    public void clearStage(String shareCode, Long playId, String stageCode, int wrongCount) {
        PlayRecord record = findPlayOfBoard(shareCode, playId);
        Stage stage = Stage.fromCode(stageCode);
        stageLogDao.insert(new StageLog(record.getId(), stage.code(), wrongCount, LocalDateTime.now(clock)));
        if (wrongCount > 0) {
            playRecordDao.addWrongCount(record.getId(), wrongCount);
        }
    }

    /** 게임 끝 (성공 QR을 찍음). 여러 번 불러도 처음 끝난 시각이 유지된다. */
    @Transactional
    public void finish(String shareCode, Long playId) {
        PlayRecord record = findPlayOfBoard(shareCode, playId);
        playRecordDao.finish(record.getId(), LocalDateTime.now(clock));
    }

    // ===================== 부모 화면에서 쓰는 기능 =====================

    /** 내 판의 기록 목록 */
    public List<PlayRecordSummary> list(Long boardId, Long memberId) {
        gameBoardService.getOwnedBoard(boardId, memberId);
        return playRecordDao.findByBoardId(boardId).stream().map(PlayRecordSummary::of).toList();
    }

    /** 내 판의 기록 통계: 판 수, 최고 기록, 평균 틀린 횟수 */
    public RecordStats stats(Long boardId, Long memberId) {
        gameBoardService.getOwnedBoard(boardId, memberId);
        List<PlayRecord> all = playRecordDao.findByBoardId(boardId);
        List<PlayRecord> finished = all.stream().filter(PlayRecord::isFinished).toList();

        Duration best = finished.stream()
                .map(PlayRecord::elapsed)
                .min(Comparator.naturalOrder())
                .orElse(null);

        String averageWrong = finished.isEmpty() ? "-"
                : String.format("%.1f", finished.stream().mapToInt(PlayRecord::getWrongCount).average().orElse(0));

        return new RecordStats(all.size(), finished.size(), TimeFormat.duration(best), averageWrong);
    }

    /** 기록 한 줄 (상세 화면 위쪽) */
    public PlayRecordSummary getSummary(Long boardId, Long playId, Long memberId) {
        return PlayRecordSummary.of(getPlayOfMyBoard(boardId, playId, memberId));
    }

    /**
     * 단계별 기록. 각 단계에 걸린 시간 = 이 단계 통과 시각 - 직전 단계 통과 시각
     * (첫 단계는 게임 시작 시각부터 잰다)
     */
    public List<StageLogResponse> stageLogs(Long boardId, Long playId, Long memberId) {
        PlayRecord record = getPlayOfMyBoard(boardId, playId, memberId);
        List<StageLogResponse> result = new ArrayList<>();
        LocalDateTime previous = record.getStartedAt();
        for (StageLog log : stageLogDao.findByPlayId(playId)) {
            Duration spent = Duration.between(previous, log.getClearedAt());
            result.add(new StageLogResponse(Stage.fromCode(log.getStage()).label(), log.getWrongCount(),
                    TimeFormat.duration(spent)));
            previous = log.getClearedAt();
        }
        return result;
    }

    // ===================== 내부 도구 =====================

    private GameBoard findBoardByShareCode(String shareCode) {
        return gameBoardDao.findByShareCode(shareCode)
                .orElseThrow(() -> new NotFoundException("게임 판을 찾을 수 없습니다: " + shareCode));
    }

    /** 공유 코드의 판에 속한 기록인지 확인 (다른 판의 기록 번호로 장난치는 것을 막는다) */
    private PlayRecord findPlayOfBoard(String shareCode, Long playId) {
        GameBoard board = findBoardByShareCode(shareCode);
        PlayRecord record = playRecordDao.findById(playId)
                .orElseThrow(() -> new NotFoundException("플레이 기록을 찾을 수 없습니다."));
        if (!record.getBoardId().equals(board.getId())) {
            throw new NotFoundException("플레이 기록을 찾을 수 없습니다.");
        }
        return record;
    }

    /** 내 판에 속한 기록인지 확인 */
    private PlayRecord getPlayOfMyBoard(Long boardId, Long playId, Long memberId) {
        gameBoardService.getOwnedBoard(boardId, memberId);
        PlayRecord record = playRecordDao.findById(playId)
                .orElseThrow(() -> new NotFoundException("플레이 기록을 찾을 수 없습니다."));
        if (!record.getBoardId().equals(boardId)) {
            throw new NotFoundException("플레이 기록을 찾을 수 없습니다.");
        }
        return record;
    }
}
