package com.ram.fintech.customer;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    @GetMapping("/{customerId}")
    public CustomerView getCustomer(@PathVariable String customerId) {
        if (!"CUST-2001".equals(customerId)) {
            throw new CustomerNotFoundException(customerId);
        }
        return new CustomerView(customerId, "Meera Iyer", "ACTIVE");
    }
}
