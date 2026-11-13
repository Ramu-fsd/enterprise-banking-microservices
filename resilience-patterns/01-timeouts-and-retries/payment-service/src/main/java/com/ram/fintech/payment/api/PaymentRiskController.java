package com.ram.fintech.payment.api;

import com.ram.fintech.payment.dto.RiskAssessment;
import com.ram.fintech.payment.service.PaymentRiskService;
import com.ram.fintech.payment.service.RiskAssessmentFailedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentRiskController {
    private final PaymentRiskService service;

    public PaymentRiskController(PaymentRiskService service) {
        this.service = service;
    }

    @GetMapping("/{paymentId}/risk/{customerId}")
    public RiskAssessment assess(@PathVariable String paymentId, @PathVariable String customerId) {
        return service.assessRisk(customerId);
    }

    @ExceptionHandler(RiskAssessmentFailedException.class)
    public ResponseEntity<ErrorResponse> handleRiskFailure(RiskAssessmentFailedException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ErrorResponse("RISK_SERVICE_UNAVAILABLE", ex.getMessage()));
    }

    public record ErrorResponse(String code, String message) {}
}
