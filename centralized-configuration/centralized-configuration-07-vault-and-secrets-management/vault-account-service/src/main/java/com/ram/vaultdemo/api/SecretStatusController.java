package com.ram.vaultdemo.api;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class SecretStatusController {
    @Value("${banking.datasource.url:NOT_CONFIGURED}")
    private String jdbcUrl;

    @Value("${banking.datasource.username:}")
    private String username;

    @Value("${banking.datasource.password:}")
    private String password;

    @GetMapping("/api/accounts/secret-status")
    public Map<String, Object> status() {
        return Map.of(
                "vaultSecretLoaded", !username.isBlank() && !password.isBlank(),
                "jdbcUrlConfigured", !jdbcUrl.equals("NOT_CONFIGURED"),
                "jdbcUrl", jdbcUrl,
                "credentialValuesReturned", false
        );
    }
}
