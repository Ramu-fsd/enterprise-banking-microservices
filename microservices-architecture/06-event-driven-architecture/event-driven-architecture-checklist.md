# Event-Driven Architecture - Design and Production Checklist

Use this checklist during architecture reviews and implementation readiness reviews.

## Business fit
- [ ] The business workflow benefits from asynchronous processing or fan-out.
- [ ] Interactions requiring an immediate decision remain synchronous where appropriate.
- [ ] The business meaning of each event is explicit.
- [ ] Accepted, authorized, posted, settled, and reversed states are not conflated.

## Ownership and contracts
- [ ] Every topic/stream has an owning team.
- [ ] Every integration event has a documented producer and consumer inventory.
- [ ] Internal domain events are not exposed accidentally.
- [ ] Event names describe immutable facts in past tense.
- [ ] Envelope fields include event ID, type/version, occurrence time, producer, aggregate ID, correlation ID, and causation ID where applicable.
- [ ] Payload fields are minimal and documented.
- [ ] Schema compatibility is checked in CI.
- [ ] Breaking changes have a migration and deprecation plan.

## Ordering and throughput
- [ ] Ordering requirements identify the aggregate boundary.
- [ ] Partition key supports the required ordering.
- [ ] Hot-key and hot-partition risks are understood.
- [ ] Throughput and partition capacity are sized for peak load.
- [ ] Consumers do not assume global ordering.

## Reliability
- [ ] Publication is reliable (for example, transactional outbox where appropriate).
- [ ] Consumers are idempotent.
- [ ] Deduplication state and business updates have a safe transaction boundary.
- [ ] Offset/acknowledgement occurs only after durable processing.
- [ ] Retry policy is bounded and uses backoff.
- [ ] Poison messages are routed to a monitored DLT.
- [ ] Replay and redrive procedures are tested.
- [ ] Retention supports outage recovery and business requirements.

## Security and privacy
- [ ] Producer/consumer authentication and topic-level authorization are configured.
- [ ] Transport and storage encryption are enabled as required.
- [ ] PII and financial data are minimized, tokenized, or referenced.
- [ ] Retention, deletion, residency, and audit obligations are addressed.
- [ ] Logs and traces redact sensitive payload fields.

## Operations and NFRs
- [ ] Publish-to-consume latency and p95/p99 processing time are measured.
- [ ] Consumer lag and oldest-event age are monitored.
- [ ] DLT volume, retries, failures, and replay outcomes are alerted.
- [ ] Business-level freshness SLOs are defined.
- [ ] Runbooks identify owners and recovery steps.
- [ ] Capacity and recovery tests include peak traffic and consumer outages.

## Architecture governance
- [ ] ADR records why events were selected over alternatives.
- [ ] Choreography versus orchestration is an explicit decision.
- [ ] Topic naming, schema ownership, and consumer onboarding are governed.
- [ ] New consumers cannot silently introduce breaking dependencies.
