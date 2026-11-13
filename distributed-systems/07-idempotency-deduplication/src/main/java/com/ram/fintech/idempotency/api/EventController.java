package com.ram.fintech.idempotency.api;
import com.ram.fintech.idempotency.service.EventDeduplicationService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController
@RequestMapping("/api/events")
public class EventController {
 private final EventDeduplicationService service;
 public EventController(EventDeduplicationService service) { this.service=service; }
 @PostMapping("/consume")
 public Map<String,Object> consume(@RequestBody EventRequest request) {
  boolean done=service.process(request.eventId(),request.paymentId(),request.eventType());
  return Map.of("eventId",request.eventId(),"processedNow",done,
    "result",done?"PROCESSED":"DUPLICATE_IGNORED");
 }
 public record EventRequest(String eventId,String paymentId,String eventType) {}
}
