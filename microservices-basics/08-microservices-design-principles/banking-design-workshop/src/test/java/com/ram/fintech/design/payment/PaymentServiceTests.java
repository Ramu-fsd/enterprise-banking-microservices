package com.ram.fintech.design.payment;

import com.ram.fintech.design.account.Account;
import com.ram.fintech.design.account.AccountQuery;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PaymentServiceTests {
    @Test
    void acceptsPaymentForActiveAccount() {
        AccountQuery accounts = mock(AccountQuery.class);
        when(accounts.findActiveAccount("ACC-8001")).thenReturn(Optional.of(
                new Account("ACC-8001", "CUST-8001", "ACTIVE", new BigDecimal("15000.00"))));
        var service = new PaymentService(accounts);

        var payment = service.submit("PAY-8001", "ACC-8001", new BigDecimal("2500.00"));

        assertEquals("ACCEPTED", payment.status());
    }

    @Test
    void rejectsNonPositiveAmount() {
        var service = new PaymentService(mock(AccountQuery.class));
        assertThrows(IllegalArgumentException.class,
                () -> service.submit("PAY-8002", "ACC-8001", BigDecimal.ZERO));
    }
}
