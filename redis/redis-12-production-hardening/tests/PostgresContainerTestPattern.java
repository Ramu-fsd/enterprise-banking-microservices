package com.ram.fintech.platform;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/** Adapt this pattern in the Section 11 project; add real repository/service assertions. */
@Testcontainers
@SpringBootTest
class PostgresContainerTestPattern {
    @Container
    static final PostgreSQLContainer<?> POSTGRES =
        new PostgreSQLContainer<>(\"postgres:16-alpine\")
            .withDatabaseName(\"fintech_test\")
            .withUsername(\"test\")
            .withPassword(\"test\");

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add(\"spring.datasource.url\", POSTGRES::getJdbcUrl);
        registry.add(\"spring.datasource.username\", POSTGRES::getUsername);
        registry.add(\"spring.datasource.password\", POSTGRES::getPassword);
        registry.add(\"spring.datasource.driver-class-name\", POSTGRES::getDriverClassName);
        registry.add(\"spring.jpa.hibernate.ddl-auto\", () -> \"validate\");
    }

    @Test
    void applicationContextStartsAgainstRealPostgres() {
        // Replace with Flyway, repository, transfer and locking assertions.
    }
}
