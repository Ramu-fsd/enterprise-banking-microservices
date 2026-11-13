package com.ram.fintech.platform.transfer;
import jakarta.validation.Valid;
import com.ram.fintech.platform.ratelimit.RateLimitService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/transfers")
public class TransferController {
 private final TransferService transfers;private final RateLimitService limiter;
 public TransferController(TransferService transfers,RateLimitService limiter){this.transfers=transfers;this.limiter=limiter;}
 @PostMapping public ResponseEntity<TransferResponse> transfer(
  @RequestHeader("Idempotency-Key") String key,
  @RequestHeader(value="X-Client-Id",defaultValue="anonymous") String client,
  @Valid @RequestBody TransferRequest request){
  if(!limiter.allow("transfer:"+client,20,60))return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
  return ResponseEntity.status(HttpStatus.CREATED).body(transfers.transfer(key,request));
 }
}
