package com.ram.fintech.customer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
class CustomerControllerTests {
    @Test
    void normalModeReturnsCustomer() throws Exception {
        var controller = new CustomerController(new SimulationState(), 8081);
        var response = controller.find("CUST-RES-1001");
        assertEquals("ACTIVE", response.status());
        assertEquals(8081, response.instancePort());
    }
}
