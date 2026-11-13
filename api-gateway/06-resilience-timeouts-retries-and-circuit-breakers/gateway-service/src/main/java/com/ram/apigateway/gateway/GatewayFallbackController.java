package com.ram.apigateway.gateway;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
public class GatewayFallbackController {

    @GetMapping("/fallback/accounts")
    public Mono<ResponseEntity<Map<String, String>>> accountFallback() {
        return Mono.just(ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of(
                        "code", "ACCOUNT_SERVICE_TEMPORARILY_UNAVAILABLE",
                        "message", "Account service is temporarily unavailable. Please retry later.",
                        "outcome", "NOT_CONFIRMED")));
    }

    @GetMapping("/fallback/customers")
    public Mono<ResponseEntity<Map<String, String>>> customerFallback() {
        return Mono.just(ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of(
                        "code", "CUSTOMER_SERVICE_TEMPORARILY_UNAVAILABLE",
                        "message", "Customer service is temporarily unavailable. Please retry later.")));
    }
}
