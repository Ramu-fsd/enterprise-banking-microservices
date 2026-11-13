package com.ram.fintech.design.account;

import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

@Service
public class AccountService implements AccountQuery {
    private final Map<String, Account> accounts = Map.of(
            "ACC-8001", new Account("ACC-8001", "CUST-8001", "ACTIVE", new BigDecimal("15000.00")),
            "ACC-8002", new Account("ACC-8002", "CUST-8002", "BLOCKED", new BigDecimal("5000.00")));

    @Override
    public Optional<Account> findActiveAccount(String accountId) {
        return Optional.ofNullable(accounts.get(accountId))
                .filter(account -> "ACTIVE".equals(account.status()));
    }

    public Optional<Account> findAccount(String accountId) {
        return Optional.ofNullable(accounts.get(accountId));
    }
}
