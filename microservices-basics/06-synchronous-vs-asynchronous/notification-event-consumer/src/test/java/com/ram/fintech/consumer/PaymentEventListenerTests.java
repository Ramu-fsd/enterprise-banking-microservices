package com.ram.fintech.consumer;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class PaymentEventListenerTests {
    @Test
    void acceptsPaymentEventForNotificationWorkflow() {
        var listener = new PaymentEventListener();
        assertDoesNotThrow(() -> listener.onPaymentEvent(
                new PaymentEvent("EVT-6001", "PAY-6001", "CUST-6001", "ACCEPTED")));
    }
}
