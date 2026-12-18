package com.santaescape.support;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/** 단위 테스트: 스프링 없이 순수 자바만으로 빠르게 검사한다 */
class TimeFormatTest {

    @Test
    void 걸린_시간을_한글로_보여준다() {
        assertThat(TimeFormat.duration(Duration.ofSeconds(45))).isEqualTo("45초");
        assertThat(TimeFormat.duration(Duration.ofSeconds(200))).isEqualTo("3분 20초");
        assertThat(TimeFormat.duration(Duration.ofSeconds(3_800))).isEqualTo("1시간 3분 20초");
        assertThat(TimeFormat.duration(null)).isEqualTo("-");
    }

    @Test
    void 날짜는_분까지_보여준다() {
        assertThat(TimeFormat.dateTime(LocalDateTime.of(2026, 12, 24, 20, 5, 59))).isEqualTo("2026-12-24 20:05");
    }
}
