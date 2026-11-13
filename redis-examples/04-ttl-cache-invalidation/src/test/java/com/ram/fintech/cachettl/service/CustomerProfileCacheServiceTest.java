package com.ram.fintech.cachettl.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ram.fintech.cachettl.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import java.time.Duration;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class CustomerProfileCacheServiceTest {
 @Test void cacheMissLoadsSourceAndSetsTtl() {
  StringRedisTemplate redis=mock(StringRedisTemplate.class);
  @SuppressWarnings("unchecked") ValueOperations<String,String> values=mock(ValueOperations.class);
  when(redis.opsForValue()).thenReturn(values);
  when(values.get("customer:profile:CUST-2001")).thenReturn(null);
  CustomerProfileCacheService service=new CustomerProfileCacheService(redis,new CustomerRepository(),new ObjectMapper());

  var result=service.get("CUST-2001");

  assertThat(result.source()).isEqualTo("SOURCE");
  assertThat(result.sourceReads()).isEqualTo(1);
  verify(values).set(eq("customer:profile:CUST-2001"),anyString(),eq(Duration.ofSeconds(30)));
 }
 @Test void sourceUpdateInvalidatesCachedValue() {
  StringRedisTemplate redis=mock(StringRedisTemplate.class);
  CustomerProfileCacheService service=new CustomerProfileCacheService(redis,new CustomerRepository(),new ObjectMapper());

  var updated=service.updateSegment("CUST-2001","GOLD");

  assertThat(updated.segment()).isEqualTo("GOLD");
  assertThat(updated.version()).isEqualTo(2);
  verify(redis).delete("customer:profile:CUST-2001");
 }
}
