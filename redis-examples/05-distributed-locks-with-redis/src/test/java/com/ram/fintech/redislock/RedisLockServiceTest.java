package com.ram.fintech.redislock;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.script.RedisScript;

class RedisLockServiceTest {
    @SuppressWarnings("unchecked")
    @Test
    void acquireReturnsTokenWhenRedisGrantsLock() {
        StringRedisTemplate template = mock(StringRedisTemplate.class);
        ValueOperations<String, String> values = mock(ValueOperations.class);
        when(template.opsForValue()).thenReturn(values);
        when(values.setIfAbsent(anyString(), anyString(), any(Duration.class))).thenReturn(true);

        RedisLockService service = new RedisLockService(template);
        RedisLockService.LockAcquisition result = service.acquire("payment-batch", Duration.ofSeconds(15));

        assertTrue(result.acquired());
        assertNotNull(result.ownerToken());
        assertEquals(15_000, result.leaseMillis());
    }

    @Test
    void acquireReportsContentionWhenKeyAlreadyExists() {
        StringRedisTemplate template = mock(StringRedisTemplate.class);
        ValueOperations<String, String> values = mock(ValueOperations.class);
        when(template.opsForValue()).thenReturn(values);
        when(values.setIfAbsent(anyString(), anyString(), any(Duration.class))).thenReturn(false);

        RedisLockService.LockAcquisition result =
                new RedisLockService(template).acquire("payment-batch", Duration.ofSeconds(15));

        assertFalse(result.acquired());
        assertNull(result.ownerToken());
    }

    @Test
    void rejectsNonPositiveLease() {
        RedisLockService service = new RedisLockService(mock(StringRedisTemplate.class));
        assertThrows(IllegalArgumentException.class,
                () -> service.acquire("payment-batch", Duration.ZERO));
    }
}
