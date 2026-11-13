package com.ram.fintech.risk.api;

import com.ram.fintech.risk.service.RiskAssessmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/risk")
public class RiskController {
    private final RiskAssessmentService service;

    public RiskController(RiskAssessmentService service) {
        this.service = service;
    }

    @GetMapping("/{customerId}")
    public ResponseEntity<RiskAssessment> assess(@PathVariable String customerId) {
        return ResponseEntity.ok(service.assess(customerId));
    }

    @PostMapping("/simulation/{mode}")
    public ResponseEntity<String> setMode(@PathVariable RiskAssessmentService.Mode mode) {
        service.setMode(mode);
        return ResponseEntity.ok("Risk service mode set to " + mode);
    }

    public record RiskAssessment(String customerId, String riskLevel, String decision, String evaluatedBy) {}
}
