package com.example.kafkaidempotent.model;
import java.math.BigDecimal;
import java.time.Instant;
public record PaymentEvent(String eventId, String paymentId, String sourceAccount,
 String destinationAccount, BigDecimal amount, String currency, Instant createdAt) {}
