package com.santaescape.model;

import java.util.Arrays;

/**
 * [Model] 게임 난이도.
 *
 * <p>DB와 API에는 code(영문 소문자)로 저장하고, 화면에는 label(한글)로 보여 준다.
 * 문자열을 여기저기 흩어 쓰지 않고 enum 한 곳에 모아 두면 오타를 막고 바꾸기도 쉽다.</p>
 */
public enum GameMode {

    TOGETHER("together", "함께 하기"),
    EASY("easy", "쉬운 버전"),
    HARD("hard", "어려운 버전");

    private final String code;
    private final String label;

    GameMode(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public String code() { return code; }
    public String label() { return label; }

    /** code 문자열로 enum 찾기. 모르는 값이면 IllegalArgumentException */
    public static GameMode fromCode(String code) {
        return Arrays.stream(values())
                .filter(m -> m.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("알 수 없는 난이도: " + code));
    }
}
