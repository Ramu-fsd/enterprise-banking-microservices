package com.ram.fintech.customer;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CustomerControllerTests {
    private final CustomerController controller = new CustomerController();

    @Test
    void shouldReturnCustomer() {
        assertEquals("Arjun Mehta", controller.getCustomer("CUST-5001").customerName());
    }

    @Test
    void shouldRejectUnknownCustomer() {
        assertThrows(CustomerNotFoundException.class,
                () -> controller.getCustomer("CUST-UNKNOWN"));
    }
}
