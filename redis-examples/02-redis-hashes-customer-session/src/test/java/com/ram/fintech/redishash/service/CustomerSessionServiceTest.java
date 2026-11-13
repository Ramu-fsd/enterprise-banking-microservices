package com.ram.fintech.redishash.service;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import java.time.Duration;
import java.util.Map;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.assertThat;

class CustomerSessionServiceTest {
 @Test void createsHashAndSetsExpiry() {
  StringRedisTemplate redis = mock(StringRedisTemplate.class);
  @SuppressWarnings("unchecked") HashOperations<String,Object,Object> hashes = mock(HashOperations.class);
  when(redis.opsForHash()).thenReturn(hashes);
  CustomerSessionService service = new CustomerSessionService(redis);
  service.create("S-100", Map.of("customerId","C-100","channel","MOBILE"));
  verify(hashes).putAll("customer:session:S-100", Map.of("customerId","C-100","channel","MOBILE"));
  verify(redis).expire("customer:session:S-100", Duration.ofMinutes(30));
 }
 @Test void updatesSingleHashField() {
  StringRedisTemplate redis = mock(StringRedisTemplate.class);
  @SuppressWarnings("unchecked") HashOperations<String,Object,Object> hashes = mock(HashOperations.class);
  when(redis.opsForHash()).thenReturn(hashes);
  CustomerSessionService service = new CustomerSessionService(redis);
  service.updateAttribute("S-200","lastActivity","2026-11-06T10:00:00Z");
  verify(hashes).put("customer:session:S-200","lastActivity","2026-11-06T10:00:00Z");
 }
}
