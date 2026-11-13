package com.example.kafkaoutbox.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
@Entity
@Table(name="payments")
public class Payment {
 @Id @Column(length=40) private String paymentId;
 @Column(nullable=false,length=40) private String sourceAccount;
 @Column(nullable=false,length=40) private String destinationAccount;
 @Column(nullable=false,precision=19,scale=2) private BigDecimal amount;
 @Column(nullable=false,length=3) private String currency;
 @Column(nullable=false,length=20) private String status;
 @Column(nullable=false) private Instant createdAt;
 protected Payment() {}
 public Payment(String paymentId,String sourceAccount,String destinationAccount,BigDecimal amount,String currency) {
  this.paymentId=paymentId; this.sourceAccount=sourceAccount; this.destinationAccount=destinationAccount;
  this.amount=amount; this.currency=currency; this.status="ACCEPTED"; this.createdAt=Instant.now();
 }
 public String getPaymentId(){return paymentId;}
 public String getSourceAccount(){return sourceAccount;}
 public String getDestinationAccount(){return destinationAccount;}
 public BigDecimal getAmount(){return amount;}
 public String getCurrency(){return currency;}
 public String getStatus(){return status;}
 public Instant getCreatedAt(){return createdAt;}
}
