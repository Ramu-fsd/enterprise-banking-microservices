package com.ram.fintech.account;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/accounts")
public class AccountController {
    @GetMapping("/{accountId}")
    public Map<String, Object> getAccount(@PathVariable String accountId) {
        return Map.of(
            "accountId", accountId,
            "accountType", "SAVINGS",
            "currency", "INR",
            "availableBalance", new BigDecimal("125000.50"),
            "service", "account-service",
            "authorizationNote", "Add account ownership authorization in this service"
        );
    }
}
