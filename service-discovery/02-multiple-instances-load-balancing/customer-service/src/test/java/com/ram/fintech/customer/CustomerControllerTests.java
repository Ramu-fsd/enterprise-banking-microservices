package com.ram.fintech.customer;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class CustomerControllerTests {
    @Test
    void responseIdentifiesTheServingInstance() {
        var controller = new CustomerController(8083);
        var response = controller.find("CUST-LB-1001");
        assertEquals(8083, response.port());
        assertEquals("customer-service-8083", response.instanceId());
    }
}
