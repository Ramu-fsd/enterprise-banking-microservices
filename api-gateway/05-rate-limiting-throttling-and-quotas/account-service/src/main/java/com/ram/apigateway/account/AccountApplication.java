package com.ram.apigateway.account;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.web.servlet.WebMvcAutoConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.web.bind.annotation.*;

@SpringBootApplication
@RestController
@RequestMapping("/accounts")
public class AccountApplication {
    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(AccountApplication.class);
        app.setDefaultProperties(java.util.Map.of("server.port", "8081"));
        app.run(args);
    }

    @GetMapping("/{id}")
    public AccountResponse getAccount(@PathVariable String id) {
        return new AccountResponse(id, "ACTIVE", "USD");
    }

    public record AccountResponse(String accountId, String status, String currency) {}
}
