# Exercises — Delivery Semantics and Acknowledgements

For each exercise, identify the failure window and explain how the design recovers.

1. Draw at-most-once processing and identify where a record can be lost.
2. Draw at-least-once processing and identify where a duplicate can occur.
3. Explain the exact boundary of Kafka's transactional exactly-once capability.
4. Design a database inbox table to deduplicate a payment event by `eventId`.
5. Explain why the inbox insert and ledger update must share one database transaction.
6. Define transient/permanent error classification and a retry/DLT policy.
7. Explain how sending a failed event to a DLT can affect per-account ordering.
8. A database commit succeeds but offset commit fails. Describe the recovery path.
9. Define how long processed event IDs should be retained for safe replay.
