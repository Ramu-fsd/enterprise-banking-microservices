package com.ram.fintech.redisstreams;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.redis.connection.stream.*;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.StreamOperations;
import org.springframework.stereotype.Service;

@Service
public class PaymentStreamService {
    public static final String STREAM_KEY = "payments:events";
    public static final String GROUP = "payment-processors";
    private static final String CONSUMER = "consumer-1";

    private final StringRedisTemplate redis;
    private final PaymentEventHandler handler;

    public PaymentStreamService(StringRedisTemplate redis, PaymentEventHandler handler) {
        this.redis = redis;
        this.handler = handler;
    }

    public String publish(PaymentEvent event) {
        Map<String, String> body = new LinkedHashMap<>();
        body.put("paymentId", event.paymentId());
        body.put("customerId", event.customerId());
        body.put("amount", event.amount().toPlainString());
        body.put("currency", event.currency());
        body.put("status", event.status());
        RecordId id = redis.opsForStream().add(STREAM_KEY, body);
        return id == null ? null : id.getValue();
    }

    public void createGroupIfMissing() {
        try {
            redis.opsForStream().createGroup(STREAM_KEY, ReadOffset.from("0-0"), GROUP);
        } catch (Exception ex) {
            // BUSYGROUP means the group already exists. Re-throw other failures.
            if (ex.getMessage() == null || !ex.getMessage().contains("BUSYGROUP")) {
                throw ex;
            }
        }
    }

    public int consumeNew(int count) {
        createGroupIfMissing();
        List<MapRecord<String, Object, Object>> records = redis.opsForStream().read(
                Consumer.from(GROUP, CONSUMER),
                StreamReadOptions.empty().count(count).block(Duration.ofMillis(500)),
                StreamOffset.create(STREAM_KEY, ReadOffset.lastConsumed()));
        if (records == null || records.isEmpty()) return 0;

        int processed = 0;
        for (MapRecord<String, Object, Object> record : records) {
            Map<String, String> values = stringify(record.getValue());
            handler.handle(toEvent(values));
            redis.opsForStream().acknowledge(STREAM_KEY, GROUP, record.getId());
            processed++;
        }
        return processed;
    }

    public Long pendingCount() {
        PendingMessagesSummary summary = redis.opsForStream().pending(STREAM_KEY, GROUP);
        return summary == null ? 0L : summary.getTotalPendingMessages();
    }

    public Long streamLength() {
        return redis.opsForStream().size(STREAM_KEY);
    }

    private static Map<String, String> stringify(Map<Object, Object> input) {
        Map<String, String> result = new LinkedHashMap<>();
        input.forEach((key, value) -> result.put(String.valueOf(key), String.valueOf(value)));
        return result;
    }

    private static PaymentEvent toEvent(Map<String, String> values) {
        return new PaymentEvent(values.get("paymentId"), values.get("customerId"),
                new BigDecimal(values.get("amount")), values.get("currency"), values.get("status"));
    }
}
