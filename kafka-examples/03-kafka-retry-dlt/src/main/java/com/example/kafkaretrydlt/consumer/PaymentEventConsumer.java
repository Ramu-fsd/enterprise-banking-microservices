package com.example.kafkaretrydlt.consumer;

import com.example.kafkaretrydlt.exception.InvalidPaymentEventException;
import com.example.kafkaretrydlt.exception.TransientPaymentProcessingException;
import com.example.kafkaretrydlt.model.PaymentEvent;
import com.example.kafkaretrydlt.model.PaymentEvent.FailureMode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class PaymentEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(PaymentEventConsumer.class);
    private final ConcurrentHashMap<String, AtomicInteger> transientAttempts = new ConcurrentHashMap<>();

    @RetryableTopic(
            attempts = "4",
            backoff = @Backoff(delay = 1000, multiplier = 2.0, maxDelay = 10000),
            include = TransientPaymentProcessingException.class,
            exclude = InvalidPaymentEventException.class,
            dltTopicSuffix = "-dlt")
    @KafkaListener(
            topics = "${app.kafka.payment-topic}",
            groupId = "${spring.kafka.consumer.group-id}")
    public void consume(PaymentEvent event) {
        log.info("Received paymentId={}, failureMode={}", event.paymentId(), event.failureMode());

        if (event.failureMode() == FailureMode.PERMANENT) {
            throw new InvalidPaymentEventException(
                    "Permanent validation/business rejection for " + event.paymentId());
        }

        if (event.failureMode() == FailureMode.ALWAYS_FAIL) {
            throw new TransientPaymentProcessingException(
                    "Simulated dependency outage for " + event.paymentId());
        }

        if (event.failureMode() == FailureMode.TRANSIENT_THEN_SUCCESS) {
            int attempt = transientAttempts
                    .computeIfAbsent(event.paymentId(), ignored -> new AtomicInteger())
                    .incrementAndGet();

            if (attempt < 3) {
                throw new TransientPaymentProcessingException(
                        "Temporary downstream failure; processing attempt " + attempt);
            }
            transientAttempts.remove(event.paymentId());
        }

        log.info("PAYMENT PROCESSED successfully: paymentId={}, amount={} {}",
                event.paymentId(), event.amount(), event.currency());
    }

    @DltHandler
    public void handleDlt(PaymentEvent event) {
        log.error("PAYMENT SENT TO DLT: paymentId={}, failureMode={}",
                event.paymentId(), event.failureMode());
        // Production systems should persist the failure, alert/monitor it,
        // and provide a controlled replay or remediation workflow.
    }
}
