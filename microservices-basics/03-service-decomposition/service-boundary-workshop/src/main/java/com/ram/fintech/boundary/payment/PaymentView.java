package com.ram.fintech.boundary.payment;

import java.math.BigDecimal;

public record PaymentView(String paymentId, String accountId,
                          String status, BigDecimal amount, String currency) {
    public PaymentView(String paymentId, String accountId, String status,
                       double amount, String currency) {
        this(paymentId, accountId, status, BigDecimal.valueOf(amount), currency);
    }
}
