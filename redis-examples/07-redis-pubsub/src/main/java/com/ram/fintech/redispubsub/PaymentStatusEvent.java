package com.ram.fintech.redispubsub;

import java.time.Instant;

public record PaymentStatusEvent(String eventId, String paymentId, String status, Instant occurredAt) {}
