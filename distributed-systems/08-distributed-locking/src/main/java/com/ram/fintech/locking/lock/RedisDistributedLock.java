package com.ram.fintech.locking.lock;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;
import java.time.Duration;
import java.util.List;
import java.util.UUID;

@Component
public class RedisDistributedLock {
 private final StringRedisTemplate redis;
 private static final DefaultRedisScript<Long> RELEASE_SCRIPT = new DefaultRedisScript<>(
   "if redis.call('get', KEYS[1]) == ARGV[1] then return redis.call('del', KEYS[1]) else return 0 end",
   Long.class);
 private static final DefaultRedisScript<Long> RENEW_SCRIPT = new DefaultRedisScript<>(
   "if redis.call('get', KEYS[1]) == ARGV[1] then return redis.call('pexpire', KEYS[1], ARGV[2]) else return 0 end",
   Long.class);

 public RedisDistributedLock(StringRedisTemplate redis) { this.redis = redis; }

 public LockResult acquire(String lockKey, Duration lease) {
  String token = UUID.randomUUID().toString();
  Boolean ok = redis.opsForValue().setIfAbsent(lockKey, token, lease);
  return new LockResult(Boolean.TRUE.equals(ok), lockKey, Boolean.TRUE.equals(ok) ? token : null, lease.toMillis());
 }

 public boolean release(String lockKey, String ownerToken) {
  Long result = redis.execute(RELEASE_SCRIPT, List.of(lockKey), ownerToken);
  return Long.valueOf(1).equals(result);
 }

 public boolean renew(String lockKey, String ownerToken, Duration newLease) {
  Long result = redis.execute(RENEW_SCRIPT, List.of(lockKey), ownerToken, Long.toString(newLease.toMillis()));
  return Long.valueOf(1).equals(result);
 }
}
