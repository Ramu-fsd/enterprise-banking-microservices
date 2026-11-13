package com.example.banking.kafka.api;

public record PaymentEventRequest(
        String paymentId,
        String accountId,
        long amountMinor,
        String currency,
        String channel
) {
}
