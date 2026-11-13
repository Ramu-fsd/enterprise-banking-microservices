package com.ram.fintech.risk;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class RiskController {
    private final SimulationState state;
    public RiskController(SimulationState state) { this.state = state; }

    @GetMapping("/risk/assess/{customerId}")
    public RiskAssessment assess(@PathVariable String customerId) throws InterruptedException {
        if (state.get() == SimulationState.Mode.UNAVAILABLE) {
            throw new DownstreamUnavailableException();
        }
        if (state.get() == SimulationState.Mode.SLOW) {
            Thread.sleep(5000);
        }
        return new RiskAssessment(customerId, "LOW", "Assessment completed");
    }

    @PostMapping("/simulation/{mode}")
    public String setMode(@PathVariable String mode) {
        state.set(SimulationState.Mode.valueOf(mode.toUpperCase()));
        return "Simulation mode: " + state.get();
    }

    public record RiskAssessment(String customerId, String riskLevel, String message) {}

    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    static class DownstreamUnavailableException extends RuntimeException {}
}
