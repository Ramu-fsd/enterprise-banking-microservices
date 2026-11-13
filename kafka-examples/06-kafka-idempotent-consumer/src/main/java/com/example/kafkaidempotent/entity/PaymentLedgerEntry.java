package com.example.kafkaidempotent.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
@Entity
@Table(name="payment_ledger_entries", uniqueConstraints=@UniqueConstraint(
 name="uk_ledger_event_id",columnNames="eventId"))
public class PaymentLedgerEntry {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=100) private String eventId;
 @Column(nullable=false,length=40) private String paymentId;
 @Column(nullable=false,precision=19,scale=2) private BigDecimal amount;
 @Column(nullable=false,length=3) private String currency;
 @Column(nullable=false) private Instant postedAt;
 protected PaymentLedgerEntry(){}
 public PaymentLedgerEntry(String eventId,String paymentId,BigDecimal amount,String currency){
  this.eventId=eventId;this.paymentId=paymentId;this.amount=amount;this.currency=currency;this.postedAt=Instant.now();
 }
 public String getEventId(){return eventId;}
 public String getPaymentId(){return paymentId;}
 public BigDecimal getAmount(){return amount;}
 public String getCurrency(){return currency;}
 public Instant getPostedAt(){return postedAt;}
}
