package com.santaescape.support;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import java.time.Instant;
import java.time.ZoneId;

/**
 * 테스트에서 진짜 시계 대신 {@link MutableClock}을 쓰게 한다.
 * {@link Primary}: 같은 타입(Clock) Bean이 둘이면 이것을 먼저 주입한다.
 */
@TestConfiguration
public class TestClockConfig {

    @Bean
    @Primary
    public MutableClock testClock() {
        return new MutableClock(Instant.parse("2026-12-24T11:00:00Z"), ZoneId.of("Asia/Seoul"));
    }
}
