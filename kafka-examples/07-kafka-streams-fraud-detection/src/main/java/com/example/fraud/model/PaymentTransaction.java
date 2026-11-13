package com.example.fraud.model;
import java.math.BigDecimal;
import java.time.Instant;
public record PaymentTransaction(String transactionId,String accountId,String merchantId,
 BigDecimal amount,String currency,Instant occurredAt) {}
