package com.ram.fintech.design.account;

import java.util.Optional;

public interface AccountQuery {
    Optional<Account> findActiveAccount(String accountId);
}
