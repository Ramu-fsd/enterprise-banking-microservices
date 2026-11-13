# Reliability checklist for asynchronous messaging

- Give every event a stable event ID.
- Use a business key such as paymentId when per-payment partition ordering is required.
- Make consumer side effects idempotent.
- Define retry limits and dead-letter handling.
- Monitor consumer lag, processing latency and failures.
- Version event schemas and enforce compatibility.
- Use an outbox when database state and event publication must be coordinated.
- Avoid claiming end-to-end exactly-once business effects without defining transactional boundaries and deduplication.
- Secure broker access and protect sensitive data in event payloads.
- Define retention, replay and data governance requirements.
