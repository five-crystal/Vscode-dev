package com.santaescape.dto.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * [DTO / API 요청] 플레이 시작. 아이가 시작 QR을 찍으면 게임이 보낸다.
 *
 * @param mode together / easy / hard
 */
public record PlayStartRequest(
        @NotBlank
        @Pattern(regexp = "together|easy|hard", message = "mode는 together, easy, hard 중 하나여야 합니다.")
        String mode
) {
}
