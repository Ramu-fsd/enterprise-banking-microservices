package com.ram.fintech.cachettl.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ram.fintech.cachettl.model.CustomerProfile;
import com.ram.fintech.cachettl.repository.CustomerRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class CustomerProfileCacheService {
 private static final Duration CACHE_TTL = Duration.ofSeconds(30);
 private final StringRedisTemplate redis;
 private final CustomerRepository repository;
 private final ObjectMapper mapper;
 private final AtomicLong sourceReads = new AtomicLong();

 public CustomerProfileCacheService(StringRedisTemplate redis, CustomerRepository repository, ObjectMapper mapper) {
  this.redis=redis; this.repository=repository; this.mapper=mapper;
 }

 private String key(String id) { return "customer:profile:"+id; }

 public LookupResult get(String id) {
  String json=redis.opsForValue().get(key(id));
  if(json!=null) {
   try { return new LookupResult(mapper.readValue(json,CustomerProfile.class),"CACHE",sourceReads.get()); }
   catch(JsonProcessingException e) { redis.delete(key(id)); }
  }
  CustomerProfile profile=repository.find(id);
  sourceReads.incrementAndGet();
  if(profile==null) return new LookupResult(null,"NOT_FOUND",sourceReads.get());
  cache(profile);
  return new LookupResult(profile,"SOURCE",sourceReads.get());
 }

 public CustomerProfile updateSegment(String id,String segment) {
  CustomerProfile updated=repository.updateSegment(id,segment);
  if(updated!=null) redis.delete(key(id)); // cache-aside invalidation after source update
  return updated;
 }

 public void evict(String id) { redis.delete(key(id)); }
 public Long ttl(String id) { return redis.getExpire(key(id)); }
 public long sourceReads() { return sourceReads.get(); }

 private void cache(CustomerProfile profile) {
  try { redis.opsForValue().set(key(profile.customerId()),mapper.writeValueAsString(profile),CACHE_TTL); }
  catch(JsonProcessingException e) { throw new IllegalStateException("Could not serialize profile",e); }
 }

 public record LookupResult(CustomerProfile profile,String source,long sourceReads) {}
}
