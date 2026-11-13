package com.ram.fintech.redispubsub;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicLong;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentStatusSubscriber implements MessageListener {
    private final ObjectMapper objectMapper;
    private final AtomicLong receivedCount = new AtomicLong();

    public PaymentStatusSubscriber(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        String payload = new String(message.getBody(), StandardCharsets.UTF_8);
        try {
            PaymentStatusEvent event = objectMapper.readValue(payload, PaymentStatusEvent.class);
            receivedCount.incrementAndGet();
            System.out.printf("Received payment status: eventId=%s, paymentId=%s, status=%s%n",
                    event.eventId(), event.paymentId(), event.status());
        } catch (Exception ex) {
            System.err.println("Ignoring malformed payment status message: " + ex.getMessage());
        }
    }

    public long receivedCount() {
        return receivedCount.get();
    }
}
