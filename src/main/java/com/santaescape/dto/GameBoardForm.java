package com.santaescape.dto;

import com.santaescape.model.GameBoard;
import com.santaescape.model.RoomIcon;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * [DTO] 게임 판 만들기 / 고치기 화면의 입력값.
 *
 * <p>공유 코드, 작성자, 시각처럼 사용자가 정하면 안 되는 값은 여기 없다.
 * 그 값들은 Service가 직접 채운다.</p>
 */
public record GameBoardForm(

        @NotBlank(message = "판 이름을 입력해 주세요.")
        @Size(max = 50, message = "판 이름은 50자 이내로 입력해 주세요.")
        String title,

        @NotBlank(message = "공간 1 이름을 입력해 주세요.")
        @Size(max = 20, message = "공간 이름은 20자 이내로 입력해 주세요.")
        String room1Name,
        @Pattern(regexp = RoomIcon.PATTERN, message = "공간 그림을 골라 주세요.")
        String room1Icon,

        @NotBlank(message = "공간 2 이름을 입력해 주세요.")
        @Size(max = 20, message = "공간 이름은 20자 이내로 입력해 주세요.")
        String room2Name,
        @Pattern(regexp = RoomIcon.PATTERN, message = "공간 그림을 골라 주세요.")
        String room2Icon,

        @NotBlank(message = "공간 3 이름을 입력해 주세요.")
        @Size(max = 20, message = "공간 이름은 20자 이내로 입력해 주세요.")
        String room3Name,
        @Pattern(regexp = RoomIcon.PATTERN, message = "공간 그림을 골라 주세요.")
        String room3Icon,

        @NotBlank(message = "자물쇠 비밀번호를 입력해 주세요.")
        @Pattern(regexp = "^\\d{3}$", message = "자물쇠 비밀번호는 숫자 3자리로 입력해 주세요.")
        String lockCode,

        @NotBlank(message = "진짜 선물 위치를 입력해 주세요.")
        @Size(max = 100, message = "선물 위치는 100자 이내로 입력해 주세요.")
        String giftPlace
) {

    /** 새 판을 만들 때 미리 채워 둘 기본값 (예전 게임의 기본 설정과 같다) */
    public static GameBoardForm defaults() {
        return new GameBoardForm("우리 집 크리스마스",
                "거실", "sofa", "주방", "pot", "트리 밑", "tree",
                "000", "엄마 아빠에게 물어봐! 산타 할아버지가 알려주셨대");
    }

    /** 고치기 화면: 저장된 판의 값으로 폼을 채운다 (Model → DTO) */
    public static GameBoardForm from(GameBoard b) {
        return new GameBoardForm(b.getTitle(),
                b.getRoom1Name(), b.getRoom1Icon(),
                b.getRoom2Name(), b.getRoom2Icon(),
                b.getRoom3Name(), b.getRoom3Icon(),
                b.getLockCode(), b.getGiftPlace());
    }

    /** 폼 값을 Model에 옮겨 담는다 (DTO → Model). 앞뒤 공백은 지운다. */
    public void applyTo(GameBoard b) {
        b.setTitle(title.strip());
        b.setRoom1Name(room1Name.strip());
        b.setRoom1Icon(room1Icon);
        b.setRoom2Name(room2Name.strip());
        b.setRoom2Icon(room2Icon);
        b.setRoom3Name(room3Name.strip());
        b.setRoom3Icon(room3Icon);
        b.setLockCode(lockCode);
        b.setGiftPlace(giftPlace.strip());
    }
}
