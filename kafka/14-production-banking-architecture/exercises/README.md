# Exercises — Production banking architecture with Kafka

## Exercise 1: End-to-end HLD
Draw a payment platform with API Gateway, Payment Service, database, outbox relay, Kafka, Fraud Service, Orchestrator, Ledger Service, Notification and Analytics. Mark synchronous and asynchronous calls.

## Exercise 2: Topic and key design
For each topic, define:
- Event owner and schema owner.
- Key and ordering requirement.
- Partition count assumptions.
- Retention and cleanup policy.
- Producer and consumer groups.
Explain why payment events and ledger events may need different keys.

## Exercise 3: Dual-write failure
A payment database commit succeeds but Kafka publish fails.
Design the outbox recovery flow. Explain how duplicate relay publication is handled by consumers.

## Exercise 4: Duplicate ledger posting
A ledger consumer applies a posting but crashes before committing the Kafka offset.
Design an inbox/idempotency strategy that prevents a second ledger effect. Identify the database transaction and unique key.

## Exercise 5: Retry and ordering
Payment event N fails transiently while event N+1 for the same payment arrives.
Design retry behavior that preserves required ordering. Discuss the trade-off between availability and head-of-line blocking.

## Exercise 6: Capacity planning
Estimate storage using:
`events/sec × average bytes/event × retention seconds`.
Then include replication, compression, indexes, segment overhead and growth headroom. State the measured assumptions needed before sizing production.

## Exercise 7: Security review
Create a threat/control matrix for:
- Service authentication.
- TLS and certificate rotation.
- Topic and group ACLs.
- Schema Registry access.
- DLT access and replay.
- PII in event payloads, logs and metrics.

## Exercise 8: Disaster recovery
Define RPO/RTO assumptions, cluster recovery steps, topic/schema/ACL restoration, consumer offset recovery, replay and reconciliation. Explain how idempotency retention relates to replay horizon.

## Exercise 9: Architecture interview
Prepare a 10-minute explanation of the architecture. Include at least three trade-offs, two failure scenarios, operational SLIs/SLOs and the boundary of exactly-once guarantees.

Use synthetic data only. Do not use real customer records or live payment credentials.
