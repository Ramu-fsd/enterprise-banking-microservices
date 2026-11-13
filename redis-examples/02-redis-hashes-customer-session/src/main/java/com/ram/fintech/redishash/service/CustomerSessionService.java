package com.ram.fintech.redishash.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.util.Map;

@Service
public class CustomerSessionService {
 private final StringRedisTemplate redis;
 private static final Duration SESSION_TTL = Duration.ofMinutes(30);
 public CustomerSessionService(StringRedisTemplate redis) { this.redis = redis; }

 private String key(String sessionId) { return "customer:session:" + sessionId; }

 public void create(String sessionId, Map<String,String> attributes) {
  String key = key(sessionId);
  redis.delete(key);
  if (!attributes.isEmpty()) redis.opsForHash().putAll(key, attributes);
  redis.expire(key, SESSION_TTL);
 }

 public Map<Object,Object> get(String sessionId) {
  return redis.opsForHash().entries(key(sessionId));
 }

 public void updateAttribute(String sessionId, String field, String value) {
  String key = key(sessionId);
  redis.opsForHash().put(key, field, value);
  redis.expire(key, SESSION_TTL);
 }

 public boolean deleteAttribute(String sessionId, String field) {
  return redis.opsForHash().delete(key(sessionId), field) > 0;
 }

 public boolean delete(String sessionId) {
  return Boolean.TRUE.equals(redis.delete(key(sessionId)));
 }

 public Long ttlSeconds(String sessionId) {
  return redis.getExpire(key(sessionId));
 }
}
