package com.ram.fintech.payment;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PaymentControllerTests {
    @Test
    void shouldComposePaymentWithCustomerResponse() {
        CustomerClient customerClient = mock(CustomerClient.class);
        when(customerClient.findCustomer("CUST-2001"))
                .thenReturn(new CustomerView("CUST-2001", "Meera Iyer", "ACTIVE"));

        PaymentView result = new PaymentController(customerClient).getPayment("PAY-2001");

        assertEquals("PAY-2001", result.paymentId());
        assertEquals("Meera Iyer", result.customerName());
        assertEquals("PROCESSING", result.status());
    }
}
