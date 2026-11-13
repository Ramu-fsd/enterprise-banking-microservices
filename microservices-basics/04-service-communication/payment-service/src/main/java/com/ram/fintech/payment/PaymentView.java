package com.ram.fintech.payment;

import java.math.BigDecimal;

public record PaymentView(String paymentId, String customerId,
                          String customerName, String status, BigDecimal amount) {
    public PaymentView(String paymentId, String customerId, String customerName,
                       String status, double amount) {
        this(paymentId, customerId, customerName, status, BigDecimal.valueOf(amount));
    }
}
