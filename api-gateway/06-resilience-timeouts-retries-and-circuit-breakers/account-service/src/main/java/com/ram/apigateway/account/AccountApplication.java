package com.ram.apigateway.account;

import java.util.Map;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@SpringBootApplication
@RestController
@RequestMapping("/accounts")
public class AccountApplication {
    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(AccountApplication.class);
        app.setDefaultProperties(Map.of("server.port", "8081"));
        app.run(args);
    }

    @GetMapping("/{id}")
    public AccountResponse getAccount(
            @PathVariable String id,
            @RequestParam(defaultValue = "0") long delayMs,
            @RequestParam(defaultValue = "false") boolean fail) throws InterruptedException {
        if (fail) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Simulated downstream outage");
        }
        if (delayMs > 0) {
            Thread.sleep(Math.min(delayMs, 10000));
        }
        return new AccountResponse(id, "ACTIVE", "USD");
    }

    public record AccountResponse(String accountId, String status, String currency) {}
}
