package com.santaescape.api;

import com.santaescape.dto.api.GameSettingsResponse;
import com.santaescape.dto.api.PlayStartRequest;
import com.santaescape.dto.api.PlayStartResponse;
import com.santaescape.dto.api.StageClearRequest;
import com.santaescape.service.GameBoardService;
import com.santaescape.service.PlayRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * [Controller / REST API] 게임(JS)이 부르는 API.
 *
 * <p>@RestController는 뷰 이름 대신 데이터(JSON)를 돌려준다.
 * 게임 화면은 아이 휴대폰에서 로그인 없이 돌아가므로, 공유 코드가 곧 접근 열쇠다.</p>
 *
 * <pre>
 * GET  /api/boards/{shareCode}                           판 설정 받기
 * POST /api/boards/{shareCode}/plays                     플레이 시작
 * POST /api/boards/{shareCode}/plays/{playId}/stages     단계 통과 알리기
 * POST /api/boards/{shareCode}/plays/{playId}/finish     게임 끝 알리기
 * </pre>
 *
 * <p>API 문서는 서버 실행 후 /swagger-ui.html 에서 볼 수 있다.</p>
 */
@Tag(name = "게임 API", description = "QR 방탈출 게임(프론트엔드)이 호출하는 API")
@RestController
@RequestMapping("/api/boards/{shareCode}")
public class GameApiController {

    private final GameBoardService gameBoardService;
    private final PlayRecordService playRecordService;

    public GameApiController(GameBoardService gameBoardService, PlayRecordService playRecordService) {
        this.gameBoardService = gameBoardService;
        this.playRecordService = playRecordService;
    }

    @Operation(summary = "판 설정 받기", description = "공간 이름, 자물쇠 비밀번호, 선물 위치, 직접 만든 퀴즈를 돌려준다.")
    @GetMapping
    public GameSettingsResponse settings(@PathVariable String shareCode) {
        return gameBoardService.getSettingsForGame(shareCode);
    }

    @Operation(summary = "플레이 시작", description = "시작 QR을 찍었을 때 부른다. 돌려받은 playId를 이후 요청에 쓴다.")
    @PostMapping("/plays")
    @ResponseStatus(HttpStatus.CREATED)
    public PlayStartResponse start(@PathVariable String shareCode, @Valid @RequestBody PlayStartRequest request) {
        return new PlayStartResponse(playRecordService.start(shareCode, request.mode()));
    }

    @Operation(summary = "단계 통과", description = "한 단계를 통과할 때마다 부른다.")
    @PostMapping("/plays/{playId}/stages")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clearStage(@PathVariable String shareCode, @PathVariable Long playId,
                           @Valid @RequestBody StageClearRequest request) {
        playRecordService.clearStage(shareCode, playId, request.stage(), request.wrongCount());
    }

    @Operation(summary = "게임 끝", description = "상자 안의 성공 QR을 찍었을 때 부른다. 여러 번 불러도 안전하다.")
    @PostMapping("/plays/{playId}/finish")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void finish(@PathVariable String shareCode, @PathVariable Long playId) {
        playRecordService.finish(shareCode, playId);
    }
}
