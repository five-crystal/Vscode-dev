package com.santaescape.controller;

import com.santaescape.dto.GameBoardForm;
import com.santaescape.model.RoomIcon;
import com.santaescape.security.LoginMember;
import com.santaescape.service.GameBoardService;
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
 * [Controller] 게임 판 관리 화면 (목록, 상세, 만들기, 고치기, 지우기).
 *
 * <pre>
 * GET  /boards              내 판 목록
 * GET  /boards/new          만들기 화면
 * POST /boards              만들기
 * GET  /boards/{id}         상세 (게임 링크, 메뉴)
 * GET  /boards/{id}/edit    고치기 화면
 * POST /boards/{id}/edit    고치기
 * POST /boards/{id}/delete  지우기
 * </pre>
 *
 * <p>HTML 폼은 GET과 POST만 보낼 수 있어서 수정/삭제도 POST로 받는다.</p>
 */
@Controller
@RequestMapping("/boards")
public class GameBoardController {

    private final GameBoardService gameBoardService;

    public GameBoardController(GameBoardService gameBoardService) {
        this.gameBoardService = gameBoardService;
    }

    /** 이 Controller의 모든 화면에서 공간 그림 목록을 쓸 수 있게 Model에 넣는다 */
    @ModelAttribute("roomIcons")
    public RoomIcon[] roomIcons() {
        return RoomIcon.values();
    }

    @GetMapping
    public String list(@AuthenticationPrincipal LoginMember me, Model model) {
        model.addAttribute("boards", gameBoardService.listMine(me.getId()));
        return "board/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("form", GameBoardForm.defaults());
        return "board/form";
    }

    @PostMapping
    public String create(@AuthenticationPrincipal LoginMember me,
                         @Valid @ModelAttribute("form") GameBoardForm form, BindingResult bindingResult,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "board/form";
        }
        Long id = gameBoardService.create(me.getId(), form);
        redirectAttributes.addFlashAttribute("message", "새 게임 판을 만들었어요.");
        return "redirect:/boards/" + id;
    }

    @GetMapping("/{id}")
    public String detail(@AuthenticationPrincipal LoginMember me, @PathVariable Long id, Model model) {
        model.addAttribute("board", gameBoardService.getDetail(id, me.getId()));
        return "board/detail";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@AuthenticationPrincipal LoginMember me, @PathVariable Long id, Model model) {
        model.addAttribute("boardId", id);
        model.addAttribute("form", gameBoardService.getForm(id, me.getId()));
        return "board/form";
    }

    @PostMapping("/{id}/edit")
    public String edit(@AuthenticationPrincipal LoginMember me, @PathVariable Long id,
                       @Valid @ModelAttribute("form") GameBoardForm form, BindingResult bindingResult,
                       Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("boardId", id);
            return "board/form";
        }
        gameBoardService.update(id, me.getId(), form);
        redirectAttributes.addFlashAttribute("message", "저장했어요.");
        return "redirect:/boards/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@AuthenticationPrincipal LoginMember me, @PathVariable Long id,
                         RedirectAttributes redirectAttributes) {
        gameBoardService.delete(id, me.getId());
        redirectAttributes.addFlashAttribute("message", "게임 판을 지웠어요.");
        return "redirect:/boards";
    }
}
