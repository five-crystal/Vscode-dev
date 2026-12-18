package com.santaescape.config;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * 로그인과 접근 권한 설정 (Spring Security).
 *
 * <h3>누가 어디에 들어올 수 있나</h3>
 * <ul>
 *   <li>누구나: 첫 화면, 로그인/회원가입, 게임(/game), 게임 API(/api), 정적 파일, 헬스 체크, API 문서</li>
 *   <li>로그인한 부모만: 그 밖의 모든 화면 (게임 판, 문제, 기록 관리)</li>
 * </ul>
 *
 * <h3>CSRF</h3>
 * 다른 사이트가 몰래 우리 폼을 제출하는 공격을 막기 위해, 화면 폼에는 CSRF 토큰을 넣는다.
 * 게임 API는 로그인 없이 아이 휴대폰에서 부르므로 CSRF 검사에서 제외한다.
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // Controller가 JSP로 넘길 때(FORWARD)와 에러 페이지(ERROR)는 막지 않는다
                .dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.ERROR).permitAll()
                .requestMatchers("/", "/login", "/join").permitAll()
                .requestMatchers("/css/**", "/images/**", "/game/**", "/favicon.ico").permitAll()
                .requestMatchers("/api/**").permitAll()
                .requestMatchers("/actuator/health", "/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                .requestMatchers("/h2-console/**").permitAll() // 개발용 DB 화면 (배포 설정에서는 꺼진다)
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")                 // 우리가 만든 JSP 로그인 화면
                .usernameParameter("loginId")        // 폼의 아이디 칸 이름
                .defaultSuccessUrl("/boards", true)  // 로그인 성공 후 내 게임 판 목록으로
                .failureUrl("/login?error")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/?logout")
            )
            .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**", "/h2-console/**"))
            // H2 콘솔이 iframe을 쓰므로 같은 사이트 안에서는 iframe을 허용한다
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));

        return http.build();
    }

    /** 비밀번호 암호화 방식: BCrypt (같은 비밀번호도 매번 다른 암호문이 나온다) */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
