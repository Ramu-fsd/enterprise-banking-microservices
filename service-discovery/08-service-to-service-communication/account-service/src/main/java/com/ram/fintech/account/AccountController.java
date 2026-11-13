package com.ram.fintech.account;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {
    @GetMapping("/{accountId}")
    public Map<String, Object> getAccount(@PathVariable String accountId) {
        return Map.of("accountId", accountId, "accountType", "SAVINGS",
                "currency", "INR", "status", "ACTIVE", "service", "account-service");
    }
}
