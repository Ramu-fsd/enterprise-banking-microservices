# 11 — End-to-End Fintech Platform with Redis, Spring Boot and Kafka

A Java 21 / Spring Boot reference application combining PostgreSQL transactions, Redis caching and rate limiting, cache-miss locking, Kafka event delivery, a transactional outbox, cache invalidation, and Actuator metrics.

## Architecture

```mermaid
flowchart LR
 C[Client] --> API[Spring Boot API]
 API --> RL[Redis Lua Rate Limiter]
 API --> T[Transfer Service]
 T --> DB[(PostgreSQL)]
 T --> O[(Transactional Outbox)]
 O --> R[Outbox Relay]
 R --> K[(Kafka)]
 K --> L[Cache Invalidation Consumer]
 L --> RC[(Redis Cache)]
 API --> Q[Account Query]
 Q --> RC
 Q --> DB
 Q --> LK[Redis Cache-Miss Lock]
```

## Business flow
1. Client submits a transfer with `Idempotency-Key`.
2. Redis Lua fixed-window rate limiter checks the client.
3. A PostgreSQL transaction locks both accounts in ascending ID order.
4. The service validates funds, updates balances, and inserts transfer + outbox rows in the same transaction.
5. A scheduled relay publishes pending outbox events to Kafka.
6. The Kafka consumer evicts account-summary cache entries.
7. Subsequent account reads reload PostgreSQL and repopulate Redis.

**Correctness boundary:** PostgreSQL is authoritative. Database row locks protect balance updates; Redis locks are only used to reduce duplicate cache-miss reads. Outbox delivery is at-least-once, so consumers must be idempotent. Redis cache loss must never lose financial records.

## Requirements
- JDK 21
- Maven 3.9+
- Docker Desktop with Compose

## Start infrastructure
From this directory:
```powershell
docker compose up -d
```
Ports: PostgreSQL `5432`, Redis `6379`, Kafka `9092`.

## Run
```powershell
mvn clean test
mvn spring-boot:run
```
API base URL: `http://localhost:8091`

Demo accounts are seeded at startup:
- `1001` — 10000.00
- `1002` — 5000.00

## APIs

Read account:
```http
GET http://localhost:8091/api/accounts/1001
```

Transfer:
```http
POST http://localhost:8091/api/transfers
Idempotency-Key: transfer-demo-001
X-Client-Id: mobile-app
Content-Type: application/json

{
  "sourceAccountId": 1001,
  "destinationAccountId": 1002,
  "amount": 125.50
}
```
Repeat the same request with the same idempotency key to retrieve the existing transfer rather than debit again.

## Inspect
```powershell
docker exec -it fintech-redis redis-cli
```
```redis
SCAN 0 MATCH fintech:account-summary:*
SCAN 0 MATCH fintech:rate-limit:*
```

Kafka topic:
```powershell
docker exec -it fintech-kafka kafka-topics --bootstrap-server localhost:9092 --list
```

Actuator:
- `GET /actuator/health`
- `GET /actuator/metrics/fintech.transfer.completed`
- `GET /actuator/metrics/fintech.account.cache.hit`
- `GET /actuator/metrics/fintech.account.cache.miss`

## Production hardening
- Add authentication, authorization, account ownership checks, currency/scale rules, fraud and compliance controls.
- Use Flyway/Liquibase instead of `ddl-auto`.
- Add safe outbox claiming for multiple relay instances, retry/backoff, poison-event handling and DLQ.
- Add event schema evolution, consumer deduplication and tracing.
- Configure Redis ACL/TLS/private networking and Kafka SASL/TLS.
- Add database deadlock retry, idempotency retention, connection-pool sizing and load tests.
- Define stale-cache policy. For strongly current balances, read PostgreSQL or use a stronger consistency design.
- Do not treat this sample as production payment software without security, resilience and domain review.

## Git
From the parent `redis` repository:
```powershell
git add 11-end-to-end-fintech-application/
git commit -m "feat(redis): add end-to-end fintech Redis Kafka platform"
git push
```
