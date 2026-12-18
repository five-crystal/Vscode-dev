package com.santaescape.model;

import java.time.LocalDateTime;

/**
 * [Model] 회원(부모) 한 명.
 *
 * <p>DB의 {@code member} 테이블 한 줄과 1:1로 대응하는 도메인 객체다.
 * MyBatis가 조회 결과를 이 객체에 담아 주고(setter 사용),
 * INSERT 후에는 자동 생성된 id를 다시 채워 준다.</p>
 *
 * <p>주의: password에는 원문이 아니라 BCrypt로 암호화된 값이 들어간다.
 * 이 객체는 화면(JSP)이나 API로 그대로 내보내지 않는다. 내보낼 때는 DTO로 바꾼다.</p>
 */
public class Member {

    /** 회원 번호 (PK, 자동 증가) */
    private Long id;
    /** 로그인 아이디 (중복 불가) */
    private String loginId;
    /** BCrypt로 암호화된 비밀번호 */
    private String password;
    /** 화면에 보여 줄 이름 */
    private String nickname;
    /** 가입 시각 */
    private LocalDateTime createdAt;

    /** MyBatis가 객체를 만들 때 쓰는 기본 생성자 */
    public Member() {
    }

    /** 회원가입 때 서비스 계층에서 쓰는 생성자 */
    public Member(String loginId, String password, String nickname, LocalDateTime createdAt) {
        this.loginId = loginId;
        this.password = password;
        this.nickname = nickname;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getLoginId() { return loginId; }
    public void setLoginId(String loginId) { this.loginId = loginId; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
