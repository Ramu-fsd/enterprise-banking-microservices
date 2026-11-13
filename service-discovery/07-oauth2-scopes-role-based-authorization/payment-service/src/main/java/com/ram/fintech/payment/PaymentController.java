package com.ram.fintech.payment;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    @GetMapping("/{paymentId}")
    public Map<String, Object> getPayment(@PathVariable String paymentId) {
        return Map.of("paymentId", paymentId, "amount", new BigDecimal("1250.50"),
                "currency", "INR", "status", "COMPLETED");
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createPayment(@RequestBody PaymentRequest request) {
        Map<String, Object> response = Map.of(
                "paymentId", "PAY-" + UUID.randomUUID(),
                "accountId", request.accountId(),
                "amount", request.amount(),
                "currency", request.currency(),
                "status", "ACCEPTED"
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    public record PaymentRequest(String accountId, BigDecimal amount, String currency) { }
}
