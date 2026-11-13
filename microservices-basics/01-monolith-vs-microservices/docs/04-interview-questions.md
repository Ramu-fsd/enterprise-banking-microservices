# Interview questions — senior Java / solution architect

## 1. What is the difference between a monolith and microservices?

A monolith is delivered as one deployable application. Microservices are independently deployable business-capability services communicating through explicit contracts. The key difference is not code size; it is deployment, ownership, data and runtime boundaries.

## 2. Is a monolith always bad?

No. A modular monolith can provide strong internal boundaries with simpler deployment, transactions, testing and operations. It is often a sensible starting point when domain boundaries or organizational needs are unclear.

## 3. What is a modular monolith?

A single deployable application divided into modules with explicit APIs and controlled dependencies. Modules should avoid reaching into one another's internals or bypassing ownership boundaries.

## 4. What are the main challenges of microservices?

Network latency and failure, distributed data consistency, service discovery, observability, security, contract evolution, deployment automation and operational complexity.

## 5. Should every microservice have its own database?

A service should own its data and prevent other services from directly accessing its tables. Physical database servers may be shared for operational reasons in some environments, but schemas, credentials and ownership must preserve isolation. Independent storage technology is not mandatory.

## 6. How do you decide service boundaries?

Start from business capabilities and domain boundaries. Identify cohesive data and behavior, ownership, change patterns, scaling needs and team responsibilities. Avoid splitting by technical layers such as controller, service and repository.

## 7. How do microservices handle distributed transactions?

Prefer local transactions plus patterns such as Saga and Transactional Outbox when a business workflow crosses service boundaries. Define compensating actions and idempotency. Do not assume one database transaction can span independent services safely.

## 8. When would you not recommend microservices?

For a small domain, a small team, low independent scaling needs, immature operations, or when service boundaries are not understood. The additional distributed-systems cost may exceed the benefit.

## 9. What changes when an in-process call becomes an HTTP call?

Network latency, serialization, authentication, timeouts, connection management, partial failures, retries, observability and contract compatibility become relevant.

## 10. How would you migrate a monolith?

Use an incremental strangler approach: establish boundaries, identify a cohesive capability, define its contract and data ownership, route selected traffic to the new service, observe behavior, and gradually retire the old implementation. Avoid a risky big-bang rewrite.
