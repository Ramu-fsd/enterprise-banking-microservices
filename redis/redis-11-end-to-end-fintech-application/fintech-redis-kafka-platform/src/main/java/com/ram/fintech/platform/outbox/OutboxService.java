package com.ram.fintech.platform.outbox;
import java.util.UUID;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ram.fintech.platform.messaging.AccountChangedEvent;
import org.springframework.stereotype.Service;
@Service
public class OutboxService {
 private final OutboxEventRepository repo;private final ObjectMapper mapper;
 public OutboxService(OutboxEventRepository repo,ObjectMapper mapper){this.repo=repo;this.mapper=mapper;}
 public void accountChanged(Long id,long version){
  try{AccountChangedEvent event=new AccountChangedEvent(UUID.randomUUID().toString(),id,version);
   repo.save(new OutboxEventEntity(event.eventId(),"ACCOUNT",id.toString(),"ACCOUNT_CHANGED",mapper.writeValueAsString(event)));
  }catch(JsonProcessingException e){throw new IllegalStateException("Outbox serialization failed",e);}
 }
}
