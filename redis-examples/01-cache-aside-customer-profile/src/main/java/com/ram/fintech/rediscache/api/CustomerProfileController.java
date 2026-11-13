package com.ram.fintech.rediscache.api;
import com.ram.fintech.rediscache.service.CustomerProfileService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController
@RequestMapping("/api/customers")
public class CustomerProfileController {
 private final CustomerProfileService service;
 public CustomerProfileController(CustomerProfileService service) { this.service=service; }
 @GetMapping("/{customerId}")
 public Map<String,Object> get(@PathVariable @NotBlank String customerId) {
  var result=service.find(customerId);
  if(result.customer()==null) return Map.of("customerId",customerId,"status","NOT_FOUND","source",result.source());
  return Map.of("customer",result.customer(),"source",result.source(),"databaseReads",result.databaseReads());
 }
 @DeleteMapping("/{customerId}/cache")
 public Map<String,Object> evict(@PathVariable String customerId) {
  service.evict(customerId);
  return Map.of("customerId",customerId,"cacheEvicted",true);
 }
 @GetMapping("/_stats/database-reads")
 public Map<String,Object> stats() { return Map.of("databaseReads",service.databaseReadCount()); }
}
