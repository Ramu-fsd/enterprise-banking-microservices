package com.ram.fintech.payment.api;

import com.ram.fintech.payment.dto.PaymentRiskResponse;
import com.ram.fintech.payment.service.PaymentRiskService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentRiskController {
    private final PaymentRiskService service;
    public PaymentRiskController(PaymentRiskService service) { this.service = service; }

    @GetMapping("/{paymentId}/risk/{customerId}")
    public ResponseEntity<PaymentRiskResponse> assess(
            @PathVariable String paymentId, @PathVariable String customerId) {
        PaymentRiskResponse result = service.assess(paymentId, customerId);
        if ("RISK_CHECK_PENDING".equals(result.status())) {
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(result);
        }
        return ResponseEntity.ok(result);
    }
}
