package com.ram.fintech.payment;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final CustomerClient customerClient;

    public PaymentController(CustomerClient customerClient) {
        this.customerClient = customerClient;
    }

    @GetMapping("/{paymentId}")
    public PaymentView getPayment(@PathVariable String paymentId) {
        CustomerView customer = customerClient.findCustomer("CUST-2001");
        return new PaymentView(paymentId, customer.customerId(),
                customer.customerName(), "PROCESSING", 2500.00);
    }
}
