package com.santaescape.service;

import com.santaescape.dao.QuestionDao;
import com.santaescape.dto.QuestionForm;
import com.santaescape.dto.QuestionResponse;
import com.santaescape.exception.NotFoundException;
import com.santaescape.model.Question;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/**
 * [Service] 빈칸 퀴즈 업무.
 *
 * <p>문제는 게임 판에 속하므로, 모든 작업 전에 "그 판이 내 것인지"를
 * {@link GameBoardService#getOwnedBoard}로 먼저 확인한다.</p>
 */
@Service
@Transactional(readOnly = true)
public class QuestionService {

    private final QuestionDao questionDao;
    private final GameBoardService gameBoardService;
    private final Clock clock;

    public QuestionService(QuestionDao questionDao, GameBoardService gameBoardService, Clock clock) {
        this.questionDao = questionDao;
        this.gameBoardService = gameBoardService;
        this.clock = clock;
    }

    /** 한 판의 문제 목록 */
    public List<QuestionResponse> list(Long boardId, Long memberId) {
        gameBoardService.getOwnedBoard(boardId, memberId);
        return questionDao.findByBoardId(boardId).stream().map(QuestionResponse::of).toList();
    }

    /** 고치기 화면에 채울 폼 */
    public QuestionForm getForm(Long boardId, Long questionId, Long memberId) {
        return QuestionForm.from(getQuestionOfBoard(boardId, questionId, memberId));
    }

    @Transactional
    public Long create(Long boardId, Long memberId, QuestionForm form) {
        gameBoardService.getOwnedBoard(boardId, memberId);
        Question q = new Question();
        form.applyTo(q);
        q.setBoardId(boardId);
        q.setCreatedAt(LocalDateTime.now(clock));
        questionDao.insert(q);
        return q.getId();
    }

    @Transactional
    public void update(Long boardId, Long questionId, Long memberId, QuestionForm form) {
        Question q = getQuestionOfBoard(boardId, questionId, memberId);
        form.applyTo(q);
        questionDao.update(q);
    }

    @Transactional
    public void delete(Long boardId, Long questionId, Long memberId) {
        getQuestionOfBoard(boardId, questionId, memberId);
        questionDao.deleteById(questionId);
    }

    /**
     * 문제를 찾고, 그 문제가 주소의 판에 속하는지, 그 판이 내 것인지 확인한다.
     * (주소의 판 번호만 바꿔서 남의 문제를 고치는 것을 막는다)
     */
    private Question getQuestionOfBoard(Long boardId, Long questionId, Long memberId) {
        gameBoardService.getOwnedBoard(boardId, memberId);
        Question q = questionDao.findById(questionId)
                .orElseThrow(() -> new NotFoundException("문제를 찾을 수 없습니다."));
        if (!q.getBoardId().equals(boardId)) {
            throw new NotFoundException("문제를 찾을 수 없습니다.");
        }
        return q;
    }
}
