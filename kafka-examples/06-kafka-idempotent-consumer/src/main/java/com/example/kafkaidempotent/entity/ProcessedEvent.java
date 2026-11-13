package com.example.kafkaidempotent.entity;
import jakarta.persistence.*;
import java.time.Instant;
@Entity
@Table(name="processed_events")
public class ProcessedEvent {
 @Id @Column(length=100) private String eventId;
 @Column(nullable=false,length=40) private String paymentId;
 @Column(nullable=false) private Instant processedAt;
 protected ProcessedEvent(){}
 public ProcessedEvent(String eventId,String paymentId){this.eventId=eventId;this.paymentId=paymentId;this.processedAt=Instant.now();}
 public String getEventId(){return eventId;}
 public String getPaymentId(){return paymentId;}
 public Instant getProcessedAt(){return processedAt;}
}
