package com.santaescape.dao;

import com.santaescape.model.StageLog;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * [DAO] stage_log 테이블에 접근하는 객체.
 * SQL은 {@code resources/mapper/StageLogDao.xml}에 있다.
 */
@Mapper
public interface StageLogDao {

    void insert(StageLog log);

    /** 한 판의 단계 기록 (통과한 순서대로) */
    List<StageLog> findByPlayId(Long playId);
}
