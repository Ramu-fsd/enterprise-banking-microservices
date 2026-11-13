# ADR-003: Payment Idempotency and Retry Ownership

- **Status:** Proposed
- **Decision:** Gateway does not blindly retry payment writes. Payment Service owns durable idempotency and transactional outbox behavior.
- **Context:** Network timeouts can occur after a payment has committed but before the client receives the response.
- **Consequences:** Safe client retries can return the original result; storage and retention policy for idempotency keys must be designed.
- **Revisit when:** Payment protocol or business guarantees change.
