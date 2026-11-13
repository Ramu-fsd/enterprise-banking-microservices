package com.ram.fintech.payment;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

@RestController
@RequestMapping("/api/payments")
public class PaymentCustomerController {
    private final RestClient customerClient;

    public PaymentCustomerController(RestClient.Builder builder) {
        this.customerClient = builder.baseUrl("http://CUSTOMER-SERVICE").build();
    }

    @GetMapping("/{paymentId}/customer")
    public PaymentCustomerView customer(@PathVariable String paymentId) {
        var customer = customerClient.get()
                .uri("/api/customers/CUST-LB-1001")
                .retrieve()
                .body(CustomerResponse.class);
        return new PaymentCustomerView(paymentId, customer);
    }

    public record CustomerResponse(String customerId, String customerName, String status,
                                   String instanceId, int port) {}
    public record PaymentCustomerView(String paymentId, CustomerResponse customer) {}
}
