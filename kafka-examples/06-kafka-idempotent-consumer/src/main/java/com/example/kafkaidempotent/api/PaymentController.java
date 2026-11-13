package com.example.kafkaidempotent.api;
import com.example.kafkaidempotent.model.PaymentEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.time.Instant;
import java.util.Map;
@RestController
@RequestMapping("/api/payment-events")
public class PaymentController {
 private final KafkaTemplate<String,PaymentEvent> kafkaTemplate;
 private final String topic;
 public PaymentController(KafkaTemplate<String,PaymentEvent> kafkaTemplate,
  @Value("${app.kafka.payment-topic}") String topic){this.kafkaTemplate=kafkaTemplate;this.topic=topic;}
 @PostMapping
 @ResponseStatus(HttpStatus.ACCEPTED)
 public Map<String,String> publish(@Valid @RequestBody PaymentRequest request){
  PaymentEvent event=new PaymentEvent(request.eventId(),request.paymentId(),request.sourceAccount(),
   request.destinationAccount(),request.amount(),request.currency(),Instant.now());
  kafkaTemplate.send(topic,event.paymentId(),event);
  return Map.of("message","Event accepted","eventId",event.eventId(),"paymentId",event.paymentId());
 }
}
