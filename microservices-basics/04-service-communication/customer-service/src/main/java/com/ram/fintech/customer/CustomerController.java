package com.ram.fintech.customer;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    @GetMapping("/{customerId}")
    public CustomerView getCustomer(@PathVariable String customerId) {
        if (!"CUST-5001".equals(customerId)) {
            throw new CustomerNotFoundException(customerId);
        }
        return new CustomerView(customerId, "Arjun Mehta", "ACTIVE");
    }

    @ExceptionHandler(CustomerNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiError handleNotFound(CustomerNotFoundException exception) {
        return new ApiError(exception.getMessage());
    }
}
