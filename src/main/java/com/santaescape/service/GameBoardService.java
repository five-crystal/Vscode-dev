package com.santaescape.service;

import com.santaescape.dao.GameBoardDao;
import com.santaescape.dao.QuestionDao;
import com.santaescape.dto.GameBoardForm;
import com.santaescape.dto.GameBoardResponse;
import com.santaescape.dto.api.GameSettingsResponse;
import com.santaescape.exception.ForbiddenException;
import com.santaescape.exception.NotFoundException;
import com.santaescape.model.GameBoard;
import com.santaescape.model.Question;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/**
 * [Service] 게임 판 업무.
 *
 * <p>핵심 규칙: <b>자기가 만든 판만 보고, 고치고, 지울 수 있다.</b>
 * 모든 메서드가 {@link #getOwnedBoard}를 거쳐 이 규칙을 지킨다.</p>
 */
@Service
@Transactional(readOnly = true) // 기본은 읽기 전용, 데이터를 바꾸는 메서드에만 따로 @Transactional
public class GameBoardService {

    /** 공유 코드가 겹칠 때 다시 만들어 볼 최대 횟수 */
    private static final int SHARE_CODE_RETRY = 5;

    private final GameBoardDao gameBoardDao;
    private final QuestionDao questionDao;
    private final ShareCodeGenerator shareCodeGenerator;
    private final Clock clock;

    public GameBoardService(GameBoardDao gameBoardDao, QuestionDao questionDao,
                            ShareCodeGenerator shareCodeGenerator, Clock clock) {
        this.gameBoardDao = gameBoardDao;
        this.questionDao = questionDao;
        this.shareCodeGenerator = shareCodeGenerator;
        this.clock = clock;
    }

    /** 내 게임 판 목록 */
    public List<GameBoardResponse> listMine(Long memberId) {
        return gameBoardDao.findByMemberId(memberId).stream()
                .map(b -> GameBoardResponse.of(b, questionDao.countByBoardId(b.getId())))
                .toList();
    }

    /** 판 상세 (화면용 DTO) */
    public GameBoardResponse getDetail(Long boardId, Long memberId) {
        GameBoard board = getOwnedBoard(boardId, memberId);
        return GameBoardResponse.of(board, questionDao.countByBoardId(boardId));
    }

    /** 고치기 화면에 채울 폼 */
    public GameBoardForm getForm(Long boardId, Long memberId) {
        return GameBoardForm.from(getOwnedBoard(boardId, memberId));
    }

    /**
     * 새 판 만들기.
     *
     * @return 새 판 번호
     */
    @Transactional
    public Long create(Long memberId, GameBoardForm form) {
        LocalDateTime now = LocalDateTime.now(clock);
        GameBoard board = new GameBoard();
        form.applyTo(board);
        board.setMemberId(memberId);
        board.setShareCode(newShareCode());
        board.setCreatedAt(now);
        board.setUpdatedAt(now);
        gameBoardDao.insert(board);
        return board.getId();
    }

    /** 판 고치기 */
    @Transactional
    public void update(Long boardId, Long memberId, GameBoardForm form) {
        GameBoard board = getOwnedBoard(boardId, memberId);
        form.applyTo(board);
        board.setUpdatedAt(LocalDateTime.now(clock));
        gameBoardDao.update(board);
    }

    /** 판 지우기. 문제와 플레이 기록도 함께 지워진다. */
    @Transactional
    public void delete(Long boardId, Long memberId) {
        getOwnedBoard(boardId, memberId);
        gameBoardDao.deleteById(boardId);
    }

    /**
     * 게임(JS)이 받아 갈 설정. 로그인 없이 공유 코드만으로 부른다.
     * 판에 직접 만든 문제가 있으면 함께 보낸다.
     */
    public GameSettingsResponse getSettingsForGame(String shareCode) {
        GameBoard b = gameBoardDao.findByShareCode(shareCode)
                .orElseThrow(() -> new NotFoundException("게임 판을 찾을 수 없습니다: " + shareCode));

        List<GameSettingsResponse.Room> rooms = List.of(
                new GameSettingsResponse.Room(b.getRoom1Name(), b.getRoom1Icon()),
                new GameSettingsResponse.Room(b.getRoom2Name(), b.getRoom2Icon()),
                new GameSettingsResponse.Room(b.getRoom3Name(), b.getRoom3Icon()));

        List<GameSettingsResponse.Quiz> quizzes = questionDao.findByBoardId(b.getId()).stream()
                .map(GameBoardService::toQuiz)
                .toList();

        return new GameSettingsResponse(b.getTitle(), rooms, b.getLockCode(), b.getGiftPlace(), quizzes);
    }

    /**
     * 판을 찾고, 요청한 회원의 것인지 확인한다. (다른 Service도 같은 규칙을 쓰려고 public)
     *
     * @throws NotFoundException  판이 없을 때
     * @throws ForbiddenException 남의 판일 때
     */
    public GameBoard getOwnedBoard(Long boardId, Long memberId) {
        GameBoard board = gameBoardDao.findById(boardId)
                .orElseThrow(() -> new NotFoundException("게임 판을 찾을 수 없습니다."));
        if (!board.isOwnedBy(memberId)) {
            throw new ForbiddenException("내가 만든 게임 판만 볼 수 있습니다.");
        }
        return board;
    }

    /** 문제 Model → 게임이 쓰는 퀴즈 모양. id는 기본 속담(P01...)과 겹치지 않게 Q를 붙인다. */
    private static GameSettingsResponse.Quiz toQuiz(Question q) {
        return new GameSettingsResponse.Quiz("Q" + q.getId(), q.getBeforeText(), q.getAfterText(),
                q.getAnswer(), List.of(q.getWrong1(), q.getWrong2()));
    }

    /** 아직 쓰이지 않은 공유 코드를 만든다 */
    private String newShareCode() {
        for (int i = 0; i < SHARE_CODE_RETRY; i++) {
            String code = shareCodeGenerator.generate();
            if (!gameBoardDao.existsByShareCode(code)) {
                return code;
            }
        }
        // 8,500억 가지 중에서 다섯 번 연속 겹칠 일은 사실상 없다
        throw new IllegalStateException("공유 코드를 만들지 못했습니다. 잠시 후 다시 시도해 주세요.");
    }
}
