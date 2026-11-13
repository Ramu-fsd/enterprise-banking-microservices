package com.ram.fintech.eventual;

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
public class PaymentCommandController {
    private final PaymentCommandService service;
    public PaymentCommandController(PaymentCommandService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public PaymentCommandService.CommandResponse accept(@Valid @RequestBody PaymentRequest request) {
        try {
            return service.accept(new PaymentCommandService.PaymentRequest(
                    request.paymentId(), request.fromAccount(), request.toAccount(), request.amount()));
        } catch (DuplicateKeyException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Payment ID already exists");
        }
    }

    public record PaymentRequest(@NotBlank String paymentId, @NotBlank String fromAccount,
                                 @NotBlank String toAccount, @NotNull @DecimalMin("0.01") BigDecimal amount) {}
}
