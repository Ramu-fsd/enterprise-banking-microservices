package com.ram.fintech.boundary.payment;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentQueryService paymentQueryService;

    public PaymentController(PaymentQueryService paymentQueryService) {
        this.paymentQueryService = paymentQueryService;
    }

    @GetMapping("/{paymentId}")
    public PaymentView getPayment(@PathVariable String paymentId) {
        return paymentQueryService.find(paymentId);
    }
}
