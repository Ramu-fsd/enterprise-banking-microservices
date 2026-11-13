package com.ram.fintech.platform.ratelimit;
import java.util.List;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;
@Component
public class RateLimitService {
 private static final DefaultRedisScript<Long> SCRIPT=new DefaultRedisScript<>(
  "local n=redis.call('INCR',KEYS[1]); if n==1 then redis.call('EXPIRE',KEYS[1],ARGV[1]); end; return n",Long.class);
 private final StringRedisTemplate redis;
 public RateLimitService(StringRedisTemplate redis){this.redis=redis;}
 public boolean allow(String client,long limit,long seconds){
  Long count=redis.execute(SCRIPT,List.of("fintech:rate-limit:"+client),Long.toString(seconds));
  return count!=null&&count<=limit;
 }
}
