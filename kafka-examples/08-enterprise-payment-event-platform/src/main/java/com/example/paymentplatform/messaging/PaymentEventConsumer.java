package com.example.paymentplatform.messaging;

import com.example.paymentplatform.event.PaymentEvent;
import com.example.paymentplatform.service.PaymentPostingService;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.DltStrategy;
import org.springframework.retry.annotation.Backoff;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class PaymentEventConsumer {
    private static final Logger log = LoggerFactory.getLogger(PaymentEventConsumer.class);
    private final PaymentPostingService postingService;

    public PaymentEventConsumer(PaymentPostingService postingService) {
        this.postingService = postingService;
    }

    @RetryableTopic(
        attempts = "4",
        backoff = @Backoff(delay = 1000, multiplier = 2.0, maxDelay = 10000),
        dltStrategy = DltStrategy.FAIL_ON_ERROR,
        exclude = { IllegalArgumentException.class }
    )
    @KafkaListener(topics = "payment-events", groupId = "payment-posting-service")
    public void consume(PaymentEvent event) {
        if (event.amount() == null || event.amount().signum() <= 0) {
            throw new IllegalArgumentException("Payment amount must be positive");
        }
        postingService.post(event);
        log.info("Payment event processed: {}", event.eventId());
    }

    @DltHandler
    public void onDlt(PaymentEvent event) {
        log.error("Payment event moved to DLT. eventId={}, paymentId={}", event.eventId(), event.paymentId());
    }
}
