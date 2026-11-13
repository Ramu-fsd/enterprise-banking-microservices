package com.ram.fintech.outbox;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentService service;
    public PaymentController(PaymentService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public PaymentService.PaymentResponse create(@Valid @RequestBody PaymentRequest request) {
        try {
            return service.create(new PaymentService.CreatePaymentRequest(
                    request.paymentId(), request.fromAccount(), request.toAccount(), request.amount()));
        } catch (DuplicateKeyException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Payment ID already exists");
        }
    }

    @GetMapping("/{paymentId}")
    public PaymentService.PaymentDetails get(@PathVariable String paymentId) {
        PaymentService.PaymentDetails result = service.find(paymentId);
        if (result == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found");
        return result;
    }

    public record PaymentRequest(@NotBlank String paymentId, @NotBlank String fromAccount,
                                 @NotBlank String toAccount, @NotNull @DecimalMin("0.01") BigDecimal amount) {}
}
