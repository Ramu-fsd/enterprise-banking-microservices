package com.example.paymentplatform.service;

import com.example.paymentplatform.domain.OutboxEvent;
import com.example.paymentplatform.repo.OutboxRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OutboxPublisher {
    private static final Logger log = LoggerFactory.getLogger(OutboxPublisher.class);
    private final OutboxRepository repository;
    private final KafkaTemplate<String, String> kafka;

    public OutboxPublisher(OutboxRepository repository, KafkaTemplate<String, String> kafka) {
        this.repository = repository; this.kafka = kafka;
    }

    @Scheduled(fixedDelayString = "${app.outbox.poll-interval-ms:1000}")
    public void publishPending() {
        for (OutboxEvent event : repository.findTop50ByPublishedFalseOrderByCreatedAtAsc()) {
            try {
                kafka.send(event.getTopic(), event.getAggregateId(), event.getPayload()).get();
                markPublished(event.getEventId());
            } catch (Exception ex) {
                log.warn("Outbox publish failed; eventId={} will be retried", event.getEventId(), ex);
            }
        }
    }

    @Transactional
    public void markPublished(String eventId) {
        repository.findById(eventId).ifPresent(event -> {
            event.markPublished();
            repository.save(event);
        });
    }
}
