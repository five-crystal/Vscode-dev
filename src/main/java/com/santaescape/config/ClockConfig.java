package com.santaescape.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

/**
 * 현재 시각을 알려 주는 Clock을 Bean으로 등록한다.
 *
 * <p>Service에서 LocalDateTime.now()를 바로 부르지 않고 Clock을 주입받아 쓰면,
 * 테스트에서 시각을 고정할 수 있어 "걸린 시간" 계산을 정확히 검증할 수 있다.</p>
 *
 * <p>서버가 어느 나라에 있든 한국 시간으로 기록하도록 시간대를 Asia/Seoul로 고정한다.</p>
 */
@Configuration
public class ClockConfig {

    @Bean
    public Clock clock() {
        return Clock.system(ZoneId.of("Asia/Seoul"));
    }
}
