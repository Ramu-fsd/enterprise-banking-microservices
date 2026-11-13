package com.ram.fintech.payment;

public record PaymentView(
        String paymentId,
        String customerId,
        String customerName,
        String status,
        double amount
) {}
