package com.ram.fintech.design.account;

import java.math.BigDecimal;

public record Account(String accountId, String customerId, String status, BigDecimal availableBalance) {}
