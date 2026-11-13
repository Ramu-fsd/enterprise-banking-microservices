# Interview questions — database per service

## 1. What does database per service mean?

Each service is authoritative for its own data and exposes access through APIs or events. Other services do not directly query or modify its private tables.

## 2. Must every service have a separate database server?

No. Separate databases or schemas on a shared server can be used if access controls and ownership are enforced. Separate infrastructure is a stronger isolation option with additional operational cost.

## 3. How do you perform joins across services?

Do not perform direct SQL joins across service-owned databases. Use API composition for request-time aggregation, event-driven projections/read models, or an analytical data platform depending on latency and consistency needs.

## 4. How do you maintain consistency across services?

Use local transactions within each service and explicit cross-service workflows. Common patterns include Saga, Transactional Outbox, idempotent consumers, retries with care and reconciliation.

## 5. Why is a shared database risky?

It creates schema and deployment coupling, weakens ownership, permits bypassing business rules and makes independent evolution difficult.

## 6. Can two services use the same database technology?

Yes. Database-per-service is about data ownership and isolation, not forcing different vendors. Services may choose different technologies when justified.

## 7. What happens if Account Service is unavailable during payment initiation?

The synchronous validation cannot complete. The payment operation should fail safely or enter a deliberately designed pending workflow. Do not silently accept a payment without required checks. Apply bounded timeouts and resilience controls.

## 8. Is a read replica owned by another service acceptable?

A consumer-owned projection populated through published events can be valid. Direct access to another service's private database replica still creates coupling unless it is an explicitly governed data product/contract.
