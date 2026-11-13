package com.ram.fintech.risk.service;

import com.ram.fintech.risk.api.RiskController.Assessment;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RiskService {
    public enum Mode { NORMAL, SLOW, UNAVAILABLE }
    private volatile Mode mode = Mode.NORMAL;

    public Assessment assess(String customerId) {
        Mode current = mode;
        if (current == Mode.SLOW) {
            try {
                Thread.sleep(3_000);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Risk request interrupted", ex);
            }
        }
        if (current == Mode.UNAVAILABLE) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Risk engine unavailable");
        }
        return new Assessment(customerId, "LOW", "APPROVE");
    }

    public void setMode(Mode mode) { this.mode = mode; }
}
