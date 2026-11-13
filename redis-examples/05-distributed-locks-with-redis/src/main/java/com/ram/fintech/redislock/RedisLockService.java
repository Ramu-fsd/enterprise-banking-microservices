package com.ram.fintech.redislock;

import java.time.Duration;
import java.util.UUID;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

@Service
public class RedisLockService {
    private static final DefaultRedisScript<Long> RELEASE_SCRIPT = new DefaultRedisScript<>(
            "if redis.call('get', KEYS[1]) == ARGV[1] then " +
            "return redis.call('del', KEYS[1]) else return 0 end", Long.class);

    private static final DefaultRedisScript<Long> RENEW_SCRIPT = new DefaultRedisScript<>(
            "if redis.call('get', KEYS[1]) == ARGV[1] then " +
            "return redis.call('pexpire', KEYS[1], ARGV[2]) else return 0 end", Long.class);

    private final StringRedisTemplate redisTemplate;

    public RedisLockService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public LockAcquisition acquire(String resource, Duration lease) {
        validate(resource, lease);
        String key = lockKey(resource);
        String token = UUID.randomUUID().toString();
        Boolean acquired = redisTemplate.opsForValue().setIfAbsent(key, token, lease);
        return new LockAcquisition(Boolean.TRUE.equals(acquired), Boolean.TRUE.equals(acquired) ? token : null,
                lease.toMillis());
    }

    public boolean release(String resource, String token) {
        requireToken(token);
        Long result = redisTemplate.execute(RELEASE_SCRIPT, java.util.List.of(lockKey(resource)), token);
        return Long.valueOf(1L).equals(result);
    }

    public boolean renew(String resource, String token, Duration lease) {
        requireToken(token);
        if (lease == null || lease.isZero() || lease.isNegative()) {
            throw new IllegalArgumentException("Lease duration must be positive");
        }
        Long result = redisTemplate.execute(RENEW_SCRIPT, java.util.List.of(lockKey(resource)),
                token, Long.toString(lease.toMillis()));
        return Long.valueOf(1L).equals(result);
    }

    private static String lockKey(String resource) {
        if (resource == null || resource.isBlank()) {
            throw new IllegalArgumentException("Resource must not be blank");
        }
        return "lock:{" + resource.trim() + "}";
    }

    private static void validate(String resource, Duration lease) {
        lockKey(resource);
        if (lease == null || lease.isZero() || lease.isNegative() || lease.toMillis() < 1) {
            throw new IllegalArgumentException("Lease duration must be at least 1 millisecond");
        }
    }

    private static void requireToken(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Owner token must not be blank");
        }
    }

    public record LockAcquisition(boolean acquired, String ownerToken, long leaseMillis) {}
}
