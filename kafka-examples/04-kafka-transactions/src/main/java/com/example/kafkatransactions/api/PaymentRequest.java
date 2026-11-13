package com.example.kafkatransactions.api;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
public record PaymentRequest(@NotBlank String paymentId, @NotBlank String sourceAccount,
 @NotBlank String destinationAccount, @NotNull @DecimalMin("0.01") BigDecimal amount,
 @NotBlank String currency, boolean simulateFailure) {}
