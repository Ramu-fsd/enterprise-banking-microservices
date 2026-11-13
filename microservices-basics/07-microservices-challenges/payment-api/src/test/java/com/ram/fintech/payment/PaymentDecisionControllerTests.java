package com.ram.fintech.payment;

import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;
import static org.junit.jupiter.api.Assertions.assertEquals;

class PaymentDecisionControllerTests {
    @Test
    void returnsControlledUnavailableResponseWhenDependencyFails() {
        RestClient client = RestClient.builder().baseUrl("http://localhost:1").build();
        var controller = new PaymentDecisionController(client);
        var response = controller.decision("PAY-7001");
        assertEquals(503, response.getStatusCode().value());
    }
}
