package com.ram.fintech.payment;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final CustomerClient customerClient;

    public PaymentController(CustomerClient customerClient) {
        this.customerClient = customerClient;
    }

    @GetMapping("/{paymentId}")
    public PaymentView getPayment(@PathVariable String paymentId) {
        CustomerView customer = customerClient.getCustomer("CUST-5001");
        return new PaymentView(paymentId, customer.customerId(),
                customer.customerName(), "ACCEPTED", 3100.00);
    }
}
