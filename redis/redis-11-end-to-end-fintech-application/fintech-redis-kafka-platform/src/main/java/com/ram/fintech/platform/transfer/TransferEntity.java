package com.ram.fintech.platform.transfer;
import java.math.BigDecimal;
import java.time.Instant;
import jakarta.persistence.*;
@Entity @Table(name="transfers",uniqueConstraints=@UniqueConstraint(name="uk_transfer_idempotency",columnNames="idempotency_key"))
public class TransferEntity {
 @Id private String id;
 @Column(name="idempotency_key",nullable=false,unique=true,length=128) private String idempotencyKey;
 @Column(nullable=false) private Long sourceAccountId;
 @Column(nullable=false) private Long destinationAccountId;
 @Column(nullable=false,precision=19,scale=2) private BigDecimal amount;
 @Column(nullable=false) private String status;
 @Column(nullable=false) private Instant createdAt;
 protected TransferEntity(){}
 public TransferEntity(String id,String key,Long source,Long destination,BigDecimal amount){
  this.id=id;this.idempotencyKey=key;this.sourceAccountId=source;this.destinationAccountId=destination;
  this.amount=amount;this.status="COMPLETED";this.createdAt=Instant.now();
 }
 public TransferResponse toResponse(){return new TransferResponse(id,sourceAccountId,destinationAccountId,amount,status,createdAt);}
}
