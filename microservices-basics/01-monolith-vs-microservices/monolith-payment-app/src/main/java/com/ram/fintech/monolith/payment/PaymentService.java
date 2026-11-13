package com.ram.fintech.monolith.payment;

import com.ram.fintech.monolith.customer.CustomerDirectory;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {
    private final CustomerDirectory customerDirectory;

    public PaymentService(CustomerDirectory customerDirectory) {
        this.customerDirectory = customerDirectory;
    }

    public PaymentView findPayment(String paymentId) {
        String customerId = "CUST-1001";
        return new PaymentView(paymentId, customerId,
                customerDirectory.customerName(customerId), "COMPLETED", 1250.00);
    }
}
