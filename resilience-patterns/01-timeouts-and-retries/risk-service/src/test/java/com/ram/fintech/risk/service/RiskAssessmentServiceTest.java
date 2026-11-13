package com.ram.fintech.risk.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RiskAssessmentServiceTest {
    private final RiskAssessmentService service = new RiskAssessmentService();

    @Test
    void returnsAssessmentInNormalMode() {
        var result = service.assess("CUST-1001");
        assertEquals("LOW", result.riskLevel());
        assertEquals("APPROVE", result.decision());
    }

    @Test
    void throwsWhenRiskEngineIsUnavailable() {
        service.setMode(RiskAssessmentService.Mode.UNAVAILABLE);
        assertThrows(RiskServiceUnavailableException.class, () -> service.assess("CUST-1001"));
    }
}
