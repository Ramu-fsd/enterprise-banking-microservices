package com.ram.fintech.platform.account;
import java.math.BigDecimal;
import jakarta.persistence.*;
@Entity @Table(name="accounts")
public class AccountEntity {
 @Id private Long id;
 @Column(nullable=false,precision=19,scale=2) private BigDecimal balance;
 @Version private long version;
 protected AccountEntity() {}
 public AccountEntity(Long id, BigDecimal balance){this.id=id;this.balance=balance;}
 public Long getId(){return id;} public BigDecimal getBalance(){return balance;}
 public long getVersion(){return version;} public void setBalance(BigDecimal b){balance=b;}
}
