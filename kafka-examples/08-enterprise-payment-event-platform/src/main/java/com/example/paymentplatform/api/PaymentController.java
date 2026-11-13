package com.example.paymentplatform.api;

import com.example.paymentplatform.domain.Payment;
import com.example.paymentplatform.repo.PaymentLedgerRepository;
import com.example.paymentplatform.repo.PaymentRepository;
import com.example.paymentplatform.service.PaymentCommandService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class PaymentController {
    private final PaymentCommandService commandService;
    private final PaymentRepository payments;
    private final PaymentLedgerRepository ledger;

    public PaymentController(PaymentCommandService commandService, PaymentRepository payments,
                             PaymentLedgerRepository ledger) {
        this.commandService = commandService; this.payments = payments; this.ledger = ledger;
    }

    @PostMapping("/payments")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public PaymentResponse create(@Valid @RequestBody CreatePaymentRequest request) {
        return PaymentResponse.from(commandService.create(request));
    }

    @GetMapping("/payments/{paymentId}")
    public PaymentResponse get(@PathVariable String paymentId) {
        Payment payment = payments.findById(paymentId)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found: " + paymentId));
        return PaymentResponse.from(payment);
    }

    @GetMapping("/ledger")
    public List<?> ledger() { return ledger.findAllByOrderByPostedAtDesc(); }
}
