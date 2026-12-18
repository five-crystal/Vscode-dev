package com.santaescape.service;

import com.santaescape.dao.MemberDao;
import com.santaescape.dto.MemberJoinForm;
import com.santaescape.exception.DuplicateLoginIdException;
import com.santaescape.model.Member;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;

/**
 * [Service] 회원 업무.
 *
 * <p>Service 계층은 "업무 규칙"을 담당한다. Controller는 요청을 받고 화면을 고르는 일만,
 * DAO는 SQL만 하고, 그 사이의 판단은 모두 여기서 한다.</p>
 */
@Service
public class MemberService {

    private final MemberDao memberDao;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    /**
     * 생성자 주입: 필요한 객체를 생성자로 받는다.
     * 필드에 @Autowired를 붙이는 방식보다 테스트하기 쉽고, final로 바뀌지 않게 지킬 수 있다.
     */
    public MemberService(MemberDao memberDao, PasswordEncoder passwordEncoder, Clock clock) {
        this.memberDao = memberDao;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
    }

    /**
     * 회원가입.
     *
     * @return 새 회원 번호
     * @throws DuplicateLoginIdException 이미 있는 아이디일 때
     */
    @Transactional
    public Long join(MemberJoinForm form) {
        if (memberDao.existsByLoginId(form.loginId())) {
            throw new DuplicateLoginIdException(form.loginId());
        }
        // 비밀번호는 절대 원문으로 저장하지 않는다
        String encoded = passwordEncoder.encode(form.password());
        Member member = new Member(form.loginId(), encoded, form.nickname().strip(), LocalDateTime.now(clock));
        memberDao.insert(member);
        return member.getId();
    }
}
