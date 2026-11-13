package com.ram.fintech.idempotency.api;
import com.ram.fintech.idempotency.service.PaymentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
 private final PaymentService service;
 public PaymentController(PaymentService service) { this.service = service; }
 @PostMapping
 public ResponseEntity<Map<String,Object>> create(@RequestHeader("Idempotency-Key") @NotBlank String key,
       @Valid @RequestBody CreatePaymentRequest request) {
  var result = service.create(key, request);
  return ResponseEntity.status(result.httpStatus()).body(result.body());
 }
 public record CreatePaymentRequest(@NotBlank String fromAccount, @NotBlank String toAccount,
       @NotNull @DecimalMin("0.01") BigDecimal amount, @NotBlank String currency) {}
}
