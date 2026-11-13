package com.ram.fintech.rediscache.service;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ram.fintech.rediscache.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import java.time.Duration;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
class CustomerProfileServiceTest {
 @Test void cacheHitDoesNotReadRepositoryAgain() {
  StringRedisTemplate redis=mock(StringRedisTemplate.class);
  @SuppressWarnings("unchecked") ValueOperations<String,String> values=mock(ValueOperations.class);
  when(redis.opsForValue()).thenReturn(values);
  when(values.get("customer:profile:CUST-1001")).thenReturn("{\"customerId\":\"CUST-1001\",\"fullName\":\"Ananya Rao\",\"segment\":\"PREMIUM\",\"status\":\"ACTIVE\"}");
  CustomerProfileService service=new CustomerProfileService(redis,new CustomerRepository(),new ObjectMapper());
  var result=service.find("CUST-1001");
  assertThat(result.source()).isEqualTo("CACHE");
  assertThat(result.databaseReads()).isZero();
 }
 @Test void cacheMissLoadsAndCachesRepositoryValue() {
  StringRedisTemplate redis=mock(StringRedisTemplate.class);
  @SuppressWarnings("unchecked") ValueOperations<String,String> values=mock(ValueOperations.class);
  when(redis.opsForValue()).thenReturn(values);
  when(values.get("customer:profile:CUST-1002")).thenReturn(null);
  CustomerProfileService service=new CustomerProfileService(redis,new CustomerRepository(),new ObjectMapper());
  var result=service.find("CUST-1002");
  assertThat(result.source()).isEqualTo("DATABASE");
  assertThat(result.databaseReads()).isEqualTo(1);
  verify(values).set(eq("customer:profile:CUST-1002"),anyString(),eq(Duration.ofMinutes(5)));
 }
}
