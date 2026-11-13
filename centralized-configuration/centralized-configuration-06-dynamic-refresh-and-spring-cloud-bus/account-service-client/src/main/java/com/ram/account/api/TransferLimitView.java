package com.ram.account.api;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RefreshScope
public class TransferLimitView {
    private final Environment environment;

    @Value("${account.service-name}")
    private String serviceName;

    @Value("${account.environment:unknown}")
    private String configuredEnvironment;

    @Value("${account.transfer.daily-limit:0}")
    private long dailyTransferLimit;

    public TransferLimitView(Environment environment) {
        this.environment = environment;
    }

    @GetMapping("/api/accounts/config")
    public Map<String, Object> config() {
        return Map.of(
                "serviceName", serviceName,
                "environment", configuredEnvironment,
                "activeProfiles", String.join(",", environment.getActiveProfiles()),
                "dailyTransferLimit", dailyTransferLimit,
                "instancePort", environment.getProperty("local.server.port", "configured-port")
        );
    }
}
