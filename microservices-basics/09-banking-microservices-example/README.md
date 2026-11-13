# 09 — Real-world Banking Microservices Architecture

**Author:** Ramu Boya  
[GitHub](https://github.com/ramu-fsd) · [LinkedIn](https://www.linkedin.com/in/ramuboya)

This capstone brings together the microservices concepts from Sections 1.1–1.8 into a banking architecture suitable for HLD discussions and Solution Architect interview preparation.

## Architecture scope

Business capabilities:
- Customer
- Account
- Payment
- Ledger
- Fraud / Risk
- Notification
- API Gateway
- Identity and Access Management

Platform capabilities:
- Service discovery and centralized configuration
- Synchronous REST and asynchronous Kafka events
- Database per service
- Observability and audit
- Resilience and security
- CI/CD and container orchestration

## Documents

- `docs/01-business-context-and-requirements.md`
- `docs/02-high-level-architecture.md`
- `docs/03-payment-flow.md`
- `docs/04-data-ownership-and-events.md`
- `docs/05-security-and-platform.md`
- `docs/06-nfrs-and-capacity-planning.md`
- `docs/07-failure-scenarios-and-recovery.md`
- `docs/08-interview-walkthrough.md`
- `diagrams/banking-microservices-hld.mmd`
- `diagrams/payment-sequence.mmd`
- `diagrams/deployment-view.mmd`

## Suggested study order

1. Read business requirements and identify the system boundary.
2. Walk through the HLD and explain every service responsibility.
3. Explain the payment flow and ledger invariants.
4. Explain database ownership and event contracts.
5. Cover identity, mTLS, secrets and audit.
6. Quantify NFRs and capacity assumptions.
7. Walk through failure scenarios and operational recovery.
8. Practice the interview narrative.

## Important architecture principles

- A payment's authoritative financial posting belongs to the Ledger capability.
- Payment orchestration must not directly modify another service's database.
- A service owns its data and exposes APIs/events as contracts.
- Use synchronous calls only where an immediate decision is required.
- Use asynchronous events for independently processed downstream work.
- Use idempotency, outbox, reconciliation and audit to protect financial workflows.
- Exact TPS, latency, availability, RPO and RTO values must come from business requirements and measured workload, not assumptions.

## License

MIT. See `LICENSE`.
