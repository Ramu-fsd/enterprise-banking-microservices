# Microservices characteristics

## 1. Independent deployability

A service can be built, tested, released and rolled back without requiring every other service to be released at the same time. This depends on compatible contracts, automated delivery and clear ownership; separate processes alone do not guarantee safe independent releases.

## 2. Loose coupling and explicit contracts

Services communicate through versioned, documented APIs or events. A consumer should not import another service's implementation classes or query its private tables.

## 3. High cohesion and business capability alignment

A service groups behavior and data that change together around a business capability. In this example, customer profile operations belong to Customer Service, while payment orchestration belongs to Payment Service.

## 4. Data ownership

A service is authoritative for its data. Other services use its contract rather than directly reading or writing its private tables. The sample uses in-memory maps only to keep the example small.

## 5. Configuration autonomy

Environment-specific values such as downstream URLs are externalized. The same artifact can be deployed to different environments with different configuration.

## 6. Fault isolation

A failure in one service should be contained where possible. A synchronous caller still experiences downstream failures unless timeouts, circuit breakers, fallbacks, queues or other resilience controls are designed. This module intentionally exposes that dependency; resilience patterns come later.

## 7. Independent scalability

Scale a service according to its own workload and resource profile. A production deployment needs a load balancer/orchestrator, health checks, capacity limits and meaningful metrics. Merely changing a port does not create scalable production architecture.

## 8. Observability

Each service emits its own logs and exposes health information. Cross-service tracing, metrics and correlation IDs are needed to diagnose complete distributed request flows; those are later topics.

## 9. Technology autonomy

A service team may choose technologies that fit its needs, within organizational standards and operational constraints. Different languages or databases are options, not mandatory characteristics.

## 10. Automation and team ownership

Repeatable CI/CD, automated tests, infrastructure provisioning, security controls and operational ownership make independent services manageable.

## Senior-level design reminder

Microservices trade local simplicity for distributed-system flexibility. Evaluate the business benefit against network latency, partial failure, data consistency, platform complexity and team operating maturity.
