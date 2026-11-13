package com.ram.fintech.rediscache.service;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ram.fintech.rediscache.model.CustomerProfile;
import com.ram.fintech.rediscache.repository.CustomerRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
@Service
public class CustomerProfileService {
 private final StringRedisTemplate redis;
 private final CustomerRepository repository;
 private final ObjectMapper mapper;
 private final AtomicLong databaseReads = new AtomicLong();
 public CustomerProfileService(StringRedisTemplate redis, CustomerRepository repository, ObjectMapper mapper) {
  this.redis=redis; this.repository=repository; this.mapper=mapper;
 }
 public LookupResult find(String id) {
  String key="customer:profile:"+id;
  String cached=redis.opsForValue().get(key);
  if(cached!=null) {
   try { return new LookupResult(mapper.readValue(cached,CustomerProfile.class),"CACHE",databaseReads.get()); }
   catch(JsonProcessingException e) { redis.delete(key); }
  }
  CustomerProfile profile=repository.findById(id);
  databaseReads.incrementAndGet();
  if(profile==null) return new LookupResult(null,"NOT_FOUND",databaseReads.get());
  try { redis.opsForValue().set(key,mapper.writeValueAsString(profile),Duration.ofMinutes(5)); }
  catch(JsonProcessingException e) { throw new IllegalStateException("Unable to serialize customer profile",e); }
  return new LookupResult(profile,"DATABASE",databaseReads.get());
 }
 public void evict(String id) { redis.delete("customer:profile:"+id); }
 public long databaseReadCount() { return databaseReads.get(); }
 public record LookupResult(CustomerProfile customer,String source,long databaseReads) {}
}
