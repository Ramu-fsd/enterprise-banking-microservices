package com.ram.fintech.payment;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;

@RestController
@RequestMapping("/api/payments")
public class PaymentDecisionController {
    private final org.springframework.web.client.RestClient riskClient;
    public PaymentDecisionController(org.springframework.web.client.RestClient riskClient) {
        this.riskClient = riskClient;
    }

    @GetMapping("/{paymentId}/decision")
    public ResponseEntity<?> decision(@PathVariable String paymentId) {
        try {
            var risk = riskClient.get().uri("/api/risk/assess/CUST-7001")
                    .retrieve().body(RiskAssessment.class);
            return ResponseEntity.ok(new PaymentDecision(paymentId, "REVIEW_READY",
                    risk == null ? "No risk response" : risk.riskLevel()));
        } catch (RestClientException ex) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(new FailureResponse(paymentId, "DEPENDENCY_UNAVAILABLE",
                            "Risk assessment is temporarily unavailable"));
        }
    }

    public record RiskAssessment(String customerId, String riskLevel, String message) {}
    public record PaymentDecision(String paymentId, String status, String riskLevel) {}
    public record FailureResponse(String paymentId, String code, String message) {}
}
