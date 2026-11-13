# Architecture and Data Flow

PostgreSQL stores accounts, transfers, and outbox events. A transfer transaction locks account rows in ascending ID order, validates available funds, updates both balances, inserts a transfer row, and records account-change outbox events.

The relay publishes pending events to Kafka and marks them published after broker acknowledgement. A crash after Kafka accepts an event but before the database update can cause a duplicate publication. Cache invalidation is repeatable, so the sample consumer is idempotent in effect.

Redis stores account-summary cache entries and rate-limit counters. Cache-miss locking reduces concurrent database reads but is not a financial consistency mechanism.

**Staleness:** invalidation is asynchronous. Account summary reads can briefly return stale values until Kafka delivery and consumption complete. Use a direct database read or stronger consistency strategy where the business operation requires current balances.
