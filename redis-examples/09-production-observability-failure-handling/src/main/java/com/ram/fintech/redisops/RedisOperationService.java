package com.ram.fintech.redisops;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class RedisOperationService {
    private final StringRedisTemplate redis;
    private final MeterRegistry meterRegistry;

    public RedisOperationService(StringRedisTemplate redis, MeterRegistry meterRegistry) {
        this.redis = redis;
        this.meterRegistry = meterRegistry;
    }

    public CacheResult getOrLoad(String key) {
        long started = System.nanoTime();
        try {
            String cached = redis.opsForValue().get(key);
            meterRegistry.counter("redis.cache.requests", "result", cached == null ? "miss" : "hit").increment();
            if (cached != null) {
                meterRegistry.timer("redis.operation.duration", "operation", "get").record(System.nanoTime() - started, TimeUnit.NANOSECONDS);
                return new CacheResult(cached, "HIT", false);
            }
            String value = "demo-value-for-" + key;
            redis.opsForValue().set(key, value, Duration.ofMinutes(5));
            meterRegistry.timer("redis.operation.duration", "operation", "get_or_load").record(System.nanoTime() - started, TimeUnit.NANOSECONDS);
            return new CacheResult(value, "MISS", false);
        } catch (RedisConnectionFailureException ex) {
            meterRegistry.counter("redis.failures", "operation", "get_or_load").increment();
            // Explicit demo policy: fail open for this non-critical cache read.
            return new CacheResult("fallback-value-for-" + key, "BYPASS", true);
        }
    }

    public RedisHealthResult ping() {
        long started = System.nanoTime();
        try {
            String response = redis.getConnectionFactory().getConnection().ping();
            meterRegistry.timer("redis.operation.duration", "operation", "ping").record(System.nanoTime() - started, TimeUnit.NANOSECONDS);
            return new RedisHealthResult("UP", response);
        } catch (Exception ex) {
            meterRegistry.counter("redis.failures", "operation", "ping").increment();
            return new RedisHealthResult("DOWN", ex.getClass().getSimpleName());
        }
    }

    public record CacheResult(String value, String cacheStatus, boolean fallbackUsed) {}
    public record RedisHealthResult(String status, String detail) {}
}
