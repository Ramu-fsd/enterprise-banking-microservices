package com.example.fraud.model;
import java.math.BigDecimal;
import java.time.Instant;
public record FraudAlert(String alertId,String accountId,String transactionId,String reason,
 BigDecimal amount,Instant detectedAt) {}
