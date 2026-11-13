package com.ram.fintech.locking.api;
import com.ram.fintech.locking.lock.RedisDistributedLock;
import com.ram.fintech.locking.service.PaymentBatchService;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import java.time.Duration;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class LockController {
 private final RedisDistributedLock locks;
 private final PaymentBatchService batches;
 public LockController(RedisDistributedLock locks, PaymentBatchService batches) {
  this.locks=locks; this.batches=batches;
 }
 @PostMapping("/locks/{name}")
 public Map<String,Object> acquire(@PathVariable @NotBlank String name,
      @RequestParam(defaultValue="15000") @Min(1000) @Max(120000) long leaseMs) {
  var result=locks.acquire("lock:"+name,Duration.ofMillis(leaseMs));
  return Map.of("acquired",result.acquired(),"lockKey",result.lockKey(),
    "ownerToken",result.ownerToken()==null?"":result.ownerToken(),"leaseMillis",result.leaseMillis());
 }
 @DeleteMapping("/locks/{name}")
 public Map<String,Object> release(@PathVariable String name,@RequestParam String ownerToken) {
  return Map.of("released",locks.release("lock:"+name,ownerToken));
 }
 @PostMapping("/locks/{name}/renew")
 public Map<String,Object> renew(@PathVariable String name,@RequestParam String ownerToken,
      @RequestParam(defaultValue="15000") @Min(1000) @Max(120000) long leaseMs) {
  return Map.of("renewed",locks.renew("lock:"+name,ownerToken,Duration.ofMillis(leaseMs)));
 }
 @PostMapping("/payment-batches/{batchId}/execute")
 public Map<String,Object> execute(@PathVariable String batchId) { return batches.execute(batchId); }
}
