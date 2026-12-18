package com.santaescape.controller;

import com.santaescape.dto.QuestionForm;
import com.santaescape.security.LoginMember;
import com.santaescape.service.GameBoardService;
import com.santaescape.service.QuestionService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * [Controller] 빈칸 퀴즈 관리 화면. 문제는 게임 판 아래에 속하므로 주소도 판 아래에 둔다.
 *
 * <pre>
 * GET  /boards/{boardId}/questions                  문제 목록
 * GET  /boards/{boardId}/questions/new              만들기 화면
 * POST /boards/{boardId}/questions                  만들기
 * GET  /boards/{boardId}/questions/{id}/edit        고치기 화면
 * POST /boards/{boardId}/questions/{id}/edit        고치기
 * POST /boards/{boardId}/questions/{id}/delete      지우기
 * </pre>
 */
@Controller
@RequestMapping("/boards/{boardId}/questions")
public class QuestionController {

    private final QuestionService questionService;
    private final GameBoardService gameBoardService;

    public QuestionController(QuestionService questionService, GameBoardService gameBoardService) {
        this.questionService = questionService;
        this.gameBoardService = gameBoardService;
    }

    @GetMapping
    public String list(@AuthenticationPrincipal LoginMember me, @PathVariable Long boardId, Model model) {
        model.addAttribute("board", gameBoardService.getDetail(boardId, me.getId()));
        model.addAttribute("questions", questionService.list(boardId, me.getId()));
        return "question/list";
    }

    @GetMapping("/new")
    public String createForm(@AuthenticationPrincipal LoginMember me, @PathVariable Long boardId, Model model) {
        model.addAttribute("board", gameBoardService.getDetail(boardId, me.getId()));
        model.addAttribute("form", QuestionForm.empty());
        return "question/form";
    }

    @PostMapping
    public String create(@AuthenticationPrincipal LoginMember me, @PathVariable Long boardId,
                         @Valid @ModelAttribute("form") QuestionForm form, BindingResult bindingResult,
                         Model model, RedirectAttributes redirectAttributes) {
        checkChoices(form, bindingResult);
        if (bindingResult.hasErrors()) {
            model.addAttribute("board", gameBoardService.getDetail(boardId, me.getId()));
            return "question/form";
        }
        questionService.create(boardId, me.getId(), form);
        redirectAttributes.addFlashAttribute("message", "문제를 추가했어요.");
        return "redirect:/boards/" + boardId + "/questions";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@AuthenticationPrincipal LoginMember me, @PathVariable Long boardId,
                           @PathVariable Long id, Model model) {
        model.addAttribute("board", gameBoardService.getDetail(boardId, me.getId()));
        model.addAttribute("questionId", id);
        model.addAttribute("form", questionService.getForm(boardId, id, me.getId()));
        return "question/form";
    }

    @PostMapping("/{id}/edit")
    public String edit(@AuthenticationPrincipal LoginMember me, @PathVariable Long boardId, @PathVariable Long id,
                       @Valid @ModelAttribute("form") QuestionForm form, BindingResult bindingResult,
                       Model model, RedirectAttributes redirectAttributes) {
        checkChoices(form, bindingResult);
        if (bindingResult.hasErrors()) {
            model.addAttribute("board", gameBoardService.getDetail(boardId, me.getId()));
            model.addAttribute("questionId", id);
            return "question/form";
        }
        questionService.update(boardId, id, me.getId(), form);
        redirectAttributes.addFlashAttribute("message", "문제를 고쳤어요.");
        return "redirect:/boards/" + boardId + "/questions";
    }

    @PostMapping("/{id}/delete")
    public String delete(@AuthenticationPrincipal LoginMember me, @PathVariable Long boardId, @PathVariable Long id,
                         RedirectAttributes redirectAttributes) {
        questionService.delete(boardId, id, me.getId());
        redirectAttributes.addFlashAttribute("message", "문제를 지웠어요.");
        return "redirect:/boards/" + boardId + "/questions";
    }

    /** 칸 하나만 봐서는 알 수 없는 규칙: 보기 3개가 서로 달라야 한다 */
    private void checkChoices(QuestionForm form, BindingResult bindingResult) {
        if (!bindingResult.hasErrors() && !form.choicesAreDistinct()) {
            bindingResult.reject("sameChoices", "정답과 오답 보기는 모두 달라야 해요.");
        }
    }
}
