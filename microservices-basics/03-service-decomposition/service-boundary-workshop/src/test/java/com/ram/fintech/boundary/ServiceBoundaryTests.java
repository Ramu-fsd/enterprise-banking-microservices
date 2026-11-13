package com.ram.fintech.boundary;

import com.ram.fintech.boundary.account.AccountQueryService;
import com.ram.fintech.boundary.payment.PaymentQueryService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ServiceBoundaryTests {
    @Test
    void accountCapabilityReturnsItsOwnModel() {
        var result = new AccountQueryService().find("ACC-4001");
        assertEquals("ACTIVE", result.status());
        assertEquals("INR", result.currency());
    }

    @Test
    void paymentCapabilityReturnsItsOwnModel() {
        var result = new PaymentQueryService().find("PAY-4001");
        assertEquals("SETTLED", result.status());
        assertEquals("4200.0", result.amount().toString());
    }

    @Test
    void unknownPaymentIsRejectedByPaymentCapability() {
        assertThrows(RuntimeException.class,
                () -> new PaymentQueryService().find("PAY-UNKNOWN"));
    }
}
