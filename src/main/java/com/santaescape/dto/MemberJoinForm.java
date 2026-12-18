package com.santaescape.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * [DTO] 회원가입 화면에서 넘어오는 입력값.
 *
 * <p>DTO(Data Transfer Object)는 계층 사이에서 데이터를 옮기는 그릇이다.
 * Model(Member)과 따로 두는 이유:</p>
 * <ul>
 *   <li>화면에만 있는 값(비밀번호 확인)을 Model에 섞지 않는다.</li>
 *   <li>사용자가 보내면 안 되는 값(id, 가입 시각)을 아예 받을 수 없게 한다.</li>
 *   <li>입력 검증 규칙(@NotBlank 등)을 화면 기준으로 붙일 수 있다.</li>
 * </ul>
 *
 * <p>Java의 record로 만들어서 getter, equals, toString을 따로 쓰지 않는다.
 * Spring MVC는 폼 값을 record의 생성자로 바로 넣어 준다.</p>
 */
public record MemberJoinForm(

        @NotBlank(message = "아이디를 입력해 주세요.")
        @Pattern(regexp = "^[a-z0-9]{4,20}$", message = "아이디는 영문 소문자와 숫자 4~20자로 입력해 주세요.")
        String loginId,

        @NotBlank(message = "비밀번호를 입력해 주세요.")
        @Size(min = 8, max = 50, message = "비밀번호는 8자 이상으로 입력해 주세요.")
        String password,

        @NotBlank(message = "비밀번호를 한 번 더 입력해 주세요.")
        String passwordConfirm,

        @NotBlank(message = "이름을 입력해 주세요.")
        @Size(max = 20, message = "이름은 20자 이내로 입력해 주세요.")
        String nickname
) {

    /** 처음 화면을 열 때 쓰는 빈 폼 */
    public static MemberJoinForm empty() {
        return new MemberJoinForm("", "", "", "");
    }

    /** 비밀번호와 비밀번호 확인이 같은지 */
    public boolean passwordsMatch() {
        return password != null && password.equals(passwordConfirm);
    }
}
