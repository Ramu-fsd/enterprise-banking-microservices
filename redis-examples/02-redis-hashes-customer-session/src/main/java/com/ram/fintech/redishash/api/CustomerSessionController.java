package com.ram.fintech.redishash.api;

import com.ram.fintech.redishash.service.CustomerSessionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.Map;

@RestController
@RequestMapping("/api/customer-sessions")
public class CustomerSessionController {
 private final CustomerSessionService service;
 public CustomerSessionController(CustomerSessionService service) { this.service = service; }

 @PostMapping("/{sessionId}")
 @ResponseStatus(HttpStatus.CREATED)
 public Map<String,Object> create(@PathVariable @NotBlank String sessionId,
                                  @Valid @RequestBody SessionRequest request) {
  service.create(sessionId, request.attributes());
  return Map.of("sessionId", sessionId, "created", true, "ttlSeconds", service.ttlSeconds(sessionId));
 }

 @GetMapping("/{sessionId}")
 public Map<String,Object> get(@PathVariable String sessionId) {
  var attributes = service.get(sessionId);
  if (attributes.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Session not found");
  return Map.of("sessionId", sessionId, "attributes", attributes, "ttlSeconds", service.ttlSeconds(sessionId));
 }

 @PatchMapping("/{sessionId}/attributes/{field}")
 public Map<String,Object> update(@PathVariable String sessionId, @PathVariable String field,
                                  @RequestBody AttributeRequest request) {
  if (service.get(sessionId).isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Session not found");
  service.updateAttribute(sessionId, field, request.value());
  return Map.of("sessionId", sessionId, "updatedField", field, "updated", true);
 }

 @DeleteMapping("/{sessionId}/attributes/{field}")
 public Map<String,Object> deleteField(@PathVariable String sessionId, @PathVariable String field) {
  boolean deleted = service.deleteAttribute(sessionId, field);
  return Map.of("sessionId", sessionId, "field", field, "deleted", deleted);
 }

 @DeleteMapping("/{sessionId}")
 public Map<String,Object> delete(@PathVariable String sessionId) {
  return Map.of("sessionId", sessionId, "deleted", service.delete(sessionId));
 }

 public record SessionRequest(@jakarta.validation.constraints.NotEmpty Map<String,String> attributes) {}
 public record AttributeRequest(@NotBlank String value) {}
}
