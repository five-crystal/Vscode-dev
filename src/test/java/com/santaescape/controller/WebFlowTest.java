package com.santaescape.controller;

import com.santaescape.dto.GameBoardForm;
import com.santaescape.dto.MemberJoinForm;
import com.santaescape.security.LoginMember;
import com.santaescape.security.LoginMemberService;
import com.santaescape.service.GameBoardService;
import com.santaescape.service.MemberService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Controller 테스트: 실제 HTTP 요청처럼 보내서 화면 이동, 입력 검증, 보안 설정, API 응답을 확인한다.
 * MockMvc는 서버를 띄우지 않고 Spring MVC를 그대로 실행한다.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class WebFlowTest {

    @Autowired MockMvc mvc;
    @Autowired MemberService memberService;
    @Autowired GameBoardService gameBoardService;
    @Autowired LoginMemberService loginMemberService;

    @Test
    void 로그인하지_않으면_로그인_화면으로_보낸다() throws Exception {
        mvc.perform(get("/boards"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void 회원가입_입력이_틀리면_같은_화면에_오류를_보여준다() throws Exception {
        mvc.perform(post("/join").with(csrf())
                        .param("loginId", "AB")           // 대문자, 너무 짧음
                        .param("password", "short")       // 8자 미만
                        .param("passwordConfirm", "short")
                        .param("nickname", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/join"))
                .andExpect(model().attributeHasFieldErrors("form", "loginId", "password", "nickname"));
    }

    @Test
    void 회원가입에_성공하면_로그인_화면으로_보낸다() throws Exception {
        mvc.perform(post("/join").with(csrf())
                        .param("loginId", "mom1")
                        .param("password", "password1")
                        .param("passwordConfirm", "password1")
                        .param("nickname", "엄마"))
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void CSRF_토큰이_없는_폼_제출은_막는다() throws Exception {
        mvc.perform(post("/join").param("loginId", "mom1"))
                .andExpect(status().isForbidden());
    }

    @Test
    void 판을_만들면_상세_화면으로_보낸다() throws Exception {
        LoginMember me = joinAndLoad("mom1");

        mvc.perform(post("/boards").with(user(me)).with(csrf())
                        .param("title", "우리 집").param("room1Name", "거실").param("room1Icon", "sofa")
                        .param("room2Name", "주방").param("room2Icon", "pot")
                        .param("room3Name", "트리 밑").param("room3Icon", "tree")
                        .param("lockCode", "482").param("giftPlace", "소파 밑"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/boards/*"));
    }

    @Test
    void 자물쇠_비밀번호가_세자리_숫자가_아니면_저장하지_않는다() throws Exception {
        LoginMember me = joinAndLoad("mom1");

        mvc.perform(post("/boards").with(user(me)).with(csrf())
                        .param("title", "우리 집").param("room1Name", "거실").param("room1Icon", "sofa")
                        .param("room2Name", "주방").param("room2Icon", "pot")
                        .param("room3Name", "트리 밑").param("room3Icon", "tree")
                        .param("lockCode", "12a").param("giftPlace", "소파 밑"))
                .andExpect(view().name("board/form"))
                .andExpect(model().attributeHasFieldErrors("form", "lockCode"));
    }

    @Test
    void 남의_판에_들어가면_403() throws Exception {
        LoginMember owner = joinAndLoad("mom1");
        LoginMember stranger = joinAndLoad("dad1");
        Long boardId = gameBoardService.create(owner.getId(), GameBoardForm.defaults());

        mvc.perform(get("/boards/" + boardId).with(user(stranger)))
                .andExpect(status().isForbidden())
                .andExpect(view().name("error/403"));
    }

    @Test
    void 게임_API는_로그인_없이_판_설정을_준다() throws Exception {
        LoginMember owner = joinAndLoad("mom1");
        Long boardId = gameBoardService.create(owner.getId(), GameBoardForm.defaults());
        String code = gameBoardService.getDetail(boardId, owner.getId()).shareCode();

        mvc.perform(get("/api/boards/" + code))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rooms.length()").value(3))
                .andExpect(jsonPath("$.rooms[0].name").value("거실"))
                .andExpect(jsonPath("$.code").value("000"));
    }

    @Test
    void 게임_API는_잘못된_요청에_표준_에러_JSON을_준다() throws Exception {
        mvc.perform(get("/api/boards/NOPE2345"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        LoginMember owner = joinAndLoad("mom1");
        Long boardId = gameBoardService.create(owner.getId(), GameBoardForm.defaults());
        String code = gameBoardService.getDetail(boardId, owner.getId()).shareCode();

        mvc.perform(post("/api/boards/" + code + "/plays")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mode\":\"impossible\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    /** 회원가입 후 로그인 정보(LoginMember)를 만든다 */
    private LoginMember joinAndLoad(String loginId) {
        memberService.join(new MemberJoinForm(loginId, "password1", "password1", loginId));
        return (LoginMember) loginMemberService.loadUserByUsername(loginId);
    }
}
