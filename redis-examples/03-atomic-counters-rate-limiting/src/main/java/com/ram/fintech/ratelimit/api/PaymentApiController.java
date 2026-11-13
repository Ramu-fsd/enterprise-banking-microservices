package com.ram.fintech.ratelimit.api;

import com.ram.fintech.ratelimit.service.RedisRateLimiter;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentApiController {
    private final RedisRateLimiter rateLimiter;
    public PaymentApiController(RedisRateLimiter rateLimiter) { this.rateLimiter = rateLimiter; }

    @GetMapping("/status")
    public ResponseEntity<Map<String,Object>> status(
            @RequestHeader("X-Client-Id") @NotBlank String clientId) {
        var decision = rateLimiter.check(clientId, 5, 60);
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-RateLimit-Limit", Long.toString(decision.limit()));
        headers.set("X-RateLimit-Remaining", Long.toString(decision.remaining()));
        headers.set("Retry-After", Long.toString(decision.retryAfterSeconds()));

        if (!decision.allowed()) {
            return new ResponseEntity<>(
                Map.of("error", "RATE_LIMIT_EXCEEDED", "message", "Request limit exceeded. Retry after the current window."),
                headers, HttpStatus.TOO_MANY_REQUESTS);
        }
        return new ResponseEntity<>(
            Map.of("status", "AVAILABLE", "clientId", clientId, "message", "Request accepted"),
            headers, HttpStatus.OK);
    }
}
