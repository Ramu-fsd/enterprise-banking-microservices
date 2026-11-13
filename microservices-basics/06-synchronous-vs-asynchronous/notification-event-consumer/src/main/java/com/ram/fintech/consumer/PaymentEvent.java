package com.ram.fintech.consumer;

public record PaymentEvent(String eventId, String paymentId, String customerId, String status) {}
