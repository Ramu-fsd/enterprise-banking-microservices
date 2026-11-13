package com.ram.fintech.customer;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    @GetMapping("/{customerId}")
    public Map<String, Object> getCustomer(@PathVariable String customerId) {
        return Map.of(
                "customerId", customerId,
                "name", "Aarav Sharma",
                "status", "ACTIVE",
                "service", "customer-service"
        );
    }
}
