package com.ram.fintech.customer;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/customers")
public class CustomerController {
    @GetMapping("/{customerId}")
    public Map<String, Object> getCustomer(@PathVariable String customerId) {
        return Map.of(
            "customerId", customerId,
            "name", "Aarav Sharma",
            "segment", "PREMIUM",
            "service", "customer-service",
            "authorizationNote", "Add customer ownership authorization in this service"
        );
    }
}
