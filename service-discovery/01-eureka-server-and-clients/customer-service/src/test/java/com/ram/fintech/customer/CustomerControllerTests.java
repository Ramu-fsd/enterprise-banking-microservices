package com.ram.fintech.customer;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class CustomerControllerTests {
    @Test
    void returnsCustomerDetails() {
        var response = new CustomerController().find("CUST-DS-1001");
        assertEquals("CUST-DS-1001", response.customerId());
        assertEquals("ACTIVE", response.status());
    }
}
