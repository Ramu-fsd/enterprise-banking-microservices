package com.ram.fintech.design.payment;

import java.math.BigDecimal;

public record Payment(String paymentId, String accountId, BigDecimal amount, String status) {}
