package com.ram.fintech.outbox;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import java.math.BigDecimal;
import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest
class PaymentServiceTest {
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("outboxdb").withUsername("outbox").withPassword("outbox");

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.kafka.listener.auto-startup", () -> "false");
    }

    @Autowired PaymentService paymentService;
    @Autowired JdbcTemplate jdbc;

    @Test
    void writesPaymentAndOutboxEvent() {
        PaymentService.PaymentResponse response = paymentService.create(
                new PaymentService.CreatePaymentRequest("PAY-TEST-OUTBOX",
                        "ACCT-1001", "ACCT-2001", new BigDecimal("42.50")));
        Integer payments = jdbc.queryForObject(
                "SELECT COUNT(*) FROM payments WHERE payment_id = ?", Integer.class, "PAY-TEST-OUTBOX");
        Integer events = jdbc.queryForObject(
                "SELECT COUNT(*) FROM outbox_events WHERE aggregate_id = ?", Integer.class, "PAY-TEST-OUTBOX");

        assertThat(response.status()).isEqualTo("ACCEPTED");
        assertThat(payments).isEqualTo(1);
        assertThat(events).isEqualTo(1);
    }
}
