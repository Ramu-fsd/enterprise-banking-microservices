package com.ram.fintech.customer;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    @GetMapping("/{customerId}")
    public CustomerResponse find(@PathVariable String customerId) {
        return new CustomerResponse(customerId, "Ravi Kumar", "ACTIVE");
    }

    public record CustomerResponse(String customerId, String customerName, String status) {}
}
