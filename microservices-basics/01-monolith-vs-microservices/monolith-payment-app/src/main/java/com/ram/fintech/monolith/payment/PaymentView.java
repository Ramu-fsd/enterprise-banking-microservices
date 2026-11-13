package com.ram.fintech.monolith.payment;

public record PaymentView(
        String paymentId,
        String customerId,
        String customerName,
        String status,
        double amount
) {}
