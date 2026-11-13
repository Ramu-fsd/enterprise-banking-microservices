package com.example.kafkaoutbox.model;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.Instant;
import static org.assertj.core.api.Assertions.assertThat;
class PaymentEventTest {
 @Test void shouldKeepEventAndAggregateIdentifiers(){
  PaymentEvent event=new PaymentEvent("EVT-1","PAY-1","ACC-1","ACC-2",
   new BigDecimal("50.00"),"USD","ACCEPTED",Instant.parse("2026-01-01T10:00:00Z"));
  assertThat(event.eventId()).isEqualTo("EVT-1");
  assertThat(event.paymentId()).isEqualTo("PAY-1");
 }
}
