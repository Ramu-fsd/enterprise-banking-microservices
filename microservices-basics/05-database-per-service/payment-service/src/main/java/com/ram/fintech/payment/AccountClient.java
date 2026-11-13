package com.ram.fintech.payment;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class AccountClient {
    private final RestClient restClient;

    public AccountClient(RestClient.Builder builder,
                         @Value("${services.account.base-url}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    public AccountView getAccount(String accountNumber) {
        return restClient.get()
                .uri("/api/accounts/{accountNumber}", accountNumber)
                .retrieve()
                .body(AccountView.class);
    }

    public record AccountView(String accountNumber, String customerId,
                              String status, String currency) {}
}
