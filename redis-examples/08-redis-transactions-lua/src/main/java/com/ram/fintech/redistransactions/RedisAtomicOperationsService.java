package com.ram.fintech.redistransactions;

import java.util.List;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

@Service
public class RedisAtomicOperationsService {
    private static final DefaultRedisScript<Long> RESERVE_SCRIPT = new DefaultRedisScript<>(
            "local available = tonumber(redis.call('GET', KEYS[1]) or '0') " +
            "local requested = tonumber(ARGV[1]) " +
            "if requested <= 0 then return -1 end " +
            "if available < requested then return 0 end " +
            "redis.call('DECRBY', KEYS[1], requested) " +
            "return 1", Long.class);

    private final StringRedisTemplate redis;

    public RedisAtomicOperationsService(StringRedisTemplate redis) {
        this.redis = redis;
    }

    public boolean reserveInventory(String sku, long quantity) {
        if (sku == null || sku.isBlank()) throw new IllegalArgumentException("sku must not be blank");
        if (quantity <= 0) throw new IllegalArgumentException("quantity must be positive");
        Long result = redis.execute(RESERVE_SCRIPT, List.of("inventory:{" + sku.trim() + "}:available"),
                Long.toString(quantity));
        return Long.valueOf(1L).equals(result);
    }

    public void setAvailableInventory(String sku, long quantity) {
        if (sku == null || sku.isBlank()) throw new IllegalArgumentException("sku must not be blank");
        if (quantity < 0) throw new IllegalArgumentException("quantity cannot be negative");
        redis.opsForValue().set("inventory:{" + sku.trim() + "}:available", Long.toString(quantity));
    }

    public String getAvailableInventory(String sku) {
        return redis.opsForValue().get("inventory:{" + sku.trim() + "}:available");
    }
}
