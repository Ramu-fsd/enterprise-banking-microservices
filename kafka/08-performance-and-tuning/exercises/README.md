# Exercises — Kafka Performance and Tuning

For each exercise, show assumptions, calculation, metric evidence, and trade-offs.

1. Calculate peak ingress for 25,000 events/sec at 2 KB per event.
2. Estimate seven-day raw storage using a stated average event rate; distinguish average from peak.
3. Explain how replication factor 3 affects storage and network.
4. Propose a benchmark to compare `linger.ms` and `batch.size`.
5. Consumer lag increases on only one partition. Identify likely causes.
6. All consumers are behind. Explain how to separate consumer processing bottlenecks from broker fetch bottlenecks.
7. Explain why increasing consumer count beyond partition count does not provide more active partition parallelism in one group.
8. Create a dashboard list for producer, broker, replication, and consumer health.
9. Describe a failure-aware load test for a payment-event platform.
