package com.ram.fintech.platform.account;
import java.time.Duration;
import java.util.concurrent.ThreadLocalRandom;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ram.fintech.platform.cache.RedisLockService;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
@Service
public class AccountQueryService {
 private static final String CACHE="fintech:account-summary:", LOCK="fintech:lock:account-summary:";
 private final AccountRepository repo; private final StringRedisTemplate redis;
 private final ObjectMapper mapper; private final RedisLockService locks; private final MeterRegistry meters;
 private final Duration ttl,lockTtl;
 public AccountQueryService(AccountRepository repo,StringRedisTemplate redis,ObjectMapper mapper,
   RedisLockService locks,MeterRegistry meters,
   @Value("${app.cache.account-ttl:2m}") Duration ttl,
   @Value("${app.cache.lock-ttl:8s}") Duration lockTtl){
  this.repo=repo;this.redis=redis;this.mapper=mapper;this.locks=locks;this.meters=meters;this.ttl=ttl;this.lockTtl=lockTtl;
 }
 public AccountSummary get(Long id){
  AccountSummary hit=read(id);
  if(hit!=null){meters.counter("fintech.account.cache.hit").increment();return hit;}
  meters.counter("fintech.account.cache.miss").increment();
  String lockKey=LOCK+id, token=locks.acquire(lockKey,lockTtl);
  if(token!=null){try{
   hit=read(id); if(hit!=null)return hit;
   return loadAndCache(id);
  }finally{locks.release(lockKey,token);}}
  for(int i=0;i<15;i++){try{Thread.sleep(40);}catch(InterruptedException e){
   Thread.currentThread().interrupt();throw new IllegalStateException("Interrupted waiting for cache fill",e);}
   hit=read(id);if(hit!=null)return hit;}
  return loadAndCache(id);
 }
 public void evict(Long id){redis.delete(CACHE+id);}
 private AccountSummary loadAndCache(Long id){
  AccountEntity a=repo.findById(id).orElseThrow(()->new AccountNotFoundException(id));
  AccountSummary s=new AccountSummary(a.getId(),a.getBalance(),a.getVersion());
  try{redis.opsForValue().set(CACHE+id,mapper.writeValueAsString(s),ttl.plusSeconds(ThreadLocalRandom.current().nextLong(0,16)));}
  catch(JsonProcessingException e){throw new IllegalStateException("Account cache serialization failed",e);}
  return s;
 }
 private AccountSummary read(Long id){
  String json=redis.opsForValue().get(CACHE+id);if(json==null)return null;
  try{return mapper.readValue(json,AccountSummary.class);}
  catch(JsonProcessingException e){redis.delete(CACHE+id);return null;}
 }
}
