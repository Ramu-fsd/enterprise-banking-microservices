package com.ram.fintech.design.api;

import com.ram.fintech.design.account.AccountService;
import com.ram.fintech.design.payment.Payment;
import com.ram.fintech.design.payment.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class BankingController {
    private final AccountService accountService;
    private final PaymentService paymentService;

    public BankingController(AccountService accountService, PaymentService paymentService) {
        this.accountService = accountService;
        this.paymentService = paymentService;
    }

    @GetMapping("/accounts/{accountId}")
    public Object account(@PathVariable String accountId) {
        return accountService.findAccount(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
    }

    @PostMapping("/payments")
    @ResponseStatus(HttpStatus.CREATED)
    public Payment submit(@RequestBody PaymentRequest request) {
        return paymentService.submit(request.paymentId(), request.accountId(), request.amount());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> badRequest(IllegalArgumentException exception) {
        return Map.of("error", exception.getMessage());
    }

    public record PaymentRequest(String paymentId, String accountId, BigDecimal amount) {}
}
