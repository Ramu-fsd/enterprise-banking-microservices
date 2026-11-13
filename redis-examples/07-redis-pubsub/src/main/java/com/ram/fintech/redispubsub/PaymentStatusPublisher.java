package com.ram.fintech.redispubsub;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class PaymentStatusPublisher {
    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;

    public PaymentStatusPublisher(StringRedisTemplate redis, ObjectMapper objectMapper) {
        this.redis = redis;
        this.objectMapper = objectMapper;
    }

    public void publish(PaymentStatusEvent event) {
        try {
            redis.convertAndSend(RedisPubSubConfig.PAYMENT_STATUS_CHANNEL, objectMapper.writeValueAsString(event));
        } catch (JsonProcessingException ex) {
            throw new IllegalArgumentException("Unable to serialize payment status event", ex);
        }
    }
}
