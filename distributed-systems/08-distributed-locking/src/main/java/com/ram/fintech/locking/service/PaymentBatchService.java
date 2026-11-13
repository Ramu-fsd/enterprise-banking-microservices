package com.ram.fintech.locking.service;

import com.ram.fintech.locking.lock.RedisDistributedLock;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PaymentBatchService {
 private final RedisDistributedLock lock;
 private final Map<String, String> completed = new ConcurrentHashMap<>();
 public PaymentBatchService(RedisDistributedLock lock) { this.lock = lock; }

 public Map<String, Object> execute(String batchId) {
  String key = "lock:payment-batch:" + batchId;
  var acquired = lock.acquire(key, Duration.ofSeconds(20));
  if (!acquired.acquired()) {
   return Map.of("batchId", batchId, "status", "ALREADY_RUNNING", "message", "Another worker owns the lease");
  }
  try {
   String result = completed.computeIfAbsent(batchId, id -> "BATCH-" + id + "-PROCESSED");
   return Map.of("batchId", batchId, "status", "COMPLETED", "result", result,
     "lockOwner", acquired.ownerToken(), "leaseMillis", acquired.leaseMillis());
  } finally {
   lock.release(key, acquired.ownerToken());
  }
 }
}
