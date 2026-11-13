package com.example.kafkaretrydlt.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class PaymentEventTest {

    @Test
    void shouldCreatePaymentEventWithFailureMode() {
        PaymentEvent event = new PaymentEvent(
                "PAY-1001", "ACC-001", "ACC-002",
                new BigDecimal("125.50"), "USD",
                PaymentEvent.FailureMode.NONE, Instant.parse("2026-01-01T10:00:00Z"));

        assertThat(event.paymentId()).isEqualTo("PAY-1001");
        assertThat(event.failureMode()).isEqualTo(PaymentEvent.FailureMode.NONE);
    }
}
