package com.ram.fintech.distributedcache;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class CustomerEventPublisher {
    public static final String TOPIC = "customer-profile-events";

    private final KafkaTemplate<String, CustomerProfileChangedEvent> kafkaTemplate;

    public CustomerEventPublisher(
            KafkaTemplate<String, CustomerProfileChangedEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(CustomerProfileChangedEvent event) {
        kafkaTemplate.send(TOPIC, event.customerId(), event);
    }
}
