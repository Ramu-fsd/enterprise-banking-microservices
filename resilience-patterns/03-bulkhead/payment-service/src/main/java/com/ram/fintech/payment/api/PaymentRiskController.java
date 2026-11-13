package com.ram.fintech.payment.api;

import com.ram.fintech.payment.bulkhead.BulkheadExecutor;
import com.ram.fintech.payment.bulkhead.BulkheadFullException;
import com.ram.fintech.payment.client.RiskClient;
import com.ram.fintech.payment.dto.RiskAssessment;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class PaymentRiskController {
    private final BulkheadExecutor bulkhead;
    private final RiskClient riskClient;

    public PaymentRiskController(BulkheadExecutor bulkhead, RiskClient riskClient) {
        this.bulkhead = bulkhead;
        this.riskClient = riskClient;
    }

    @GetMapping("/payments/{paymentId}/risk/{customerId}")
    public RiskAssessment assess(@PathVariable String paymentId, @PathVariable String customerId) {
        return bulkhead.execute(() -> riskClient.assess(customerId));
    }

    @GetMapping("/resilience/bulkhead")
    public BulkheadExecutor.Snapshot capacity() {
        return bulkhead.snapshot();
    }

    @ExceptionHandler(BulkheadFullException.class)
    public ResponseEntity<ErrorResponse> bulkheadFull(BulkheadFullException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ErrorResponse("BULKHEAD_FULL", ex.getMessage()));
    }

    @ExceptionHandler(org.springframework.web.client.RestClientException.class)
    public ResponseEntity<ErrorResponse> downstreamFailure(org.springframework.web.client.RestClientException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ErrorResponse("RISK_SERVICE_FAILURE", "Risk service call failed"));
    }

    public record ErrorResponse(String code, String message) {}
}
