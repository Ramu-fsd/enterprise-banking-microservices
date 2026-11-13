package com.ram.fintech.redisops;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

class RedisOperationServiceTest {
    @Test
    void returnsCachedValueOnHit() {
        StringRedisTemplate redis = mock(StringRedisTemplate.class);
        @SuppressWarnings("unchecked")
        ValueOperations<String, String> values = mock(ValueOperations.class);
        when(redis.opsForValue()).thenReturn(values);
        when(values.get("customer:CUST-1001")).thenReturn("cached-customer");

        RedisOperationService service = new RedisOperationService(redis, new SimpleMeterRegistry());
        RedisOperationService.CacheResult result = service.getOrLoad("customer:CUST-1001");

        assertEquals("cached-customer", result.value());
        assertEquals("HIT", result.cacheStatus());
        assertFalse(result.fallbackUsed());
    }
}
