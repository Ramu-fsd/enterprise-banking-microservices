# Solution Architect interview walkthrough

## 90-second overview

"I would decompose the banking platform around business capabilities and bounded contexts: Customer, Account, Payment, Risk, Ledger and Notification. The API Gateway handles edge routing and policies, while each domain service retains its own authorization and business rules. Each service owns its database.

For a payment, the channel submits an idempotent command. Payment Service validates the request and coordinates account and risk checks. It persists the payment state and an outbox record atomically. Events are published through Kafka. Ledger Service owns authoritative financial postings and records balanced entries in its local transaction. Payment Service consumes the ledger outcome and updates the workflow state. Notification is asynchronous and isolated from the financial posting path.

I would design explicit state transitions, idempotent consumers, bounded timeouts, circuit breakers, reconciliation, distributed tracing, audit and operational runbooks. The deployment platform would provide multi-zone orchestration, CI/CD, secrets management and autoscaling. NFR values such as TPS, p99 latency, availability, RPO and RTO would be derived from business requirements and validated through load and failure testing."

## Questions to expect

1. Why is Ledger separate from Payment?
2. How do you prevent duplicate debit?
3. What happens if Kafka is down after the payment database commit?
4. How do you guarantee balanced debit and credit entries?
5. How do you handle a timeout when the ledger may have committed?
6. How do you handle risk-service outage?
7. How do you secure service-to-service communication?
8. How do you calculate TPS and size Kafka partitions?
9. How do you trace a payment across services?
10. What is your DR strategy and how do you test RPO/RTO?

## Strong architect habits

- State assumptions before drawing the architecture.
- Separate business invariants from technology choices.
- Explain alternatives and trade-offs.
- Identify ownership boundaries and failure domains.
- Quantify NFRs and explain how to validate them.
- Explain operational recovery, not only the happy path.
