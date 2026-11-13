package com.ram.fintech.risk.api;

import com.ram.fintech.risk.service.RiskService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/risk")
public class RiskController {
    private final RiskService service;
    public RiskController(RiskService service) { this.service = service; }

    @GetMapping("/{customerId}")
    public Assessment assess(@PathVariable String customerId) {
        return service.assess(customerId);
    }

    @PostMapping("/simulation/{mode}")
    public ResponseEntity<String> setMode(@PathVariable RiskService.Mode mode) {
        service.setMode(mode);
        return ResponseEntity.ok("Risk service mode set to " + mode);
    }

    public record Assessment(String customerId, String riskLevel, String decision) {}
}
