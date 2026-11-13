package com.ram.clusteraccount.api;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class AccountConfigController {
    @Value("${account.service-name:unknown}")
    private String serviceName;

    @Value("${account.transfer.daily-limit:0}")
    private long dailyTransferLimit;

    @GetMapping("/api/accounts/config")
    public Map<String, Object> config() {
        return Map.of(
                "serviceName", serviceName,
                "dailyTransferLimit", dailyTransferLimit
        );
    }
}
