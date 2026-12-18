package com.santaescape.dao;

import com.santaescape.model.Question;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Optional;

/**
 * [DAO] question 테이블에 접근하는 객체.
 * SQL은 {@code resources/mapper/QuestionDao.xml}에 있다.
 */
@Mapper
public interface QuestionDao {

    void insert(Question question);

    Optional<Question> findById(Long id);

    /** 한 판의 문제 목록 (만든 순) */
    List<Question> findByBoardId(Long boardId);

    /** 한 판의 문제 개수 (판 상세 화면에 표시) */
    int countByBoardId(Long boardId);

    int update(Question question);

    int deleteById(Long id);
}
