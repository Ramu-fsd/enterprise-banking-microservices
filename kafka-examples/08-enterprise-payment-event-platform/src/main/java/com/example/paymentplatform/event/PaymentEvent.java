package com.example.paymentplatform.event;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentEvent(
    String eventId,
    String eventType,
    String paymentId,
    String accountId,
    BigDecimal amount,
    String currency,
    Instant occurredAt
) {}
