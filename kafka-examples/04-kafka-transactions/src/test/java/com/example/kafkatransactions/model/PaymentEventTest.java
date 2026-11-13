package com.example.kafkatransactions.model;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.Instant;
import static org.assertj.core.api.Assertions.assertThat;
class PaymentEventTest {
 @Test void shouldRepresentAcceptedPayment() {
  PaymentEvent event=new PaymentEvent("PAY-TX-1001","ACC-101","ACC-202",
   new BigDecimal("120.00"),"USD","ACCEPTED",Instant.parse("2026-01-01T10:00:00Z"));
  assertThat(event.paymentId()).isEqualTo("PAY-TX-1001");
  assertThat(event.status()).isEqualTo("ACCEPTED");
 }
}
