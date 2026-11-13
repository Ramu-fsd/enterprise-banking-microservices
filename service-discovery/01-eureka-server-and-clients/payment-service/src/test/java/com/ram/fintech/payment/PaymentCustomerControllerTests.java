package com.ram.fintech.payment;

import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class PaymentCustomerControllerTests {
    @Test
    void createsControllerUsingLogicalServiceName() {
        var controller = new PaymentCustomerController(RestClient.builder());
        assertNotNull(controller);
    }
}
