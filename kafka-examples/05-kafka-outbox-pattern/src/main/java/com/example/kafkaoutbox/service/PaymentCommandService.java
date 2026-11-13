package com.example.kafkaoutbox.service;
import com.example.kafkaoutbox.api.PaymentRequest;
import com.example.kafkaoutbox.entity.OutboxEvent;
import com.example.kafkaoutbox.entity.Payment;
import com.example.kafkaoutbox.model.PaymentEvent;
import com.example.kafkaoutbox.repository.OutboxEventRepository;
import com.example.kafkaoutbox.repository.PaymentRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;
@Service
public class PaymentCommandService {
 private final PaymentRepository payments;
 private final OutboxEventRepository outbox;
 private final ObjectMapper mapper;
 private final String topic;
 public PaymentCommandService(PaymentRepository payments,OutboxEventRepository outbox,ObjectMapper mapper,
  @Value("${app.kafka.payment-topic}") String topic){
  this.payments=payments;this.outbox=outbox;this.mapper=mapper;this.topic=topic;
 }
 @Transactional
 public void createPayment(PaymentRequest request){
  if(payments.existsById(request.paymentId())) throw new IllegalArgumentException("Payment already exists: "+request.paymentId());
  Payment payment=new Payment(request.paymentId(),request.sourceAccount(),request.destinationAccount(),
   request.amount(),request.currency());
  payments.save(payment);
  PaymentEvent event=new PaymentEvent(UUID.randomUUID().toString(),payment.getPaymentId(),
   payment.getSourceAccount(),payment.getDestinationAccount(),payment.getAmount(),
   payment.getCurrency(),payment.getStatus(),payment.getCreatedAt());
  try {
   String payload=mapper.writeValueAsString(event);
   outbox.save(new OutboxEvent(event.eventId(),payment.getPaymentId(),topic,payment.getPaymentId(),payload));
  } catch(JsonProcessingException e) {
   throw new IllegalStateException("Could not serialize payment event",e);
  }
 }
}
