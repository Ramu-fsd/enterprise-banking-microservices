package com.ram.fintech.payment;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class PaymentControllerTests {
    @Test
    void shouldUseCustomerApiContractToBuildPaymentResponse() {
        CustomerClient client = mock(CustomerClient.class);
        when(client.getCustomer("CUST-3001"))
                .thenReturn(new CustomerView("CUST-3001", "Nisha Varma", "ACTIVE"));

        PaymentView result = new PaymentController(client).getPayment("PAY-3001");

        assertEquals("PAY-3001", result.paymentId());
        assertEquals("Nisha Varma", result.customerName());
        assertEquals("ACCEPTED", result.status());
    }
}
