package com.example.kafkaoutbox.entity;
import jakarta.persistence.*;
import java.time.Instant;
@Entity
@Table(name="outbox_events", indexes=@Index(name="idx_outbox_status_created",columnList="status,createdAt"))
public class OutboxEvent {
 @Id @Column(length=36) private String eventId;
 @Column(nullable=false,length=100) private String aggregateId;
 @Column(nullable=false,length=120) private String topic;
 @Column(nullable=false,length=100) private String messageKey;
 @Column(nullable=false,columnDefinition="text") private String payload;
 @Column(nullable=false,length=20) private String status;
 @Column(nullable=false) private Instant createdAt;
 private Instant publishedAt;
 @Column(length=1000) private String lastError;
 protected OutboxEvent() {}
 public OutboxEvent(String eventId,String aggregateId,String topic,String messageKey,String payload) {
  this.eventId=eventId; this.aggregateId=aggregateId; this.topic=topic; this.messageKey=messageKey;
  this.payload=payload; this.status="PENDING"; this.createdAt=Instant.now();
 }
 public String getEventId(){return eventId;}
 public String getAggregateId(){return aggregateId;}
 public String getTopic(){return topic;}
 public String getMessageKey(){return messageKey;}
 public String getPayload(){return payload;}
 public String getStatus(){return status;}
 public Instant getCreatedAt(){return createdAt;}
 public Instant getPublishedAt(){return publishedAt;}
 public String getLastError(){return lastError;}
 public void markPublished(){this.status="PUBLISHED";this.publishedAt=Instant.now();this.lastError=null;}
 public void markFailed(String error){this.status="PENDING";this.lastError=error;}
}
