package com.example.kafkatransactions.consumer;
import com.example.kafkatransactions.model.PaymentEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
@Component
public class PaymentEventConsumer {
 private static final Logger log=LoggerFactory.getLogger(PaymentEventConsumer.class);
 @KafkaListener(topics="${app.kafka.payment-topic}",groupId="payment-read-committed-consumer")
 public void consumePayment(PaymentEvent event) { log.info("READ_COMMITTED payment: {}",event); }
 @KafkaListener(topics="${app.kafka.audit-topic}",groupId="payment-audit-read-committed-consumer")
 public void consumeAudit(PaymentEvent event) { log.info("READ_COMMITTED audit: {}",event); }
}
