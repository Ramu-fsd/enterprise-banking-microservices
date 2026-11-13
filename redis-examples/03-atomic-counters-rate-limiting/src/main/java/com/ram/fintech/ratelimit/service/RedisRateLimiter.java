package com.ram.fintech.ratelimit.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import java.time.Clock;
import java.util.List;

@Service
public class RedisRateLimiter {
    private static final DefaultRedisScript<Long> INCREMENT_AND_SET_TTL = new DefaultRedisScript<>(
        "local current = redis.call('INCR', KEYS[1]); " +
        "if current == 1 then redis.call('EXPIRE', KEYS[1], ARGV[1]); end; " +
        "return current", Long.class);

    private final StringRedisTemplate redis;
    private final Clock clock;

    public RedisRateLimiter(StringRedisTemplate redis) {
        this(redis, Clock.systemUTC());
    }

    RedisRateLimiter(StringRedisTemplate redis, Clock clock) {
        this.redis = redis;
        this.clock = clock;
    }

    public RateLimitDecision check(String clientId, long limit, long windowSeconds) {
        if (clientId == null || clientId.isBlank()) throw new IllegalArgumentException("clientId is required");
        if (limit < 1 || windowSeconds < 1) throw new IllegalArgumentException("limit and windowSeconds must be positive");

        long window = Math.floorDiv(clock.instant().getEpochSecond(), windowSeconds);
        String key = "rate-limit:" + clientId + ":" + window;
        Long count = redis.execute(INCREMENT_AND_SET_TTL, List.of(key), Long.toString(windowSeconds));
        if (count == null) throw new IllegalStateException("Redis did not return a counter value");

        long remaining = Math.max(0, limit - count);
        long secondsIntoWindow = Math.floorMod(clock.instant().getEpochSecond(), windowSeconds);
        long retryAfter = windowSeconds - secondsIntoWindow;
        return new RateLimitDecision(count <= limit, limit, remaining, retryAfter);
    }
}
