# Exercises — Replication, ISR and Fault Tolerance

For each exercise, document the failure scenario, expected Kafka behavior, and operational response.

1. A topic has replication factor 3. Explain leader and follower responsibilities.
2. Explain the difference between replication factor and ISR.
3. A producer uses `acks=all` and the topic has `min.insync.replicas=2`. What happens if ISR drops to one replica?
4. Explain why `acks=all` does not mean every configured replica must acknowledge.
5. Compare clean and unclean leader election for a payment topic.
6. Describe the recovery sequence after a partition leader broker fails.
7. List likely causes of ISR shrink and the metrics you would inspect.
8. Explain why replication does not replace backups or disaster recovery.
9. Define an availability-versus-durability decision for payment events.
