package com.ram.fintech.cachettl.api;

import com.ram.fintech.cachettl.service.CustomerProfileCacheService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.Map;

@RestController
@RequestMapping("/api/customer-profiles")
public class CustomerProfileController {
 private final CustomerProfileCacheService service;
 public CustomerProfileController(CustomerProfileCacheService service) { this.service=service; }

 @GetMapping("/{customerId}")
 public Map<String,Object> get(@PathVariable @NotBlank String customerId) {
  var result=service.get(customerId);
  if(result.profile()==null) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Customer not found");
  return Map.of("profile",result.profile(),"source",result.source(),"sourceReads",result.sourceReads(),
    "ttlSeconds",String.valueOf(service.ttl(customerId)));
 }

 @PatchMapping("/{customerId}/segment")
 public Map<String,Object> update(@PathVariable String customerId,@RequestBody SegmentRequest request) {
  var updated=service.updateSegment(customerId,request.segment());
  if(updated==null) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Customer not found");
  return Map.of("profile",updated,"cacheInvalidated",true);
 }

 @DeleteMapping("/{customerId}/cache")
 public Map<String,Object> evict(@PathVariable String customerId) {
  service.evict(customerId);
  return Map.of("customerId",customerId,"cacheEvicted",true);
 }

 @GetMapping("/_stats/source-reads")
 public Map<String,Object> stats() { return Map.of("sourceReads",service.sourceReads()); }

 public record SegmentRequest(@NotBlank String segment) {}
}
