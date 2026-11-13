package com.example.kafkaoutbox.model;
import java.math.BigDecimal;
import java.time.Instant;
public record PaymentEvent(String eventId, String paymentId, String sourceAccount,
 String destinationAccount, BigDecimal amount, String currency, String status, Instant createdAt) {}
