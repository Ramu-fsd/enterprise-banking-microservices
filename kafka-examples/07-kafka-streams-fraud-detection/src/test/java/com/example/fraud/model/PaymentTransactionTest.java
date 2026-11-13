package com.example.fraud.model;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.Instant;
import static org.assertj.core.api.Assertions.assertThat;
class PaymentTransactionTest {
 @Test void shouldPreserveAccountAsPartitionKeyCandidate(){
  PaymentTransaction tx=new PaymentTransaction("TX-1","ACC-1","MER-1",
   new BigDecimal("12000.00"),"USD",Instant.parse("2026-01-01T10:00:00Z"));
  assertThat(tx.accountId()).isEqualTo("ACC-1");
  assertThat(tx.amount()).isGreaterThan(new BigDecimal("10000"));
 }
}
