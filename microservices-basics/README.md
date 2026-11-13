# Microservices Basics — Java 21 & Spring Boot

A hands-on learning repository covering microservices fundamentals, communication patterns, service boundaries, reliability, and banking architecture.

**Author:** Ramu Boya  
**GitHub:** https://github.com/ramu-fsd  
**LinkedIn:** https://www.linkedin.com/in/ramuboya

## Technology Stack

- Java 21
- Spring Boot 4.1.x
- Maven
- REST APIs and Spring RestClient
- Apache Kafka
- PostgreSQL and Docker Compose (where required)
- Mermaid architecture and sequence diagrams

> Version note: individual modules declare their own dependency versions. Check each module's `pom.xml` before building. These projects are learning examples, not production-ready banking systems.

## Learning Roadmap

### 01 — Microservices Basics

| Section | Topic | Main learning outcome |
|---|---|---|
| 01 | Monolithic vs Microservices | Compare deployment, scaling, coupling and operational trade-offs |
| 02 | Microservices Characteristics | Understand autonomy, cohesion, independent deployment and fault isolation |
| 03 | Service Decomposition | Discover business capabilities and bounded contexts |
| 04 | Service Communication | Understand REST, messaging and communication choices |
| 05 | Database per Service | Establish data ownership and cross-service consistency |
| 06 | Synchronous vs Asynchronous | Compare request-response and event-driven processing with REST and Kafka |
| 07 | Microservices Challenges | Explore partial failures, timeouts, consistency and observability |
| 08 | Microservices Design Principles | Apply SOLID, cohesion, coupling, contracts and independent deployability |
| 09 | Banking Microservices Example | Bring the concepts together in an end-to-end banking HLD |

## Repository Structure

```text
microservices-basics/
├── 01-monolithic-vs-microservices/
│   ├── docs/
│   ├── monolith-payment-app/
│   ├── customer-service/
│   └── payment-service/
├── 02-microservices-characteristics/
│   ├── docs/
│   ├── customer-service/
│   └── payment-service/
├── 03-service-decomposition/
│   ├── docs/
│   └── service-boundary-workshop/
├── 04-service-communication/
│   ├── docs/
│   ├── customer-service/
│   └── payment-service/
├── 05-database-per-service/
│   ├── docs/
│   ├── database/
│   ├── account-service/
│   ├── payment-service/
│   └── docker-compose.yml
├── 06-synchronous-vs-asynchronous/
│   ├── docs/
│   ├── payment-rest-service/
│   ├── payment-event-producer/
│   ├── notification-event-consumer/
│   └── docker-compose.yml
├── 07-microservices-challenges/
│   ├── docs/
│   ├── risk-service/
│   └── payment-api/
├── 08-microservices-design-principles/
│   ├── docs/
│   └── banking-design-workshop/
└── 09-banking-microservices-example/
    ├── docs/
    └── diagrams/
```

Folder names shown above represent the module layout. Keep each section's README and LICENSE alongside its project files.

## Prerequisites

- JDK 21
- Maven 3.9 or later
- Docker Desktop with Docker Compose for modules that use containers
- IntelliJ IDEA or another Java IDE
- Git

Verify your local tools:

```powershell
java -version
mvn -version
docker --version
docker compose version
git --version
```

## How to Work with the Modules

Each executable module has its own Maven project or projects. Open the relevant project directory and use:

```powershell
mvn clean verify
mvn spring-boot:run
```

For multi-service exercises, start dependencies first (for example, Docker databases or Kafka), then start each Spring Boot service in a separate terminal. Follow the individual section README for ports, environment variables, test commands and shutdown instructions.

## Architecture and Learning Approach

The examples use banking concepts such as customers, accounts, payments, risk, ledger and notifications. The emphasis is on:

- Business capability and bounded-context-based decomposition
- Clear service and data ownership
- API and event contracts
- Idempotency and duplicate handling
- Timeouts and resilience
- Eventual consistency, outbox and reconciliation concepts
- Observability, security and operational readiness
- High-level design and architecture trade-offs

## Important Learning Notes

- A microservice is not simply a class, table or CRUD endpoint deployed separately.
- Do not share another service's database tables; communicate through owned APIs or events.
- Use synchronous communication when an immediate decision is required.
- Use asynchronous messaging when downstream work can proceed independently.
- Kafka acknowledgement does not mean every consumer completed processing.
- Financial workflows require idempotency, auditability, explicit state transitions and reconciliation.
- The banking HLD is an architecture learning exercise. It is not a production implementation or a substitute for institution-specific security, regulatory and operational reviews.

## Suggested Git Workflow

Run these commands from the `microservices-basics` directory:

```powershell
git init
git add .
git status
git commit -m "docs: add microservices basics learning modules"
```

If this folder is already inside an existing Git repository, do not run `git init` again. Stage and commit from the intended repository root instead.

## License

The repository-level learning material is provided under the MIT License. Individual modules may include their own license files; review those files when reusing or redistributing a module.
