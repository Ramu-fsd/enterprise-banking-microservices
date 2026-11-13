package com.ram.fintech.locking;

import com.ram.fintech.locking.lock.RedisDistributedLock;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import java.time.Duration;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class RedisDistributedLockTest {
 @Test void releaseOnlyDeletesLockOwnedByCaller() {
  StringRedisTemplate redis=mock(StringRedisTemplate.class);
  @SuppressWarnings("unchecked") ValueOperations<String,String> values=mock(ValueOperations.class);
  when(redis.opsForValue()).thenReturn(values);
  when(values.setIfAbsent(anyString(),anyString(),any(Duration.class))).thenReturn(true);
  when(redis.execute(any(),anyList(),any())).thenReturn(0L);
  RedisDistributedLock lock=new RedisDistributedLock(redis);
  var acquired=lock.acquire("lock:account-1",Duration.ofSeconds(10));
  assertThat(acquired.acquired()).isTrue();
  assertThat(lock.release("lock:account-1","not-the-owner")).isFalse();
 }
}
