package com.ram.fintech.risk.service;

import com.ram.fintech.risk.api.RiskController.Assessment;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
public class RiskService {
    public enum Mode { NORMAL, UNAVAILABLE }
    private volatile Mode mode = Mode.NORMAL;

    public Assessment assess(String customerId) {
        if (mode == Mode.UNAVAILABLE) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Risk engine unavailable");
        }
        return new Assessment(customerId, "LOW", "APPROVE");
    }
    public void setMode(Mode mode) { this.mode = mode; }
}
