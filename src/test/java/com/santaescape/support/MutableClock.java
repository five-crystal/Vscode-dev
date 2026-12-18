package com.santaescape.support;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;

/**
 * 테스트용 시계. 원하는 만큼 시간을 앞으로 돌릴 수 있다.
 * "3분 뒤에 단계를 통과했다" 같은 상황을 기다리지 않고 만들 수 있다.
 */
public class MutableClock extends Clock {

    private Instant now;
    private final ZoneId zone;

    public MutableClock(Instant start, ZoneId zone) {
        this.now = start;
        this.zone = zone;
    }

    /** 시간을 앞으로 돌린다 */
    public void advance(Duration d) {
        now = now.plus(d);
    }

    @Override
    public ZoneId getZone() { return zone; }

    @Override
    public Clock withZone(ZoneId zone) { return new MutableClock(now, zone); }

    @Override
    public Instant instant() { return now; }
}
