package com.santaescape.dao;

import com.santaescape.model.GameBoard;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Optional;

/**
 * [DAO] game_board 테이블에 접근하는 객체.
 * SQL은 {@code resources/mapper/GameBoardDao.xml}에 있다.
 */
@Mapper
public interface GameBoardDao {

    /** 게임 판 저장. 저장 후 board.id에 새 번호가 채워진다. */
    void insert(GameBoard board);

    /** 번호로 찾기 */
    Optional<GameBoard> findById(Long id);

    /** 공유 코드로 찾기 (아이가 게임 링크로 들어올 때 사용) */
    Optional<GameBoard> findByShareCode(String shareCode);

    /** 한 회원이 만든 판 목록 (최근에 만든 순) */
    List<GameBoard> findByMemberId(Long memberId);

    /** 같은 공유 코드가 이미 있는지 (코드 생성 때 중복 확인용) */
    boolean existsByShareCode(String shareCode);

    /** 판 내용 수정. 바뀐 줄 수를 돌려준다. */
    int update(GameBoard board);

    /** 판 삭제. 연결된 문제와 기록은 DB의 ON DELETE CASCADE로 함께 지워진다. */
    int deleteById(Long id);
}
