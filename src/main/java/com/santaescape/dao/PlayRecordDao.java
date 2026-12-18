package com.santaescape.dao;

import com.santaescape.model.PlayRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * [DAO] play_record 테이블에 접근하는 객체.
 * SQL은 {@code resources/mapper/PlayRecordDao.xml}에 있다.
 */
@Mapper
public interface PlayRecordDao {

    /** 새 플레이 시작. 저장 후 record.id에 새 번호가 채워진다. */
    void insert(PlayRecord record);

    Optional<PlayRecord> findById(Long id);

    /** 한 판의 플레이 기록 목록 (최근에 시작한 순) */
    List<PlayRecord> findByBoardId(Long boardId);

    /**
     * 틀린 횟수를 더한다.
     * 파라미터가 2개 이상이면 {@link Param}으로 이름을 붙여야 XML에서 #{이름}으로 쓸 수 있다.
     */
    int addWrongCount(@Param("id") Long id, @Param("count") int count);

    /** 끝난 시각 기록. 이미 끝난 판은 바꾸지 않는다(SQL의 WHERE 조건). */
    int finish(@Param("id") Long id, @Param("finishedAt") LocalDateTime finishedAt);
}
