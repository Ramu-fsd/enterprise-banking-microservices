package com.example.kafkaretrydlt.producer;

import com.example.kafkaretrydlt.model.PaymentEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class PaymentEventProducer {

    private final KafkaTemplate<String, PaymentEvent> kafkaTemplate;
    private final String topic;

    public PaymentEventProducer(
            KafkaTemplate<String, PaymentEvent> kafkaTemplate,
            @Value("${app.kafka.payment-topic}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public void publish(PaymentEvent event) {
        // paymentId is the key so events for the same payment retain partition ordering.
        kafkaTemplate.send(topic, event.paymentId(), event);
    }
}
