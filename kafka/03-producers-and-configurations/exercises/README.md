# Exercises — Producers and Producer Configurations

For each exercise, state the business requirement, configuration choice, trade-off, and failure behavior.

1. Explain the internal stages from `send()` to broker acknowledgement.
2. Compare `acks=0`, `acks=1`, and `acks=all` for a payment event.
3. Explain what producer idempotence does and does not guarantee.
4. Tune `linger.ms`, `batch.size`, and compression for a high-volume event stream.
5. Explain the difference between `request.timeout.ms` and `delivery.timeout.ms`.
6. Describe producer behavior when its buffer is exhausted.
7. Design a database-to-Kafka publication flow that avoids losing a committed payment event.
8. Explain why consumer-side idempotency is still needed even with an idempotent producer.
