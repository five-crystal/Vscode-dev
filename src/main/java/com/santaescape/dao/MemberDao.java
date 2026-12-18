package com.santaescape.dao;

import com.santaescape.model.Member;
import org.apache.ibatis.annotations.Mapper;

import java.util.Optional;

/**
 * [DAO] member 테이블에 접근하는 객체.
 *
 * <p>DAO(Data Access Object)는 "DB에 어떻게 저장하고 꺼내는지"만 책임진다.
 * 업무 규칙(중복 가입 금지, 비밀번호 암호화 등)은 Service 계층이 맡는다.</p>
 *
 * <p>MyBatis 방식: 이 인터페이스에는 메서드 선언만 있고, 실제 SQL은
 * {@code resources/mapper/MemberDao.xml}에 있다. 인터페이스 이름(전체 경로)과
 * XML의 namespace, 메서드 이름과 XML의 id가 같으면 MyBatis가 자동으로 연결해
 * 구현체를 만들어 준다. {@link Mapper}가 그 대상이라는 표시다.</p>
 */
@Mapper
public interface MemberDao {

    /** 회원 저장. 저장 후 member.id에 새 번호가 채워진다. */
    void insert(Member member);

    /** 로그인 아이디로 회원 찾기. 없으면 빈 Optional */
    Optional<Member> findByLoginId(String loginId);

    /** 같은 로그인 아이디가 이미 있는지 */
    boolean existsByLoginId(String loginId);
}
