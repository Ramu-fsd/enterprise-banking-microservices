package com.ram.fintech.rest;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentConfirmationController {
    @GetMapping("/{paymentId}/confirmation")
    public PaymentConfirmation confirmation(@PathVariable String paymentId) {
        return new PaymentConfirmation(paymentId, "ACCEPTED",
                "Payment request accepted for processing");
    }

    public record PaymentConfirmation(String paymentId, String status, String message) {}
}
