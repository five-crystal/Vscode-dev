package com.santaescape.controller;

import com.santaescape.security.LoginMember;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * [Controller] 첫 화면.
 *
 * <p>화면용 Controller는 문자열(뷰 이름)을 돌려준다. 예) "home"
 * → application.yml의 prefix/suffix가 붙어서 /WEB-INF/views/home.jsp 를 보여 준다.</p>
 */
@Controller
public class HomeController {

    /** 로그인한 부모는 바로 내 게임 판 목록으로, 아니면 소개 화면 */
    @GetMapping("/")
    public String home(@AuthenticationPrincipal LoginMember me) {
        return me != null ? "redirect:/boards" : "home";
    }
}
