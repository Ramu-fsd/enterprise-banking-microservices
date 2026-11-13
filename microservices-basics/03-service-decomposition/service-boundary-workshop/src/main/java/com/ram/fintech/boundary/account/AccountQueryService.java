package com.ram.fintech.boundary.account;

import org.springframework.stereotype.Service;

@Service
public class AccountQueryService {
    public AccountView find(String accountId) {
        if (!"ACC-4001".equals(accountId)) {
            throw new AccountNotFoundException(accountId);
        }
        return new AccountView(accountId, "CUST-4001", "ACTIVE", "INR");
    }
}
