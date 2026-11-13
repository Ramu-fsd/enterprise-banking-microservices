package com.ram.fintech.redisstreams;

import java.math.BigDecimal;

public record PaymentEvent(String paymentId, String customerId, BigDecimal amount, String currency, String status) {}
