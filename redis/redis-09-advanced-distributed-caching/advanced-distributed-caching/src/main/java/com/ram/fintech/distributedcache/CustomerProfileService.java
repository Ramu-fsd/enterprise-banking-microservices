package com.ram.fintech.distributedcache;

import java.time.Duration;
import java.util.concurrent.ThreadLocalRandom;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class CustomerProfileService {
    private static final String CACHE_PREFIX = "fintech:customer-profile:";
    private static final String LOCK_PREFIX = "fintech:lock:customer-profile:";

    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;
    private final CustomerRepository repository;
    private final RedisLockService lockService;
    private final Duration cacheTtl;
    private final Duration lockTtl;
    private final int maxWaitAttempts;
    private final long waitMillis;

    public CustomerProfileService(
            StringRedisTemplate redis,
            ObjectMapper objectMapper,
            CustomerRepository repository,
            RedisLockService lockService,
            @Value("${app.cache.ttl:5m}") Duration cacheTtl,
            @Value("${app.cache.lock-ttl:10s}") Duration lockTtl,
            @Value("${app.cache.max-wait-attempts:20}") int maxWaitAttempts,
            @Value("${app.cache.wait-millis:50}") long waitMillis) {
        this.redis = redis;
        this.objectMapper = objectMapper;
        this.repository = repository;
        this.lockService = lockService;
        this.cacheTtl = cacheTtl;
        this.lockTtl = lockTtl;
        this.maxWaitAttempts = maxWaitAttempts;
        this.waitMillis = waitMillis;
    }

    public CustomerProfile get(String id) {
        CustomerProfile cached = readCache(id);
        if (cached != null) {
            return cached;
        }

        String lockKey = LOCK_PREFIX + id;
        String token = lockService.tryAcquire(lockKey, lockTtl);

        if (token != null) {
            try {
                // Double-check after acquiring the lock: another request may have filled the cache.
                cached = readCache(id);
                if (cached != null) {
                    return cached;
                }
                CustomerProfile loaded = loadFromRepository(id);
                writeCache(loaded);
                return loaded;
            } finally {
                lockService.release(lockKey, token);
            }
        }

        for (int attempt = 0; attempt < maxWaitAttempts; attempt++) {
            pause();
            cached = readCache(id);
            if (cached != null) {
                return cached;
            }
        }

        // Bounded fallback prevents indefinite waiting; it may still create extra DB load.
        return loadFromRepository(id);
    }

    public CustomerProfile update(String id, UpdateCustomerRequest request) {
        return repository.update(id, request);
    }

    public void evict(String id) {
        redis.delete(CACHE_PREFIX + id);
    }

    private CustomerProfile readCache(String id) {
        String json = redis.opsForValue().get(CACHE_PREFIX + id);
        if (json == null) {
            return null;
        }
        try {
            return objectMapper.readValue(json, CustomerProfile.class);
        } catch (JsonProcessingException ex) {
            // Treat malformed cache data as a miss and remove the bad entry.
            redis.delete(CACHE_PREFIX + id);
            return null;
        }
    }

    private void writeCache(CustomerProfile profile) {
        try {
            long jitterSeconds = ThreadLocalRandom.current().nextLong(0, 31);
            redis.opsForValue().set(
                    CACHE_PREFIX + profile.id(),
                    objectMapper.writeValueAsString(profile),
                    cacheTtl.plusSeconds(jitterSeconds));
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Could not serialize customer profile", ex);
        }
    }

    private CustomerProfile loadFromRepository(String id) {
        CustomerProfile profile = repository.findById(id);
        if (profile == null) {
            throw new CustomerNotFoundException(id);
        }
        return profile;
    }

    private void pause() {
        try {
            Thread.sleep(waitMillis);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for cache population", ex);
        }
    }
}
