package com.ram.fintech.redispubsub;

import static org.junit.jupiter.api.Assertions.*;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class PaymentStatusEventTest {
    @Test
    void eventCarriesItsIdentityAndStatus() {
        PaymentStatusEvent event = new PaymentStatusEvent(
                "EVT-1", "PAY-1001", "SETTLED", Instant.parse("2026-11-06T10:15:30Z"));
        assertEquals("EVT-1", event.eventId());
        assertEquals("PAY-1001", event.paymentId());
        assertEquals("SETTLED", event.status());
    }
}
