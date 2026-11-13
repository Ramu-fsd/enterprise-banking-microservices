package com.ram.fintech.eventual;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/projections")
public class ProjectionAdminController {
    private final JdbcTemplate jdbc;
    public ProjectionAdminController(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @GetMapping("/status")
    public Map<String, Object> status() {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM payment_history_view", Integer.class);
        Instant latest = jdbc.query("""
                SELECT MAX(projected_at) AS latest FROM payment_history_view
                """, rs -> rs.next() && rs.getTimestamp("latest") != null
                ? rs.getTimestamp("latest").toInstant() : null);
        return Map.of("projection", "payment-history", "records", count == null ? 0 : count,
                "latestProjectedAt", latest == null ? "NOT_YET_PROJECTED" : latest.toString());
    }

    @PostMapping("/rebuild")
    public Map<String, Object> rebuild() {
        // Demo rebuild from authoritative current-state table, not immutable event replay.
        return Map.of("status", "REBUILD_NOT_SUPPORTED_BY_THIS_STARTER",
                "reason", "Use retained event history and versioned projection tables for a safe production rebuild");
    }
}
