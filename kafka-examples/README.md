# Kafka Hands-on Projects – Enterprise Banking & Fintech

A practical Kafka learning and implementation portfolio built around Java 21, Spring Boot, Apache Kafka, PostgreSQL, and event-driven microservices.

The repository progresses from foundational producer/consumer applications to reliability patterns and an enterprise payment-event platform. Examples use banking and fintech scenarios such as payment processing, ledger posting, fraud detection, schema evolution, and event recovery.

## Project roadmap

| # | Project | Main concepts |
|---|---|---|
| 01 | [Spring Boot Kafka Producer & Consumer](01-spring-boot-kafka-producer-consumer/) | KafkaTemplate, `@KafkaListener`, topics, partitions, message keys, JSON events |
| 02 | [Kafka Avro & Schema Registry](02-kafka-avro-schema-registry/) | Avro, Schema Registry, schema compatibility, schema evolution |
| 03 | [Kafka Retry & DLT](03-kafka-retry-dlt/) | Retry topics, backoff, transient/permanent failures, dead-letter handling |
| 04 | [Kafka Transactions](04-kafka-transactions/) | Transactional producer, atomic multi-topic writes, `read_committed` |
| 05 | [Kafka Outbox Pattern](05-kafka-outbox-pattern/) | Database transaction + outbox, reliable event publication, polling |
| 06 | [Kafka Idempotent Consumer](06-kafka-idempotent-consumer/) | Inbox pattern, duplicate detection, database uniqueness, safe ledger posting |
| 07 | [Kafka Streams Fraud Detection](07-kafka-streams-fraud-detection/) | Stream processing, filtering, tumbling windows, velocity-based alerts |
| 08 | [Enterprise Payment Event Platform](08-enterprise-payment-event-platform/) | End-to-end payment flow, outbox, retries/DLT, idempotent posting, PostgreSQL ledger |

## Technology stack

- Java 21
- Spring Boot 3.x and Spring for Apache Kafka
- Apache Kafka 3.9.x (KRaft-based local environments)
- PostgreSQL 16 where required
- Confluent Schema Registry and Avro in Project 02
- Kafka Streams in Project 07
- Docker Compose
- Maven

> Each project is self-contained and has its own `pom.xml`, README, and local infrastructure configuration where applicable. Check the project README for its exact dependency versions, commands, endpoints, and limitations.

## Repository structure

```text
kafka-examples/
├── .gitignore
├── README.md
├── 01-spring-boot-kafka-producer-consumer/
├── 02-kafka-avro-schema-registry/
├── 03-kafka-retry-dlt/
├── 04-kafka-transactions/
├── 05-kafka-outbox-pattern/
├── 06-kafka-idempotent-consumer/
├── 07-kafka-streams-fraud-detection/
└── 08-enterprise-payment-event-platform/
```

## Prerequisites

Install the following tools on your development machine:

1. JDK 21
2. Apache Maven 3.9+
3. Docker Desktop with Docker Compose
4. Git
5. IntelliJ IDEA or another Java IDE
6. PowerShell on Windows (commands in project READMEs use PowerShell syntax)

Verify your environment:

```powershell
java -version
mvn -version
docker --version
docker compose version
git --version
```

## How to run a project

Run projects independently. Do not start multiple projects together if they use the same local ports or Docker container names.

Example for Project 01:

```powershell
cd .\01-spring-boot-kafka-producer-consumer

docker compose up -d
mvn clean test
mvn spring-boot:run
```

Follow that project's README for API requests, Kafka inspection, and cleanup. Stop its infrastructure when finished:

```powershell
docker compose down
```

For a clean reset of local demo data, use `docker compose down -v` only when you are comfortable deleting that project's Docker volumes.

## Learning outcomes

By completing the projects, you will practice:

- Designing topics, partitions, message keys, and consumer groups.
- Building producers and consumers with Spring Kafka.
- Understanding ordering, offsets, acknowledgements, delivery semantics, and consumer recovery.
- Managing Avro schemas and compatibility with Schema Registry.
- Implementing retries and dead-letter topics.
- Understanding Kafka producer transactions and their boundaries.
- Applying the Transactional Outbox and Inbox/Idempotent Consumer patterns.
- Building event-driven payment and ledger workflows.
- Using Kafka Streams for real-time transaction screening examples.
- Considering observability, scaling, security, resilience, and operational recovery.

## Suggested study sequence

1. Complete Projects 01–04 to understand core Kafka messaging and delivery behavior.
2. Complete Projects 05–06 to understand database/message consistency and duplicate-safe processing.
3. Complete Project 07 to practice stream processing.
4. Complete Project 08 as the end-to-end capstone.
5. For each project, run the application, inspect Kafka records, deliberately test failure cases, and explain the design trade-offs.

## Production-readiness note

These repositories are educational implementations intended for local development. A single-node Docker Kafka setup is not a highly available production cluster. Before using similar patterns in a real banking or financial system, address concerns such as:

- Multi-broker deployment across availability zones, replication factor, ISR, and durability settings.
- TLS/mTLS, SASL where applicable, ACLs, certificate lifecycle, and secrets management.
- Schema governance and compatibility enforcement.
- Safe multi-instance outbox claiming or CDC-based publication.
- Database uniqueness and explicit concurrent duplicate handling.
- Retry/DLT ownership, alerting, replay approvals, and poison-message remediation.
- Consumer lag, outbox age, processing latency, throughput, and error-rate monitoring.
- SLOs, capacity planning, retention, backup, disaster recovery, and audit requirements.
- Authentication, authorization, API idempotency, validation, and sensitive-data controls.

Do not interpret a successful local demo as proof of production readiness. Each project's README documents its own implementation scope and known limitations.

## Portfolio presentation

For a recruiter or interviewer, focus on the engineering decisions rather than only listing technologies:

- Why a particular partition key was selected.
- How ordering and duplicate delivery are handled.
- What happens when the database or Kafka is unavailable.
- How events are retried, quarantined, and replayed.
- Which guarantees are provided and which are not.
- How the design scales and what changes are needed for production.

## License

Unless a project contains its own license or notice, no license is granted by this repository. Add an explicit license at the repository root if you intend to permit reuse or redistribution.
