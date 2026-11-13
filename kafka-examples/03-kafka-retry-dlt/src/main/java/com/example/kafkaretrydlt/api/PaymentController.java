package com.example.kafkaretrydlt.api;

import com.example.kafkaretrydlt.model.PaymentEvent;
import com.example.kafkaretrydlt.producer.PaymentEventProducer;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentEventProducer producer;

    public PaymentController(PaymentEventProducer producer) {
        this.producer = producer;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Map<String, String> submit(@Valid @RequestBody PaymentRequest request) {
        PaymentEvent event = new PaymentEvent(
                request.paymentId(),
                request.sourceAccount(),
                request.destinationAccount(),
                request.amount(),
                request.currency(),
                request.failureMode(),
                Instant.now());

        producer.publish(event);
        return Map.of(
                "message", "Payment event accepted for asynchronous processing",
                "paymentId", event.paymentId(),
                "topic", "payment-events-retry");
    }
}
