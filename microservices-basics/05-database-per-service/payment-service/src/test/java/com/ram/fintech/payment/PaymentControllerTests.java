package com.ram.fintech.payment;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PaymentControllerTests {
    @Test
    void rejectsNonPositiveAmountBeforeCallingAccountService() {
        AccountClient accountClient = mock(AccountClient.class);
        PaymentRepository repository = mock(PaymentRepository.class);
        PaymentController controller = new PaymentController(accountClient, repository);

        assertThrows(IllegalArgumentException.class,
                () -> controller.create(new PaymentController.CreatePaymentRequest(
                        "ACC-5001", BigDecimal.ZERO)));
        verifyNoInteractions(accountClient, repository);
    }
}
