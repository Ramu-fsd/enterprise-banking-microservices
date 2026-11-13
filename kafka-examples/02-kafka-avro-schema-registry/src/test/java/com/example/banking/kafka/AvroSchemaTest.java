package com.example.banking.kafka;

import com.example.banking.events.PaymentEvent;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AvroSchemaTest {

    @Test
    void generatedAvroRecordContainsOptionalV2Fields() {
        PaymentEvent event = PaymentEvent.newBuilder()
                .setEventId("evt-1")
                .setPaymentId("pay-1")
                .setAccountId("acc-1")
                .setAmountMinor(12500L)
                .setCurrency("INR")
                .setStatus("INITIATED")
                .setEventTime("2026-11-07T00:00:00Z")
                .setChannel("MOBILE")
                .setRiskScore(null)
                .build();

        assertThat(event.getPaymentId().toString()).isEqualTo("pay-1");
        assertThat(event.getChannel().toString()).isEqualTo("MOBILE");
        assertThat(event.getRiskScore()).isNull();
    }
}
