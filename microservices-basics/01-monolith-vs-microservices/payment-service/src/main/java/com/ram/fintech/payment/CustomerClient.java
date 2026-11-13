package com.ram.fintech.payment;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class CustomerClient {
    private final RestClient restClient;

    public CustomerClient(RestClient.Builder builder,
                          @Value("${services.customer.base-url}") String customerBaseUrl) {
        this.restClient = builder.baseUrl(customerBaseUrl).build();
    }

    public CustomerView findCustomer(String customerId) {
        return restClient.get()
                .uri("/api/customers/{customerId}", customerId)
                .retrieve()
                .body(CustomerView.class);
    }
}
