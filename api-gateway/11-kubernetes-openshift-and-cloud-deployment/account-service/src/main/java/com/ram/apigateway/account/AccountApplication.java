package com.ram.apigateway.account;

import java.util.Map;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;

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
    public AccountResponse getAccount(@PathVariable String id) {
        return new AccountResponse(id, "ACTIVE", "USD");
    }

    public record AccountResponse(String accountId, String status, String currency) {}
}
