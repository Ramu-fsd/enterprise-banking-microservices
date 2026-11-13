package com.ram.fintech.rest;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class PaymentConfirmationControllerTests {
    @Test
    void returnsImmediateConfirmation() {
        var response = new PaymentConfirmationController().confirmation("PAY-6001");
        assertEquals("PAY-6001", response.paymentId());
        assertEquals("ACCEPTED", response.status());
    }
}
