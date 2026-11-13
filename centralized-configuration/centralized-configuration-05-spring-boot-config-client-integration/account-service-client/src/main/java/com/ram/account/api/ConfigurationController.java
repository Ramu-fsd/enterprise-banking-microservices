package com.ram.account.api;

import com.ram.account.config.AccountProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.Map;

@RestController
public class ConfigurationController {
    private final AccountProperties accountProperties;
    private final Environment environment;

    @Value("${platform.api.default-page-size:20}")
    private int defaultPageSize;

    public ConfigurationController(AccountProperties accountProperties, Environment environment) {
        this.accountProperties = accountProperties;
        this.environment = environment;
    }

    @GetMapping("/api/accounts/config")
    public Map<String, Object> configuration() {
        return Map.of(
                "serviceName", accountProperties.getServiceName(),
                "environment", accountProperties.getEnvironment(),
                "activeProfiles", Arrays.asList(environment.getActiveProfiles()),
                "maxInquiryPageSize", accountProperties.getInquiry().getMaxPageSize(),
                "cacheTtlSeconds", accountProperties.getInquiry().getCacheTtlSeconds(),
                "dailyTransferLimit", accountProperties.getTransfer().getDailyLimit(),
                "platformDefaultPageSize", defaultPageSize
        );
    }
}
