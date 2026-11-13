package com.ram.fintech.eventproducer;

public record PaymentEvent(String eventId, String paymentId, String customerId, String status) {}
