package com.ram.fintech.eventproducer;

import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class PaymentEventControllerTests {
    @Test
    void submitsPaymentEventToKafkaTemplate() {
        @SuppressWarnings("unchecked")
        KafkaTemplate<String, PaymentEvent> template = mock(KafkaTemplate.class);
        var controller = new PaymentEventController(template);
        var event = new PaymentEvent("EVT-6001", "PAY-6001", "CUST-6001", "ACCEPTED");

        var response = controller.publish(event);

        assertEquals("SUBMITTED", response.status());
        verify(template).send("payment-events", "PAY-6001", event);
    }
}
