package com.santaescape.security;

import com.santaescape.dao.MemberDao;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * 로그인할 때 Spring Security가 부르는 서비스.
 *
 * <p>사용자가 입력한 아이디로 회원을 찾아 돌려주기만 하면,
 * 비밀번호 비교(BCrypt)는 Spring Security가 알아서 한다.</p>
 */
@Service
public class LoginMemberService implements UserDetailsService {

    private final MemberDao memberDao;

    public LoginMemberService(MemberDao memberDao) {
        this.memberDao = memberDao;
    }

    @Override
    public UserDetails loadUserByUsername(String loginId) throws UsernameNotFoundException {
        return memberDao.findByLoginId(loginId)
                .map(LoginMember::new)
                // 아이디가 없는지 비밀번호가 틀렸는지 구분해서 알려 주지 않는다 (보안상 같은 메시지)
                .orElseThrow(() -> new UsernameNotFoundException("아이디 또는 비밀번호가 올바르지 않습니다."));
    }
}
