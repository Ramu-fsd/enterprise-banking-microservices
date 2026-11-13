package com.ram.fintech.ratelimit.service;

import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class RedisRateLimiterTest {
    @Test
    void allowsRequestsWithinLimit() {
        StringRedisTemplate redis = mock(StringRedisTemplate.class);
        when(redis.execute(any(RedisScript.class), anyList(), any(Object[].class))).thenReturn(3L);
        Clock clock = Clock.fixed(Instant.parse("2026-11-06T10:00:10Z"), ZoneOffset.UTC);
        RedisRateLimiter limiter = new RedisRateLimiter(redis, clock);

        var decision = limiter.check("mobile-app", 5, 60);

        assertThat(decision.allowed()).isTrue();
        assertThat(decision.remaining()).isEqualTo(2);
        assertThat(decision.retryAfterSeconds()).isEqualTo(50);
    }

    @Test
    void rejectsRequestsAboveLimit() {
        StringRedisTemplate redis = mock(StringRedisTemplate.class);
        when(redis.execute(any(RedisScript.class), anyList(), any(Object[].class))).thenReturn(6L);
        Clock clock = Clock.fixed(Instant.parse("2026-11-06T10:00:10Z"), ZoneOffset.UTC);
        RedisRateLimiter limiter = new RedisRateLimiter(redis, clock);

        var decision = limiter.check("mobile-app", 5, 60);

        assertThat(decision.allowed()).isFalse();
        assertThat(decision.remaining()).isZero();
    }
}
