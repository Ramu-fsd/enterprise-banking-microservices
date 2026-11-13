package com.ram.fintech.boundary.account;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {
    private final AccountQueryService accountQueryService;

    public AccountController(AccountQueryService accountQueryService) {
        this.accountQueryService = accountQueryService;
    }

    @GetMapping("/{accountId}")
    public AccountView getAccount(@PathVariable String accountId) {
        return accountQueryService.find(accountId);
    }
}
