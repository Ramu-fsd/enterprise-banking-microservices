package com.ram.fintech.platform.account;
import java.math.BigDecimal;
public record AccountSummary(Long accountId, BigDecimal balance, long version) {}
