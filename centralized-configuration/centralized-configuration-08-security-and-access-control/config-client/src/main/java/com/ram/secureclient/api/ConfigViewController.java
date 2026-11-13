package com.ram.secureclient.api;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class ConfigViewController {
    @Value("${account.service-name:unknown}")
    private String serviceName;

    @Value("${account.security.policy-name:unset}")
    private String policyName;

    @Value("${platform.api.default-page-size:20}")
    private int defaultPageSize;

    @GetMapping("/api/config/security-demo")
    public Map<String, Object> view() {
        return Map.of(
                "serviceName", serviceName,
                "policyName", policyName,
                "defaultPageSize", defaultPageSize,
                "credentialsReturned", false
        );
    }
}
