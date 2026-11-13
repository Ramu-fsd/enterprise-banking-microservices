package com.ram.fintech.eventual;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.time.Instant;

@RestController
@RequestMapping("/api/payment-history")
public class PaymentHistoryController {
    private final JdbcTemplate jdbc;
    public PaymentHistoryController(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @GetMapping("/{paymentId}")
    public PaymentHistory get(@PathVariable String paymentId) {
        return jdbc.query("""
                SELECT payment_id, from_account, to_account, amount, status, event_id,
                       event_time, projected_at
                FROM payment_history_view WHERE payment_id = ?
                """, rs -> {
            if (!rs.next()) throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Payment is not yet available in the query projection");
            return new PaymentHistory(rs.getString("payment_id"), rs.getString("from_account"),
                    rs.getString("to_account"), rs.getBigDecimal("amount"), rs.getString("status"),
                    rs.getString("event_id"), rs.getTimestamp("event_time").toInstant(),
                    rs.getTimestamp("projected_at").toInstant());
        }, paymentId);
    }

    public record PaymentHistory(String paymentId, String fromAccount, String toAccount,
                                 BigDecimal amount, String status, String eventId,
                                 Instant eventTime, Instant projectedAt) {}
}
