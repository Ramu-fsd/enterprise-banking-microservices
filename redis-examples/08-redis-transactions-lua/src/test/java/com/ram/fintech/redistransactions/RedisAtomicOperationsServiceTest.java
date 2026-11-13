package com.ram.fintech.redistransactions;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.script.RedisScript;

class RedisAtomicOperationsServiceTest {
    @Test
    void reservesWhenScriptReturnsOne() {
        StringRedisTemplate redis = mock(StringRedisTemplate.class);
        when(redis.execute(any(RedisScript.class), anyList(), anyString())).thenReturn(1L);

        RedisAtomicOperationsService service = new RedisAtomicOperationsService(redis);
        assertTrue(service.reserveInventory("SKU-100", 2));
    }

    @Test
    void reportsInsufficientInventoryWhenScriptReturnsZero() {
        StringRedisTemplate redis = mock(StringRedisTemplate.class);
        when(redis.execute(any(RedisScript.class), anyList(), anyString())).thenReturn(0L);

        RedisAtomicOperationsService service = new RedisAtomicOperationsService(redis);
        assertFalse(service.reserveInventory("SKU-100", 2));
    }

    @Test
    void rejectsNonPositiveQuantity() {
        RedisAtomicOperationsService service = new RedisAtomicOperationsService(mock(StringRedisTemplate.class));
        assertThrows(IllegalArgumentException.class, () -> service.reserveInventory("SKU-100", 0));
    }
}
