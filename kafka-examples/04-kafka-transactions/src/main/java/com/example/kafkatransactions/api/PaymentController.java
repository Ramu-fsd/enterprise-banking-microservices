package com.example.kafkatransactions.api;
import com.example.kafkatransactions.producer.TransactionalPaymentPublisher;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController
@RequestMapping("/api/transactional-payments")
public class PaymentController {
 private final TransactionalPaymentPublisher publisher;
 public PaymentController(TransactionalPaymentPublisher publisher) { this.publisher = publisher; }
 @PostMapping
 @ResponseStatus(HttpStatus.ACCEPTED)
 public Map<String,String> submit(@Valid @RequestBody PaymentRequest request) {
  publisher.publish(request);
  return Map.of("message","Transactional publish request completed",
   "paymentId",request.paymentId(),"simulateFailure",Boolean.toString(request.simulateFailure()));
 }
}
