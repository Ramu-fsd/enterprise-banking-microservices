# 08 – Enterprise Payment Event Platform (Kafka Capstone)

A compact, runnable learning capstone that combines the main patterns from the preceding Kafka projects: transactional outbox, keyed event publishing, consumer retries/DLT, idempotent database posting, and operational endpoints.

## Technology stack

- Java 21
- Spring Boot 3.5.3 / Spring Kafka
- Apache Kafka 3.9.1 in KRaft mode
- PostgreSQL 16
- JSON event serialization (this capstone deliberately keeps the wire format simple; Avro + Schema Registry is covered in Project 02)

## Architecture

```mermaid
flowchart LR
    C[Client] --> API[Payment REST API]
    API --> TX[(PostgreSQL)]
    TX --> P[Outbox Poller]
    P --> K[(Kafka: payment-events)]
    K --> R[Retry Topics]
    R --> S[Payment Posting Consumer]
    S --> DB[(PostgreSQL Inbox + Ledger)]
    K --> D[Dead Letter Topic]
    API --> Q[Payment Query API]
    Q --> TX
```

### Request and event flow

1. `POST /api/payments` validates the command.
2. One PostgreSQL transaction stores the payment and its outbox event.
3. The scheduled outbox publisher sends the event to Kafka using `paymentId` as the record key.
4. The consumer validates the event and posts an inbox marker plus ledger entry in one database transaction.
5. Duplicate deliveries are ignored using the `eventId` inbox key and a unique ledger constraint.
6. Transient failures are retried by Spring Kafka retry topics; exhausted events reach the DLT.

## Topic design

| Topic | Key | Purpose |
|---|---|---|
| `payment-events` | `paymentId` | Accepted payment business events |
| `payment-events-retry-*` | Original key | Framework-managed retry stages |
| `payment-events-dlt` | Original key | Events that exhausted retries |

The key is `paymentId` because events for one payment should remain ordered within a partition. Do not use a random key if per-payment ordering matters.

## Run on Windows (PowerShell)

Prerequisites: JDK 21, Maven 3.9+, Docker Desktop, and Git.

```powershell
# From this project directory
docker compose up -d
docker compose ps

# Build and run the Spring Boot application
mvn clean test
mvn spring-boot:run
```

Create a payment:

```powershell
$body = @{
  accountId = "ACC-10001"
  amount = 1250.75
  currency = "USD"
} | ConvertTo-Json

$response = Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8080/api/payments" `
  -ContentType "application/json" `
  -Body $body

$response | Format-List
$paymentId = $response.paymentId
```

Check payment status (initially `ACCEPTED`, then expected to become `COMPLETED`):

```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/payments/$paymentId" |
  Format-List
```

Inspect ledger and health:

```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/ledger" | Format-Table
Invoke-RestMethod -Uri "http://localhost:8080/actuator/health" |
  ConvertTo-Json -Depth 8
```

Inspect Kafka records:

```powershell
docker exec -it payment-platform-kafka /opt/kafka/bin/kafka-topics.sh `
  --bootstrap-server localhost:9092 --list

docker exec -it payment-platform-kafka /opt/kafka/bin/kafka-console-consumer.sh `
  --bootstrap-server localhost:9092 --topic payment-events --from-beginning `
  --property print.key=true
```

Stop local infrastructure:

```powershell
docker compose down
# To remove local database and Kafka data as well:
docker compose down -v
```

## Failure and consistency model

- **Outbox atomicity:** payment and outbox row commit or roll back together.
- **At-least-once publication:** a crash after Kafka accepts a record but before the outbox row is marked published can cause a duplicate.
- **Idempotent consumer:** the inbox marker and ledger row are committed together. The database uniqueness constraint is the final duplicate guard.
- **Retry/DLT:** transient listener failures are retried; invalid amounts are excluded from retry and sent to the DLT path.
- **No distributed transaction:** PostgreSQL and Kafka are not one XA transaction. The outbox/inbox patterns provide practical reliability with explicit duplicate handling.

## Important limitations (intentional learning scope)

This is a single-process local demonstration, not production-ready banking software.

1. The outbox poller is not safe for concurrent multi-instance claiming. Add row claiming/leases (for example `FOR UPDATE SKIP LOCKED`) or use Debezium CDC.
2. The publish-then-mark crash window can create duplicate Kafka records; consumers must remain idempotent.
3. The consumer's `existsById` pre-check is an optimization only. Under concurrent duplicate delivery, rely on the database primary/unique constraints and implement explicit duplicate-key exception handling with rollback.
4. Payment status updates and ledger posting are in the same local database transaction in this demo. A production ledger generally has stricter accounting, balancing, authorization, reversal, and audit controls.
5. The demo uses one Kafka broker and replication factor 1. It has no broker HA, TLS/SASL, ACLs, schema registry, secrets manager, or production observability stack.
6. The API returns `202 Accepted`; clients should poll payment status or consume a separately designed status event.
7. `ddl-auto: update` is for local learning. Use Flyway/Liquibase migrations in production.
8. Add API idempotency keys, authentication/authorization, rate limits, PII controls, and request/trace correlation before production use.

## Production architecture extensions

- Use 3+ brokers across availability zones, replication factor 3, `min.insync.replicas=2`, producer `acks=all`, and controlled ISR/unclean leader election policies.
- Use Schema Registry with Avro/Protobuf, compatibility gates, and schema ownership.
- Secure Kafka with TLS/mTLS, SASL where appropriate, ACLs, certificate rotation, and Vault-backed secrets.
- Use Debezium outbox CDC or robust multi-instance polling with leases.
- Add consumer lag, retry/DLT rate, outbox age/depth, publish latency, processing latency, duplicate count, and payment-state age metrics.
- Define SLOs, alert thresholds, replay approvals, DLT remediation workflow, retention, backup, and disaster recovery.
- Separate command, orchestration, ledger, fraud/risk, notification, and reconciliation bounded contexts as scale and ownership require.

## Suggested exercises

1. Implement an API idempotency key and persist request hash + response.
2. Replace polling with Debezium Outbox Event Router.
3. Add a proper duplicate-key handler that safely treats concurrent duplicates as success.
4. Add integration tests using Testcontainers for PostgreSQL and Kafka.
5. Add a fraud/risk consumer or Kafka Streams topology on a separate topic.
6. Add Avro + Schema Registry and a backward-compatible schema evolution test.
7. Add retry/DLT replay endpoint protected by maker-checker approval.
8. Add Docker health checks, graceful shutdown, structured logs, Micrometer metrics, and OpenTelemetry traces.

## Repository placement

Extract this folder under:

`D:\MY-DEVELOPMENT\07-microservices\enterprise-banking-microservices\kafka-examples\08-enterprise-payment-event-platform`
