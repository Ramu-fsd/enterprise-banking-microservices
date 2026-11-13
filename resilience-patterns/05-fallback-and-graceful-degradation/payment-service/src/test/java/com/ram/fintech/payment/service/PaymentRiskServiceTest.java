package com.ram.fintech.payment.service;

import com.ram.fintech.payment.client.RiskClient;
import com.ram.fintech.payment.dto.RiskAssessment;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.ResourceAccessException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PaymentRiskServiceTest {
    private final RiskClient riskClient = mock(RiskClient.class);
    private final PaymentRiskService service = new PaymentRiskService(riskClient);

    @Test
    void returnsCompletedAssessmentWhenRiskServiceSucceeds() {
        when(riskClient.assess("CUST-1"))
                .thenReturn(new RiskAssessment("CUST-1", "LOW", "APPROVE"));
        var response = service.assess("PAY-1", "CUST-1");
        assertEquals("RISK_CHECK_COMPLETED", response.status());
        assertEquals("APPROVE", response.decision());
    }

    @Test
    void returnsPendingRatherThanApprovingWhenRiskServiceFails() {
        when(riskClient.assess("CUST-1"))
                .thenThrow(new ResourceAccessException("connection refused"));
        var response = service.assess("PAY-1", "CUST-1");
        assertEquals("RISK_CHECK_PENDING", response.status());
        assertEquals("PENDING", response.decision());
        assertNull(response.riskLevel());
    }
}
