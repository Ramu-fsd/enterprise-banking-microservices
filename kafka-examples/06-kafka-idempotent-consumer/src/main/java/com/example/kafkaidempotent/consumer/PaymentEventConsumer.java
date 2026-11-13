package com.example.kafkaidempotent.consumer;
import com.example.kafkaidempotent.model.PaymentEvent;
import com.example.kafkaidempotent.service.PaymentPostingService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
@Component
public class PaymentEventConsumer {
 private final PaymentPostingService postingService;
 public PaymentEventConsumer(PaymentPostingService postingService){this.postingService=postingService;}
 @KafkaListener(topics="${app.kafka.payment-topic}",groupId="${spring.kafka.consumer.group-id}")
 public void consume(PaymentEvent event){postingService.post(event);}
}
