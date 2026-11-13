package com.ram.fintech.risk.service;

import com.ram.fintech.risk.api.RiskController.RiskAssessment;
import org.springframework.stereotype.Service;

@Service
public class RiskAssessmentService {
    public enum Mode { NORMAL, SLOW, UNAVAILABLE }

    private volatile Mode mode = Mode.NORMAL;

    public RiskAssessment assess(String customerId) {
        Mode current = mode;
        if (current == Mode.SLOW) {
            try {
                Thread.sleep(4_000);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Risk assessment interrupted", ex);
            }
        }
        if (current == Mode.UNAVAILABLE) {
            throw new RiskServiceUnavailableException("Risk engine is temporarily unavailable");
        }
        return new RiskAssessment(customerId, "LOW", "APPROVE", "risk-service");
    }

    public void setMode(Mode mode) {
        this.mode = mode;
    }
}
