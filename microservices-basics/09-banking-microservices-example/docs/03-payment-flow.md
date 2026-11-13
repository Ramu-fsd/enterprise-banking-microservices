# End-to-end payment flow

1. Customer submits a payment with an idempotency key.
2. Gateway authenticates the request and applies edge policies.
3. Payment Service validates the request shape and checks the idempotency key.
4. Account Service confirms account status and relevant account constraints.
5. Risk Service evaluates the payment according to synchronous business policy or returns a pending decision for asynchronous evaluation.
6. Payment Service persists the payment as `PENDING` and an outbox event in the same local database transaction.
7. Outbox publisher sends `PaymentInitiated` to Kafka.
8. Ledger Service consumes the event, validates posting rules and records balanced debit/credit entries atomically in its own database.
9. Ledger Service publishes `LedgerPosted` or a failure/exception event.
10. Payment Service consumes the result and advances the payment state.
11. Notification Service consumes the lifecycle event and sends the customer notification.
12. Reconciliation checks pending/stuck workflows and compares relevant records across systems.

## State model example

`RECEIVED -> VALIDATING -> PENDING_LEDGER -> POSTED -> COMPLETED`

Exception paths may include:

`REJECTED`, `RISK_REVIEW`, `FAILED`, `COMPENSATION_PENDING`, `REVERSED`

State transitions must be explicit, validated and auditable. Do not use a generic `SUCCESS` state to hide whether a payment was merely accepted, posted to the ledger or fully completed.
