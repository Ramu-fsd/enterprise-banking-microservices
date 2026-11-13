package com.example.paymentplatform.api;

import com.example.paymentplatform.domain.Payment;
import com.example.paymentplatform.domain.PaymentStatus;
import java.math.BigDecimal;
import java.time.Instant;

public record PaymentResponse(String paymentId, String accountId, BigDecimal amount,
                              String currency, PaymentStatus status, Instant createdAt) {
    public static PaymentResponse from(Payment p) {
        return new PaymentResponse(p.getPaymentId(), p.getAccountId(), p.getAmount(),
                p.getCurrency(), p.getStatus(), p.getCreatedAt());
    }
}
