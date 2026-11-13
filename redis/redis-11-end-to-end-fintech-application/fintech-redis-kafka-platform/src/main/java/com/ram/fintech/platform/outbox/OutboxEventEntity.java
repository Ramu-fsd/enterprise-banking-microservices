package com.ram.fintech.platform.outbox;
import java.time.Instant;
import jakarta.persistence.*;
@Entity @Table(name="outbox_events")
public class OutboxEventEntity {
 @Id private String id;
 @Column(nullable=false) private String aggregateType;
 @Column(nullable=false) private String aggregateId;
 @Column(nullable=false) private String eventType;
 @Column(nullable=false,length=4000) private String payload;
 @Column(nullable=false) private Instant createdAt;
 @Column(nullable=false) private boolean published;
 protected OutboxEventEntity(){}
 public OutboxEventEntity(String id,String type,String aggregateId,String eventType,String payload){
  this.id=id;this.aggregateType=type;this.aggregateId=aggregateId;this.eventType=eventType;
  this.payload=payload;this.createdAt=Instant.now();this.published=false;
 }
 public String getId(){return id;} public String getAggregateId(){return aggregateId;}
 public String getPayload(){return payload;} public void markPublished(){published=true;}
}
