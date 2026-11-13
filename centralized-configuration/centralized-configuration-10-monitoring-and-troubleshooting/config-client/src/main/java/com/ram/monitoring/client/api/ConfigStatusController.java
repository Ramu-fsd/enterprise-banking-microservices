package com.ram.monitoring.client.api;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class ConfigStatusController {
    @Value("${account.service-name:unknown}")
    private String serviceName;

    @Value("${account.monitoring.criticality:unset}")
    private String criticality;

    @GetMapping("/api/monitoring/config-status")
    public Map<String, Object> status() {
        return Map.of("serviceName", serviceName, "criticality", criticality);
    }
}
