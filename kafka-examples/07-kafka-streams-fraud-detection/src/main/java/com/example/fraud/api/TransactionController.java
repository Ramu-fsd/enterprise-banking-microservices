package com.example.fraud.api;
import com.example.fraud.model.PaymentTransaction;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.Map;
@RestController
@RequestMapping("/api/transactions")
public class TransactionController {
 private final KafkaTemplate<String,PaymentTransaction> kafkaTemplate;
 private final String inputTopic;
 public TransactionController(KafkaTemplate<String,PaymentTransaction> kafkaTemplate,
  @Value("${app.kafka.input-topic}") String inputTopic){this.kafkaTemplate=kafkaTemplate;this.inputTopic=inputTopic;}
 @PostMapping
 @ResponseStatus(HttpStatus.ACCEPTED)
 public Map<String,String> publish(@Valid @RequestBody TransactionRequest request){
  PaymentTransaction event=new PaymentTransaction(request.transactionId(),request.accountId(),
   request.merchantId(),request.amount(),request.currency(),Instant.now());
  kafkaTemplate.send(inputTopic,event.accountId(),event);
  return Map.of("message","Transaction accepted for stream processing",
   "transactionId",event.transactionId(),"accountId",event.accountId());
 }
}
