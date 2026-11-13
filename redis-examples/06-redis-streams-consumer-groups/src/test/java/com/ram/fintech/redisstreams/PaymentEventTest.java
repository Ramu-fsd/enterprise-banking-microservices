package com.ram.fintech.redisstreams;

import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class PaymentEventTest {
    @Test
    void preservesPaymentEventValues() {
        PaymentEvent event = new PaymentEvent("PAY-1001", "CUST-42",
                new BigDecimal("1250.50"), "INR", "AUTHORIZED");
        assertEquals("PAY-1001", event.paymentId());
        assertEquals(new BigDecimal("1250.50"), event.amount());
        assertEquals("AUTHORIZED", event.status());
    }
}
