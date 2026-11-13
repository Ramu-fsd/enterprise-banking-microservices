package com.ram.fintech.account;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class AccountNotFoundExceptionTests {
    @Test
    void shouldIncludeAccountNumberInMessage() {
        var exception = new AccountNotFoundException("ACC-UNKNOWN");
        assertEquals("Account not found: ACC-UNKNOWN", exception.getMessage());
    }
}
