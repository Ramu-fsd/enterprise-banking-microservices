package com.ram.fintech.redisstreams;

import org.springframework.stereotype.Component;

@Component
public class PaymentEventHandler {
    public void handle(PaymentEvent event) {
        // Replace with an idempotent business handler. Acknowledge only after durable success.
        System.out.printf("Processed payment event: paymentId=%s, status=%s%n",
                event.paymentId(), event.status());
    }
}
