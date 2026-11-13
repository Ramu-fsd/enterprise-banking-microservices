package com.ram.fintech.risk;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class RiskControllerTests {
    @Test
    void returnsRiskAssessmentInNormalMode() throws Exception {
        var state = new SimulationState();
        var controller = new RiskController(state);
        var result = controller.assess("CUST-7001");
        assertEquals("LOW", result.riskLevel());
    }
}
