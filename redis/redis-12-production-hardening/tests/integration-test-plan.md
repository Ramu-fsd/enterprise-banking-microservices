# Integration Test Plan

Use PostgreSQL Testcontainers rather than H2 for PostgreSQL locking, SQL, constraints and transaction behavior.

1. Flyway applies all migrations to an empty PostgreSQL instance.
2. Successful transfer updates both balances atomically.
3. Insufficient funds changes neither balance and creates no outbox event.
4. Same idempotency key + same canonical request returns the original result.
5. Same key + different request hash returns HTTP 409.
6. Concurrent duplicate requests create exactly one transfer.
7. Concurrent transfers never overdraw a source account.
8. Concurrent outbox workers claim disjoint rows.
9. An expired worker cannot acknowledge another worker's claim.
10. Kafka publish retry does not lose the outbox row.
11. Duplicate event ID does not repeat consumer side effects.
12. Invalid issuer, expired token, wrong audience and missing scope are rejected.
13. Redis outage follows the documented fallback policy.
14. Health and metrics endpoints expose only approved information.

```powershell
mvn -Dtest=PostgresContainerTestPattern test
```

Docker must be running. The supplied test is a context-start pattern, not a complete business integration suite.
