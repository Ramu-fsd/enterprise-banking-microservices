package com.ram.fintech.customer;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CustomerControllerTests {
    private final CustomerController controller = new CustomerController();

    @Test
    void shouldReturnCustomerOwnedByThisService() {
        CustomerView result = controller.findById("CUST-3001");
        assertEquals("Nisha Varma", result.customerName());
        assertEquals("ACTIVE", result.status());
    }

    @Test
    void shouldReturnNotFoundForUnknownCustomer() {
        assertThrows(CustomerNotFoundException.class,
                () -> controller.findById("CUST-UNKNOWN"));
    }
}
