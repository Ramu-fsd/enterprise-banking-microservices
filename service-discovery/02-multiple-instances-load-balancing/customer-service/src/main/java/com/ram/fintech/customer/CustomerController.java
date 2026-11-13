package com.ram.fintech.customer;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    private final int port;

    public CustomerController(@Value("${server.port}") int port) {
        this.port = port;
    }

    @GetMapping("/{customerId}")
    public CustomerResponse find(@PathVariable String customerId) {
        return new CustomerResponse(customerId, "Ravi Kumar", "ACTIVE",
                "customer-service-" + port, port);
    }

    public record CustomerResponse(String customerId, String customerName,
                                   String status, String instanceId, int port) {}
}
