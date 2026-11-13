package com.ram.fintech.payment;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final RestClient accountRestClient;

    public PaymentController(RestClient accountRestClient) {
        this.accountRestClient = accountRestClient;
    }

    @GetMapping("/{paymentId}/account")
    public Map<String, Object> getPaymentAccount(@PathVariable String paymentId) {
        Map<?, ?> account = accountRestClient.get()
                .uri("/api/accounts/ACC-1001")
                .retrieve()
                .body(Map.class);

        return Map.of("paymentId", paymentId, "accountLookup", account,
                "communication", "mutual-tls");
    }
}
