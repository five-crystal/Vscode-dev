package com.santaescape.controller;

import com.santaescape.dto.MemberJoinForm;
import com.santaescape.exception.DuplicateLoginIdException;
import com.santaescape.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * [Controller] 로그인 화면과 회원가입.
 *
 * <p>로그인 처리(POST /login) 자체는 Spring Security가 하므로 여기에는 화면만 있다.</p>
 */
@Controller
public class AuthController {

    private final MemberService memberService;

    public AuthController(MemberService memberService) {
        this.memberService = memberService;
    }

    @GetMapping("/login")
    public String loginForm() {
        return "auth/login";
    }

    @GetMapping("/join")
    public String joinForm(Model model) {
        // Model: Controller가 View(JSP)로 넘기는 데이터 상자. JSP에서 ${form} 으로 꺼낸다.
        model.addAttribute("form", MemberJoinForm.empty());
        return "auth/join";
    }

    /**
     * 회원가입 처리.
     *
     * <p>@Valid: DTO에 붙은 검증 규칙(@NotBlank 등)을 검사한다.
     * BindingResult: 검사 결과. 오류가 있으면 같은 화면을 다시 보여 주고, JSP가 오류 문구를 띄운다.</p>
     *
     * <p>성공하면 redirect 한다 (PRG 패턴: Post → Redirect → Get).
     * 그래야 새로고침해도 가입 요청이 두 번 가지 않는다.</p>
     */
    @PostMapping("/join")
    public String join(@Valid @ModelAttribute("form") MemberJoinForm form, BindingResult bindingResult,
                       RedirectAttributes redirectAttributes) {
        if (!bindingResult.hasFieldErrors("passwordConfirm") && !form.passwordsMatch()) {
            bindingResult.rejectValue("passwordConfirm", "mismatch", "비밀번호가 서로 다릅니다.");
        }
        if (bindingResult.hasErrors()) {
            return "auth/join";
        }

        try {
            memberService.join(form);
        } catch (DuplicateLoginIdException e) {
            bindingResult.rejectValue("loginId", "duplicate", "이미 사용 중인 아이디입니다.");
            return "auth/join";
        }

        // 다음 화면에 한 번만 보여 줄 메시지 (redirect 후 사라진다)
        redirectAttributes.addFlashAttribute("message", "가입했어요! 로그인해 주세요.");
        return "redirect:/login";
    }
}
