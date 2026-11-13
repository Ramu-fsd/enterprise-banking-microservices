# Enterprise Banking Microservices

A hands-on Java 21 and Spring Boot learning repository focused on designing, building, securing, integrating, and operating enterprise-grade microservices for banking and fintech platforms.

This repository brings together practical implementation modules and architecture-focused learning materials covering microservices fundamentals, API Gateway, centralized configuration, service discovery, distributed systems, Apache Kafka, Redis, and resilience patterns.

The examples use realistic banking and fintech scenarios such as customer management, account services, payments, fraud detection, transaction processing, notifications, and enterprise integrations.

## Author

**Ramu Boya**

- GitHub: https://github.com/ramu-fsd
- LinkedIn: https://www.linkedin.com/in/ramuboya

## Learning Objectives

By working through this repository, you will learn how to:

- Understand microservices architecture and domain decomposition.
- Design independently deployable Spring Boot services.
- Implement API Gateway routing and request filtering.
- Manage externalized and centralized application configuration.
- Register, discover, and communicate with service instances.
- Build asynchronous, event-driven integrations using Apache Kafka.
- Understand Kafka producers, consumers, partitions, offsets, and consumer groups.
- Use Redis for caching and other distributed application use cases.
- Handle distributed-system challenges such as partial failures, latency, and consistency.
- Apply timeouts, retries, circuit breakers, bulkheads, rate limiting, and graceful degradation.
- Secure APIs and service-to-service communication.
- Design observability, scalability, availability, and recovery capabilities.
- Explain production-oriented microservices architecture for enterprise banking systems.

## Technology Stack

| Technology | Usage |
|---|---|
| Java 21 | Primary programming language |
| Spring Boot | Microservices and REST API development |
| Spring Cloud | Distributed application patterns and integrations |
| Spring Cloud Gateway | API Gateway and request routing |
| Spring Cloud Config | Centralized configuration |
| Eureka / Service Discovery | Service registration and discovery, where used |
| Apache Kafka | Event-driven communication and messaging |
| Redis | Caching and distributed data access |
| Resilience4j | Resilience patterns |
| Spring Security | API and service security |
| Spring Boot Actuator | Health checks and application metrics |
| Micrometer | Application metrics |
| Prometheus and Grafana | Metrics collection and visualization, where used |
| Docker / Docker Compose | Local containerized infrastructure |
| Maven | Build and dependency management |
| Git | Version control |

> Individual modules may use different versions or only a subset of this stack. Always check the module-level README and `pom.xml` for the exact dependencies, versions, ports, and startup instructions.

## Repository Structure

```text
enterprise-banking-microservices/
├── README.md
│
├── api-gateway/
│
├── centralized-configuration/
│
├── distributed-systems/
│
├── kafka/
│
├── kafka-examples/
│
├── microservices-architecture/
│
├── microservices-basics/
│
├── redis/
│
├── redis-examples/
│
├── resilience-patterns/
│
└── service-discovery/
```

## Learning Roadmap

| Section | Folder | Focus |
|---|---|---|
| 01 | `microservices-basics/` | Microservices fundamentals, service boundaries, REST communication, and core implementation concepts |
| 02 | `microservices-architecture/` | Architecture styles, domain decomposition, service interactions, and enterprise design |
| 03 | `api-gateway/` | Centralized entry point, routing, filters, cross-cutting concerns, and gateway security |
| 04 | `centralized-configuration/` | Externalized configuration, configuration management, and environment-specific settings |
| 05 | `service-discovery/` | Service registration, discovery, load balancing, gateway integration, and service communication |
| 06 | `distributed-systems/` | Distributed-system fundamentals, communication challenges, consistency, coordination, and failure scenarios |
| 07 | `kafka/` | Apache Kafka concepts, architecture, producers, consumers, topics, partitions, and operational behavior |
| 08 | `kafka-examples/` | Hands-on Kafka and Spring Boot integration examples using business-domain scenarios |
| 09 | `redis/` | Redis fundamentals and application integration |
| 10 | `redis-examples/` | Practical Redis examples, including caching and other enterprise use cases |
| 11 | `resilience-patterns/` | Timeouts, retries, circuit breakers, bulkheads, rate limiting, fallbacks, and graceful degradation |

The recommended sequence is a learning guide rather than a strict dependency order. Some folders can be studied independently after the relevant prerequisites are understood.

## Prerequisites

Install the following tools before running the examples:

- JDK 21
- Maven 3.9+
- Git
- IntelliJ IDEA or another Java IDE
- Docker Desktop (for modules that use containers)
- PowerShell or a compatible terminal

Some modules may also require infrastructure such as Kafka, Redis, or a database. Refer to the relevant module README for its specific requirements.

Verify your local setup:

```powershell
java -version
mvn -version
git --version
docker --version
```

## How to Use This Repository

1. Start with `microservices-basics/` to understand the fundamentals.
2. Review `microservices-architecture/` to understand service boundaries and architecture decisions.
3. Explore API Gateway and centralized configuration.
4. Study service discovery and service-to-service communication.
5. Learn distributed-system concepts before moving into messaging and resilience.
6. Study Kafka and Redis concepts, then run the corresponding hands-on examples.
7. Complete the resilience-pattern modules.
8. Review the architecture and failure scenarios from an end-to-end banking perspective.

For each module:

1. Read its README and architecture notes.
2. Inspect the source code, configuration, and Maven dependencies.
3. Review the documented startup order and port assignments.
4. Build and test the application.
5. Run the documented success and failure scenarios.
6. Observe logs, health endpoints, and metrics where available.
7. Modify one configuration at a time and evaluate the effect.
8. Record the design trade-offs and explain why the implementation is appropriate.

Typical Maven commands, when supported by the module:

```powershell
mvn clean verify
mvn spring-boot:run
```

> Do not assume that every folder is a single runnable Spring Boot application. Some folders contain multiple applications, standalone examples, documentation, or infrastructure definitions. Follow the module-level instructions.

## Reference Banking Domain

The repository uses a simplified enterprise banking platform as a recurring reference domain.

Example business capabilities include:

- **Customer Service:** Customer profile and relationship information.
- **Account Service:** Account information and balance-related operations.
- **Payment Service:** Payment initiation and transaction processing.
- **Fraud Detection Service:** Risk evaluation and suspicious-activity checks.
- **Notification Service:** Customer notifications through supported channels.
- **API Gateway:** External API entry point and request routing.
- **Kafka:** Asynchronous events between business services.
- **Redis:** Low-latency access to suitable cached or transient data.
- **Configuration and Discovery:** Runtime configuration and service-instance lookup.
- **Resilience Components:** Protection against slow, unavailable, or overloaded dependencies.

A representative high-level interaction is:

```mermaid
flowchart TD
    Client[Mobile / Web Banking Client] --> Gateway[API Gateway]
    Gateway --> Customer[Customer Service]
    Gateway --> Account[Account Service]
    Gateway --> Payment[Payment Service]
    Payment --> Fraud[Fraud Detection Service]
    Payment --> Kafka[(Apache Kafka)]
    Kafka --> Notification[Notification Service]
    Customer --> Redis[(Redis Cache)]
    Account --> Redis
    Gateway -. Configuration .-> Config[Centralized Configuration]
    Gateway -. Discovery .-> Discovery[Service Discovery]
    Payment -. Resilience policies .-> Resilience[Resilience Patterns]
```

This is a conceptual learning view, not a mandatory deployment topology. Individual modules may use different service boundaries, communication patterns, infrastructure, or simplified flows.

## Important Architecture Considerations

### Service boundaries and ownership

- Design services around business capabilities and clear responsibilities.
- Avoid creating services solely to split classes or database tables.
- Define ownership of business data.
- Minimize unnecessary synchronous dependencies.
- Document API contracts and event schemas.
- Consider the operational cost of independently deployable services.

### Synchronous and asynchronous communication

- Use synchronous APIs when an immediate response is required.
- Use asynchronous messaging for decoupled workflows and event-driven processing.
- Define message contracts and compatibility expectations.
- Handle duplicate delivery and consumer retries.
- Consider ordering, partitioning, and idempotent processing.
- Avoid assuming that publishing an event automatically makes a multi-service business transaction atomic.

### Data consistency and transactions

- Define consistency requirements for each business operation.
- Understand the limits of local database transactions across service boundaries.
- Consider Saga and compensating-action approaches for multi-service workflows where appropriate.
- Use idempotency and deduplication for retryable business operations.
- Maintain auditability and reconciliation for financial workflows.
- Never treat a timeout as proof that a financial transaction failed; establish its authoritative status before retrying.

### Security

- Authenticate and authorize requests at appropriate system boundaries.
- Enforce authorization in backend services, not only at the gateway.
- Protect service-to-service communication.
- Store secrets and certificates securely.
- Define key and certificate rotation procedures.
- Avoid committing credentials, private keys, or sensitive environment configuration.

### Resilience and fault isolation

- Configure connection and response timeouts.
- Use bounded retries with appropriate backoff and jitter.
- Apply circuit breakers to protect unhealthy dependencies.
- Isolate critical resources with bulkheads.
- Use rate limiting to protect services from excessive traffic.
- Apply fallback and graceful degradation only where business semantics permit.
- Design explicit recovery and reconciliation behavior for critical banking operations.

### Observability and operations

Monitor customer-visible behavior as well as infrastructure health. Useful signals include:

- Request rate, throughput, and error rate.
- P50, P95, and P99 latency.
- Dependency availability and response times.
- Kafka consumer lag and processing failures.
- Redis latency, hit ratio, and connection health.
- JVM memory, garbage collection, and thread utilization.
- Database connection pool utilization.
- Circuit breaker state and rejected calls.
- Distributed traces and correlation identifiers.

Define service-level indicators (SLIs) and service-level objectives (SLOs) according to business criticality.

### Scalability and availability

- Identify bottlenecks using workload measurements.
- Scale stateless application instances where appropriate.
- Review database, cache, and messaging capacity.
- Define load-shedding and back-pressure behavior.
- Plan for instance, zone, and dependency failures.
- Define recovery objectives and validate disaster-recovery procedures.

## Testing Strategy

Testing should cover both individual services and interactions between services.

Recommended checks include:

- Unit tests for business logic.
- Integration tests for APIs, persistence, Kafka, and Redis.
- Contract tests for service APIs and event schemas.
- Tests for authentication and authorization.
- Tests for duplicate messages and idempotent processing.
- Tests for timeouts, retries, and downstream failures.
- Tests for circuit breaker transitions and bulkhead isolation.
- Load and stress tests for critical endpoints.
- Verification of health checks, metrics, and structured logs.
- Recovery tests after dependencies become available again.

For financial workflows, also validate transaction status consistency, audit trails, duplicate prevention, and reconciliation behavior.

## Production Architecture and NFRs

A production banking platform should define measurable requirements based on business needs and workload evidence.

| NFR | Architecture Considerations |
|---|---|
| Availability | Service availability targets, redundancy, and dependency management |
| Performance | Response-time objectives and latency budgets |
| Throughput | Expected TPS, peak traffic, and capacity |
| Scalability | Horizontal scaling and bottleneck management |
| Resilience | Failure isolation, retries, circuit breakers, and recovery |
| Security | Authentication, authorization, encryption, and secrets management |
| Data Consistency | Transaction boundaries, idempotency, and reconciliation |
| Observability | Logs, metrics, traces, alerts, and SLOs |
| Recoverability | Backup, restore, disaster recovery, and recovery objectives |
| Maintainability | Clear ownership, API contracts, automation, and documentation |

Set actual targets through business, architecture, security, and operations reviews; do not treat generic example values as production requirements.

## Suggested Interview Discussion Topics

Use this repository to prepare explanations for:

1. What are the advantages and trade-offs of microservices compared with a monolith?
2. How do you identify service boundaries in a banking domain?
3. What responsibilities belong in an API Gateway?
4. How does centralized configuration work across environments?
5. How does service registration and discovery work?
6. What is the difference between client-side and server-side load balancing?
7. What challenges arise in distributed transactions?
8. What is the Saga pattern, and when would you use it?
9. When would you choose synchronous REST versus asynchronous Kafka messaging?
10. How do Kafka partitions, consumer groups, offsets, and rebalancing work?
11. How do you handle duplicate Kafka message delivery?
12. How would you use Redis without compromising data correctness?
13. How do timeouts, retries, circuit breakers, and bulkheads work together?
14. How do you prevent cascading failures?
15. How would you secure service-to-service communication?
16. Which metrics would you monitor for a payment platform?
17. How would you define availability, latency, and throughput NFRs?
18. How would you deploy, scale, and operate banking microservices on a container platform?

## Git Workflow

Run these commands from the `enterprise-banking-microservices` repository root:

```powershell
git status
git add .
git commit -m "docs: add enterprise banking microservices overview"
git push origin main
```

If this folder is already part of a parent Git repository, use the existing repository and do not initialize another Git repository inside it.

## .gitignore Guidance

Maintain a root-level `.gitignore` where appropriate for the repository structure. Ensure generated and local-only files are excluded, including:

- Maven `target/` directories.
- IDE-specific workspace files.
- Logs and temporary files.
- Local environment files containing secrets.
- Generated certificates, private keys, and keystores.
- Local database, Kafka, Redis, and container data.
- Build and test output that should not be version-controlled.

Check nested modules for additional ignore requirements. Never commit production credentials or sensitive configuration.

## Learning Approach

Recommended progression:

1. Learn the microservices fundamentals and business-domain boundaries.
2. Study the overall architecture and API Gateway responsibilities.
3. Understand centralized configuration and service discovery.
4. Learn distributed-system communication and failure behavior.
5. Study Kafka and Redis fundamentals.
6. Run the practical Kafka and Redis examples.
7. Implement and test resilience patterns.
8. Review security, observability, scalability, and availability.
9. Connect the individual modules into an end-to-end banking architecture.
10. Practice explaining design decisions, failure scenarios, trade-offs, and NFRs as an architecture review.

The goal is not simply to make individual Spring Boot applications run. It is to understand how independently deployed services collaborate, how distributed failures affect business workflows, and how to design, secure, observe, and operate reliable enterprise-grade banking systems.

## License

This repository is licensed under the MIT License. See [LICENSE](LICENSE).
