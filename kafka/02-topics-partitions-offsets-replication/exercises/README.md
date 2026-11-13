# Exercises — Topics, Partitions, Offsets and Replication

For each exercise, write down the requirement, proposed design, trade-offs, and failure behavior.

1. A payment topic receives 30,000 events/second. List the information needed before choosing its partition count.
2. Design a key strategy that preserves ordering per bank account.
3. Explain why offsets are partition-scoped.
4. A consumer group has four consumers and two partitions. What is the likely assignment outcome?
5. A topic has replication factor 3 and ISR size 2. Explain the role of `acks=all` and `min.insync.replicas=2`.
6. One broker hosting partition leaders fails. Describe the expected recovery sequence.
7. Consumer lag is high only on one partition. Identify likely causes.
8. Explain why increasing a topic's partition count requires careful planning for keyed ordering.
