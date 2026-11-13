package com.ram.fintech.coordination.api;
import com.ram.fintech.coordination.service.LeaderElectionService;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/clusters/{cluster}/leader")
public class LeaderController {
 private final LeaderElectionService service;
 public LeaderController(LeaderElectionService service) { this.service=service; }

 @PostMapping("/campaign")
 public Map<String,Object> campaign(@PathVariable @NotBlank String cluster,
    @RequestParam @NotBlank String nodeId,@RequestParam(defaultValue="15") @Min(5) @Max(120) long leaseSeconds) {
  var result=service.campaign(cluster,nodeId,leaseSeconds);
  return Map.of("cluster",cluster,"nodeId",nodeId,"leader",result.leader(),
    "leaseSeconds",leaseSeconds,"currentLeader",String.valueOf(service.currentLeader(cluster)));
 }
 @PostMapping("/renew")
 public Map<String,Object> renew(@PathVariable String cluster,@RequestParam String nodeId,
    @RequestParam(defaultValue="15") @Min(5) @Max(120) long leaseSeconds) {
  return Map.of("renewed",service.renew(cluster,nodeId,leaseSeconds),
    "currentLeader",String.valueOf(service.currentLeader(cluster)));
 }
 @DeleteMapping
 public Map<String,Object> resign(@PathVariable String cluster,@RequestParam String nodeId) {
  return Map.of("resigned",service.resign(cluster,nodeId),
    "currentLeader",String.valueOf(service.currentLeader(cluster)));
 }
 @GetMapping
 public Map<String,Object> status(@PathVariable String cluster) {
  return Map.of("cluster",cluster,"currentLeader",String.valueOf(service.currentLeader(cluster)));
 }
}
