package com.santaescape.dto.api;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;

/**
 * [DTO / API 요청] 단계 하나를 통과했다는 알림.
 *
 * @param stage       find / collect / maze / quiz / lock
 * @param wrongCount  이 단계에서 틀린 횟수 (0 이상)
 */
public record StageClearRequest(
        @Pattern(regexp = "find|collect|maze|quiz|lock", message = "알 수 없는 단계입니다.")
        String stage,

        @Min(value = 0, message = "틀린 횟수는 0 이상이어야 합니다.")
        @Max(value = 999, message = "틀린 횟수가 너무 큽니다.")
        int wrongCount
) {
}
