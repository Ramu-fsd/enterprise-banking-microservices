package com.example.kafkaoutbox.service;
import com.example.kafkaoutbox.entity.OutboxEvent;
import com.example.kafkaoutbox.model.PaymentEvent;
import com.example.kafkaoutbox.repository.OutboxEventRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Component
public class OutboxPublisher {
 private static final Logger log=LoggerFactory.getLogger(OutboxPublisher.class);
 private final OutboxEventRepository repository;
 private final KafkaTemplate<String,PaymentEvent> kafkaTemplate;
 private final ObjectMapper mapper;
 public OutboxPublisher(OutboxEventRepository repository,KafkaTemplate<String,PaymentEvent> kafkaTemplate,ObjectMapper mapper){
  this.repository=repository;this.kafkaTemplate=kafkaTemplate;this.mapper=mapper;
 }
 @Scheduled(fixedDelayString="${app.outbox.poll-interval-ms:1000}")
 public void publishPending(){
  List<OutboxEvent> pending=repository.findTop50ByStatusOrderByCreatedAtAsc("PENDING");
  for(OutboxEvent row:pending) publishOne(row.getEventId());
 }
 @Transactional
 public void publishOne(String eventId){
  OutboxEvent row=repository.findById(eventId).orElse(null);
  if(row==null || !"PENDING".equals(row.getStatus())) return;
  try {
   PaymentEvent event=mapper.readValue(row.getPayload(),PaymentEvent.class);
   kafkaTemplate.send(row.getTopic(),row.getMessageKey(),event).get();
   row.markPublished();
   repository.save(row);
   log.info("Published outbox eventId={} aggregateId={}",row.getEventId(),row.getAggregateId());
  } catch(Exception e) {
   row.markFailed(e.getMessage()==null?e.getClass().getSimpleName():e.getMessage());
   repository.save(row);
   log.error("Outbox publish failed eventId={}",row.getEventId(),e);
  }
 }
}
