package com.ram.fintech.customer;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CustomerControllerTests {
    @Test
    void shouldReturnKnownCustomer() {
        CustomerView result = new CustomerController().getCustomer("CUST-2001");
        assertEquals("Meera Iyer", result.customerName());
    }

    @Test
    void shouldRejectUnknownCustomer() {
        assertThrows(CustomerNotFoundException.class,
                () -> new CustomerController().getCustomer("UNKNOWN"));
    }
}
