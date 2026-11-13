package com.ram.fintech.coordination;
import com.ram.fintech.coordination.service.LeaderElectionService;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import java.time.Duration;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class LeaderElectionServiceTest {
 @Test void onlyFirstNodeWinsCampaign() {
  StringRedisTemplate redis=mock(StringRedisTemplate.class);
  @SuppressWarnings("unchecked") ValueOperations<String,String> values=mock(ValueOperations.class);
  when(redis.opsForValue()).thenReturn(values);
  when(values.setIfAbsent(eq("leader-election:payments"),anyString(),any(Duration.class))).thenReturn(true,false);
  LeaderElectionService service=new LeaderElectionService(redis);
  assertThat(service.campaign("payments","node-a",15).leader()).isTrue();
  assertThat(service.campaign("payments","node-b",15).leader()).isFalse();
 }
}
