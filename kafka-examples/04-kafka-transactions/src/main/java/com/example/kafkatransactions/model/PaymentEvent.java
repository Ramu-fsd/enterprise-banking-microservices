package com.example.kafkatransactions.model;
import java.math.BigDecimal;
import java.time.Instant;
public record PaymentEvent(String paymentId, String sourceAccount, String destinationAccount,
 BigDecimal amount, String currency, String status, Instant createdAt) {}
