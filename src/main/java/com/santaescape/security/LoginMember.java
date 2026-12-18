package com.santaescape.security;

import com.santaescape.model.Member;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * 로그인한 회원 정보. Spring Security가 세션에 보관한다.
 *
 * <p>Controller에서 {@code @AuthenticationPrincipal LoginMember me} 로 받으면
 * 지금 로그인한 사람의 회원 번호(me.getId())를 바로 쓸 수 있다.</p>
 */
public class LoginMember implements UserDetails {

    private final Long id;
    private final String loginId;
    private final String password;
    private final String nickname;

    public LoginMember(Member member) {
        this.id = member.getId();
        this.loginId = member.getLoginId();
        this.password = member.getPassword();
        this.nickname = member.getNickname();
    }

    public Long getId() { return id; }
    public String getNickname() { return nickname; }

    /** 이 서비스에는 권한이 "부모" 하나뿐이다 */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_PARENT"));
    }

    @Override
    public String getPassword() { return password; }

    @Override
    public String getUsername() { return loginId; }
}
