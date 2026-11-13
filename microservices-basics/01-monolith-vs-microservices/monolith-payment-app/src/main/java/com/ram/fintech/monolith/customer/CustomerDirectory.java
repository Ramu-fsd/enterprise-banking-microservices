package com.ram.fintech.monolith.customer;

import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class CustomerDirectory {
    private final Map<String, String> customers = Map.of(
            "CUST-1001", "Ananya Rao",
            "CUST-1002", "Vikram Shah"
    );

    public String customerName(String customerId) {
        return customers.getOrDefault(customerId, "UNKNOWN");
    }
}
