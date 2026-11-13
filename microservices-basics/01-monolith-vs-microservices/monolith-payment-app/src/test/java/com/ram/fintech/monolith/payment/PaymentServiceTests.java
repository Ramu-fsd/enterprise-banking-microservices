package com.ram.fintech.monolith.payment;

import com.ram.fintech.monolith.customer.CustomerDirectory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PaymentServiceTests {
    @Test
    void shouldReturnPaymentWithCustomerDetails() {
        PaymentService service = new PaymentService(new CustomerDirectory());

        PaymentView result = service.findPayment("PAY-1001");

        assertEquals("PAY-1001", result.paymentId());
        assertEquals("Ananya Rao", result.customerName());
        assertEquals("COMPLETED", result.status());
    }
}
