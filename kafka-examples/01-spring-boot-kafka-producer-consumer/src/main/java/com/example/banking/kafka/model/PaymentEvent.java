package com.example.banking.kafka.model;

import java.time.Instant;

public record PaymentEvent(
        String eventId,
        String paymentId,
        String accountId,
        long amountMinor,
        String currency,
        String status,
        Instant eventTime
) {
}
