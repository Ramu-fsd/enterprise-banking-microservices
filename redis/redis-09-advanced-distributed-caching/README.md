# 09 — Advanced Distributed Caching with Redis and Kafka

A practical Java 21 / Spring Boot project demonstrating cache-aside, Redis-based stampede protection, and event-driven cache invalidation.

## Architecture

```mermaid
flowchart LR
    Client --> API[Customer API]
    API --> Service[CustomerProfileService]
    Service --> Cache[(Redis Cache)]
    Service --> Lock[(Redis Distributed Lock)]
    Service --> DB[(Demo Repository)]
    API --> Producer[Kafka Producer]
    Producer --> Topic[customer-profile-events]
    Topic --> Listener[Kafka Consumer]
    Listener --> Cache
```

## What this project demonstrates

1. Cache-aside lookup using Redis.
2. A short-lived Redis lock to reduce concurrent cache-miss database loads.
3. Token-checked Lua lock release to avoid deleting another request's lock.
4. Bounded wait and database fallback if a lock holder does not populate the cache.
5. Kafka event publishing after a profile update.
6. Kafka consumer invalidation of the corresponding Redis key.
7. Configurable cache TTL and lock TTL.
8. Docker Compose for Redis and Kafka (KRaft mode).

> This is an educational reference implementation. The repository is an in-memory demo data source, not a production database. The update endpoint publishes a Kafka event after updating the demo repository; it does not implement a transactional outbox. For production reliability, use a database transaction plus an outbox/CDC publisher.

## Requirements

- JDK 21
- Maven 3.9+
- Docker Desktop

## Start infrastructure

```powershell
docker compose up -d
```

Wait for Redis and Kafka containers to become healthy/ready.

## Run tests and application

```powershell
mvn clean test
mvn spring-boot:run
```

Application: `http://localhost:8090`

## APIs

Read a customer profile:

```http
GET http://localhost:8090/api/customers/1001
```

Update a customer and publish an invalidation event:

```http
PUT http://localhost:8090/api/customers/1001
Content-Type: application/json

{
  "name": "Ravi Kumar",
  "segment": "PREMIUM"
}
```

The Kafka consumer receives the event and evicts the matching cache key.

## Observe Redis

```powershell
docker exec -it redis-advanced-cache redis-cli
```

```redis
SCAN 0 MATCH fintech:customer-profile:*
```

## Observe Kafka

```powershell
docker exec -it redis-advanced-kafka kafka-topics --bootstrap-server localhost:9092 --list
```

Topic: `customer-profile-events`

## Cache stampede protection flow

1. Request checks Redis cache.
2. On a miss, request attempts `SET lock-key token NX PX lock-ttl`.
3. Lock owner checks Redis again to avoid duplicate loading.
4. Lock owner loads the repository and populates Redis.
5. Lock is released only if its token still matches, using Lua.
6. Other requests wait for a bounded period and retry the cache.
7. If cache is still empty, a waiting request falls back to the repository.

This reduces concurrent loads for a hot missing key. It is not a universal distributed transaction or a substitute for database protection. Tune lock TTL, wait duration, and fallback behavior using load tests.

## Important production improvements

- Replace the demo repository with a real database.
- Implement transactional outbox or CDC for reliable update-event publication.
- Make consumers idempotent and define retry/DLQ policies.
- Add Kafka authentication/TLS and Redis ACL/TLS.
- Add metrics for cache hit/miss, lock acquisition, wait time, DB fallback, invalidation lag, and Kafka failures.
- Define stale-data behavior and ordering/version rules for concurrent updates.
- Avoid caching sensitive fields without data-classification approval.
- Consider probabilistic early refresh or request coalescing alternatives for high-throughput workloads.
- Use bounded retries and timeouts; protect the database when Redis is unavailable.

## Git

From the parent `redis` repository:

```powershell
git add 09-advanced-distributed-caching/
git commit -m "feat(redis): add advanced distributed caching with Kafka invalidation"
git push
```
