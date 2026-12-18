package com.santaescape.model;

import java.util.Arrays;

/**
 * [Model] 게임 단계. 선언 순서가 곧 진행 순서다.
 *
 * <p>find(과일 찾기) → collect(재료 모으기) → maze(미로) → quiz(퀴즈) → lock(자물쇠)</p>
 */
public enum Stage {

    FIND("find", "과일 찾기"),
    COLLECT("collect", "재료 모으기"),
    MAZE("maze", "미로 탈출"),
    QUIZ("quiz", "빈칸 퀴즈"),
    LOCK("lock", "자물쇠 열기");

    private final String code;
    private final String label;

    Stage(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public String code() { return code; }
    public String label() { return label; }

    public static Stage fromCode(String code) {
        return Arrays.stream(values())
                .filter(s -> s.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("알 수 없는 단계: " + code));
    }
}
