# Exercises — Consumers, Consumer Groups and Rebalancing

For each exercise, explain the business requirement, design choice, trade-off, and failure behavior.

1. A topic has 8 partitions and a consumer group has 3 consumers. Explain the maximum active consumer parallelism and a possible assignment.
2. Explain how another consumer group can independently read the same topic.
3. Compare auto commit with manual commit for a payment-fraud consumer.
4. Describe the failure window if the database write succeeds but offset commit fails.
5. Explain why `auto.offset.reset=earliest` does not rewind an existing committed offset.
6. Explain how `max.poll.interval.ms` differs from `session.timeout.ms`.
7. List common rebalance triggers and propose ways to reduce avoidable rebalances.
8. Design idempotent processing for a payment event using `eventId`.
9. Explain why handing records to worker threads can break ordering if not carefully designed.
