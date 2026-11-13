package com.ram.fintech.boundary.payment;

import org.springframework.stereotype.Service;

@Service
public class PaymentQueryService {
    public PaymentView find(String paymentId) {
        if (!"PAY-4001".equals(paymentId)) {
            throw new PaymentNotFoundException(paymentId);
        }
        return new PaymentView(paymentId, "ACC-4001", "SETTLED", 4200.00, "INR");
    }
}
