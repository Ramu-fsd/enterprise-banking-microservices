package com.ram.fintech.payment;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
@RestController
@RequestMapping("/api/payments")
public class PaymentCustomerController {
    private final RestClient customerClient;
    public PaymentCustomerController(RestClient.Builder builder) {
        this.customerClient = builder.baseUrl("http://CUSTOMER-SERVICE").build();
    }
    @GetMapping("/{paymentId}/customer")
    public ResponseEntity<?> customer(@PathVariable String paymentId) {
        try {
            var customer = customerClient.get().uri("/api/customers/CUST-RES-1001")
                    .retrieve().body(CustomerResponse.class);
            return ResponseEntity.ok(new PaymentCustomerView(paymentId, customer));
        } catch (RestClientException exception) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(new DependencyFailure(paymentId, "CUSTOMER_SERVICE_UNAVAILABLE",
                            "Customer Service did not respond successfully."));
        }
    }
    public record CustomerResponse(String customerId, String customerName, String status, int instancePort) {}
    public record PaymentCustomerView(String paymentId, CustomerResponse customer) {}
    public record DependencyFailure(String paymentId, String code, String message) {}
}
