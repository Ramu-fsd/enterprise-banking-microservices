package com.ram.fintech.eventual;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentProjectionConsumer {
    private final JdbcTemplate jdbc;
    private final ObjectMapper mapper;

    public PaymentProjectionConsumer(JdbcTemplate jdbc, ObjectMapper mapper) {
        this.jdbc = jdbc;
        this.mapper = mapper;
    }

    @KafkaListener(topics = "${app.kafka.payment-topic}", groupId = "payment-history-projection")
    public void project(String payload) throws Exception {
        PaymentEvent event = mapper.readValue(payload, PaymentEvent.class);
        jdbc.update("""
                INSERT INTO payment_history_view(payment_id, from_account, to_account, amount,
                                                 status, event_id, event_time, projected_at)
                VALUES (?, ?, ?, ?, 'ACCEPTED', ?, ?, CURRENT_TIMESTAMP)
                ON CONFLICT (payment_id) DO UPDATE SET
                    from_account = EXCLUDED.from_account,
                    to_account = EXCLUDED.to_account,
                    amount = EXCLUDED.amount,
                    status = EXCLUDED.status,
                    event_id = EXCLUDED.event_id,
                    event_time = EXCLUDED.event_time,
                    projected_at = CURRENT_TIMESTAMP
                WHERE payment_history_view.event_time <= EXCLUDED.event_time
                """, event.paymentId(), event.fromAccount(), event.toAccount(), event.amount(),
                event.eventId(), event.occurredAt());
    }

    public record PaymentEvent(String eventId, String paymentId, String fromAccount,
                               String toAccount, java.math.BigDecimal amount,
                               java.time.Instant occurredAt) {}
}
