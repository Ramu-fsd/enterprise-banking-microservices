package com.example.kafkatransactions.producer;
import com.example.kafkatransactions.api.PaymentRequest;
import com.example.kafkatransactions.model.PaymentEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
@Component
public class TransactionalPaymentPublisher {
 private static final Logger log = LoggerFactory.getLogger(TransactionalPaymentPublisher.class);
 private final KafkaTemplate<String,PaymentEvent> kafkaTemplate;
 private final String paymentTopic, auditTopic;
 public TransactionalPaymentPublisher(KafkaTemplate<String,PaymentEvent> kafkaTemplate,
  @Value("${app.kafka.payment-topic}") String paymentTopic,
  @Value("${app.kafka.audit-topic}") String auditTopic) {
  this.kafkaTemplate=kafkaTemplate; this.paymentTopic=paymentTopic; this.auditTopic=auditTopic;
 }
 @Transactional("kafkaTransactionManager")
 public void publish(PaymentRequest request) {
  PaymentEvent payment = new PaymentEvent(request.paymentId(),request.sourceAccount(),
   request.destinationAccount(),request.amount(),request.currency(),"ACCEPTED",Instant.now());
  PaymentEvent audit = new PaymentEvent(request.paymentId(),request.sourceAccount(),
   request.destinationAccount(),request.amount(),request.currency(),"AUDIT_ACCEPTED",Instant.now());
  kafkaTemplate.send(paymentTopic,payment.paymentId(),payment);
  kafkaTemplate.send(auditTopic,audit.paymentId(),audit);
  log.info("Sent payment and audit records in one Kafka transaction: {}",request.paymentId());
  if (request.simulateFailure()) {
   throw new IllegalStateException("Simulated application failure: abort Kafka transaction");
  }
 }
}
