package com.ram.fintech.platform.outbox;
import java.util.concurrent.TimeUnit;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ram.fintech.platform.messaging.AccountChangedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
@Component
public class OutboxRelay {
 private final OutboxEventRepository repo;private final KafkaTemplate<String,AccountChangedEvent> kafka;private final ObjectMapper mapper;
 public OutboxRelay(OutboxEventRepository repo,KafkaTemplate<String,AccountChangedEvent> kafka,ObjectMapper mapper){
  this.repo=repo;this.kafka=kafka;this.mapper=mapper;
 }
 @Scheduled(fixedDelayString="${app.outbox.poll-delay-ms:1000}")
 @Transactional
 public void publishPending(){
  for(OutboxEventEntity e:repo.findTop100ByPublishedFalseOrderByCreatedAtAsc()){
   try{AccountChangedEvent event=mapper.readValue(e.getPayload(),AccountChangedEvent.class);
    kafka.send("account-events",e.getAggregateId(),event).get(5,TimeUnit.SECONDS);e.markPublished();
   }catch(Exception ex){break;}
  }
 }
}
