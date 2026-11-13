package com.example.kafkaoutbox.api;
import com.example.kafkaoutbox.service.PaymentCommandService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController
@RequestMapping("/api/payments")
public class PaymentController {
 private final PaymentCommandService service;
 public PaymentController(PaymentCommandService service){this.service=service;}
 @PostMapping
 @ResponseStatus(HttpStatus.ACCEPTED)
 public Map<String,String> create(@Valid @RequestBody PaymentRequest request){
  service.createPayment(request);
  return Map.of("message","Payment and outbox event committed to PostgreSQL","paymentId",request.paymentId());
 }
}
