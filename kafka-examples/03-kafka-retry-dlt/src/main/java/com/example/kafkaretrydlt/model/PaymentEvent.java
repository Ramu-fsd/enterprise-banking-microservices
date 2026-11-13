package com.example.kafkaretrydlt.model;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentEvent(
        String paymentId,
        String sourceAccount,
        String destinationAccount,
        BigDecimal amount,
        String currency,
        FailureMode failureMode,
        Instant createdAt) {

    public enum FailureMode {
        NONE,
        TRANSIENT_THEN_SUCCESS,
        PERMANENT,
        ALWAYS_FAIL
    }
}
