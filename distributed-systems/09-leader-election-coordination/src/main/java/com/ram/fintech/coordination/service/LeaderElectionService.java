package com.ram.fintech.coordination.service;

import com.ram.fintech.coordination.model.LeaderStatus;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.util.List;
import java.util.UUID;

@Service
public class LeaderElectionService {
 private final StringRedisTemplate redis;
 private static final DefaultRedisScript<Long> RELEASE = new DefaultRedisScript<>(
  "if redis.call('get', KEYS[1]) == ARGV[1] then return redis.call('del', KEYS[1]) else return 0 end", Long.class);
 private static final DefaultRedisScript<Long> RENEW = new DefaultRedisScript<>(
  "if redis.call('get', KEYS[1]) == ARGV[1] then return redis.call('expire', KEYS[1], ARGV[2]) else return 0 end", Long.class);

 public LeaderElectionService(StringRedisTemplate redis) { this.redis=redis; }

 public LeaderStatus campaign(String cluster, String nodeId, long leaseSeconds) {
  String key=key(cluster);
  Boolean won=redis.opsForValue().setIfAbsent(key,nodeId,Duration.ofSeconds(leaseSeconds));
  return new LeaderStatus(cluster,nodeId,Boolean.TRUE.equals(won),key,leaseSeconds);
 }

 public boolean renew(String cluster,String nodeId,long leaseSeconds) {
  return Long.valueOf(1).equals(redis.execute(RENEW,List.of(key(cluster)),nodeId,Long.toString(leaseSeconds)));
 }

 public boolean resign(String cluster,String nodeId) {
  return Long.valueOf(1).equals(redis.execute(RELEASE,List.of(key(cluster)),nodeId));
 }

 public String currentLeader(String cluster) { return redis.opsForValue().get(key(cluster)); }

 private String key(String cluster) { return "leader-election:"+cluster; }
}
