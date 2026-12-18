package com.santaescape.controller;

import com.santaescape.security.LoginMember;
import com.santaescape.service.GameBoardService;
import com.santaescape.service.PlayRecordService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * [Controller] 플레이 기록 화면. 기록은 게임이 API로 쌓으므로 여기는 보기만 한다.
 *
 * <pre>
 * GET /boards/{boardId}/records          기록 목록 + 통계
 * GET /boards/{boardId}/records/{playId} 단계별 상세
 * </pre>
 */
@Controller
@RequestMapping("/boards/{boardId}/records")
public class PlayRecordController {

    private final PlayRecordService playRecordService;
    private final GameBoardService gameBoardService;

    public PlayRecordController(PlayRecordService playRecordService, GameBoardService gameBoardService) {
        this.playRecordService = playRecordService;
        this.gameBoardService = gameBoardService;
    }

    @GetMapping
    public String list(@AuthenticationPrincipal LoginMember me, @PathVariable Long boardId, Model model) {
        model.addAttribute("board", gameBoardService.getDetail(boardId, me.getId()));
        model.addAttribute("stats", playRecordService.stats(boardId, me.getId()));
        model.addAttribute("records", playRecordService.list(boardId, me.getId()));
        return "record/list";
    }

    @GetMapping("/{playId}")
    public String detail(@AuthenticationPrincipal LoginMember me, @PathVariable Long boardId,
                         @PathVariable Long playId, Model model) {
        model.addAttribute("board", gameBoardService.getDetail(boardId, me.getId()));
        model.addAttribute("record", playRecordService.getSummary(boardId, playId, me.getId()));
        model.addAttribute("stages", playRecordService.stageLogs(boardId, playId, me.getId()));
        return "record/detail";
    }
}
