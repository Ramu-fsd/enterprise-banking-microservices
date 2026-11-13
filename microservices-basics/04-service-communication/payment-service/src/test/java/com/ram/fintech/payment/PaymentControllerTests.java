package com.ram.fintech.payment;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class PaymentControllerTests {
    @Test
    void shouldCallCustomerContractAndComposePaymentResponse() {
        CustomerClient customerClient = mock(CustomerClient.class);
        when(customerClient.getCustomer("CUST-5001"))
                .thenReturn(new CustomerView("CUST-5001", "Arjun Mehta", "ACTIVE"));

        PaymentView result = new PaymentController(customerClient).getPayment("PAY-5001");

        assertEquals("PAY-5001", result.paymentId());
        assertEquals("Arjun Mehta", result.customerName());
        assertEquals("ACCEPTED", result.status());
        assertEquals(0, result.amount().compareTo(java.math.BigDecimal.valueOf(3100.00)));
    }
}
