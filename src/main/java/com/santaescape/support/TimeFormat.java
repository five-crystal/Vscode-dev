package com.santaescape.support;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 날짜와 시간을 화면용 한글 문자열로 바꾸는 도구.
 *
 * <p>JSP의 JSTL {@code <fmt:formatDate>}는 Java 8의 LocalDateTime을 지원하지 않는다.
 * 그래서 DTO를 만들 때 미리 문자열로 바꿔서 넘긴다.</p>
 */
public final class TimeFormat {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private TimeFormat() {
        // 정적 메서드만 있는 도구 클래스라서 객체를 만들지 못하게 막는다
    }

    /** 2026-12-24 20:30 형식. null이면 "-" */
    public static String dateTime(LocalDateTime time) {
        return time == null ? "-" : time.format(DATE_TIME);
    }

    /** "1시간 3분 20초", "3분 20초", "45초" 형식. null이면 "-" */
    public static String duration(Duration d) {
        if (d == null) {
            return "-";
        }
        long hours = d.toHours();
        int minutes = d.toMinutesPart();
        int seconds = d.toSecondsPart();
        if (hours > 0) {
            return hours + "시간 " + minutes + "분 " + seconds + "초";
        }
        if (minutes > 0) {
            return minutes + "분 " + seconds + "초";
        }
        return seconds + "초";
    }
}
