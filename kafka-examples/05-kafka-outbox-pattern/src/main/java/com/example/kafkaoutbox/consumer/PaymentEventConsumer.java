package com.example.kafkaoutbox.consumer;
import com.example.kafkaoutbox.model.PaymentEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
@Component
public class PaymentEventConsumer {
 private static final Logger log=LoggerFactory.getLogger(PaymentEventConsumer.class);
 @KafkaListener(topics="${app.kafka.payment-topic}",groupId="outbox-payment-consumer")
 public void consume(PaymentEvent event){log.info("Received payment event from outbox: {}",event);}
}
