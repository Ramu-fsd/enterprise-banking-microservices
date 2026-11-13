package com.ram.fintech.payment;

import java.util.Map;
import java.math.BigDecimal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
public class PaymentServiceController {
    @GetMapping("/{paymentId}")
    public Map<String, Object> getPayment(@PathVariable String paymentId) {
        return Map.of("paymentId", paymentId, "amount", new BigDecimal("1250.50"), "currency", "INR", "status", "COMPLETED", "service", "payment-service");
    }
}
