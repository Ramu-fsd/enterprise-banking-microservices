package com.ram.fintech.account;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {
    private final AccountRepository repository;

    public AccountController(AccountRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/{accountNumber}")
    public AccountView find(@PathVariable String accountNumber) {
        Account account = repository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
        return new AccountView(account.getAccountNumber(), account.getCustomerId(),
                account.getStatus(), account.getCurrency());
    }

    @ExceptionHandler(AccountNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiError handleNotFound(AccountNotFoundException exception) {
        return new ApiError(exception.getMessage());
    }

    public record AccountView(String accountNumber, String customerId, String status, String currency) {}
    public record ApiError(String message) {}
}
