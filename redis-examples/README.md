# Redis Examples — Enterprise Banking Microservices

**Java 21 · Spring Boot · Spring Data Redis · Practical banking examples**

This repository contains runnable Redis + Spring Boot exercises. Conceptual architecture and theory are maintained in the sibling `redis` repository.

## Learning roadmap

| Section | Example | Focus |
|---|---|---|
| 01 | Cache-Aside — Customer Profile | Cache hit/miss, TTL, eviction |
| 02 | Redis Hashes — Customer Session/Profile | `HSET`, `HGET`, `HGETALL`, field-level updates |
| 03 | Atomic Counters — API Rate Limiting | Atomic increment and fixed-window limits |
| 04 | TTL and Cache Invalidation | Expiry, invalidation and stale data |
| 05 | Distributed Locks with Redis | Ownership tokens, lease, safe release |
| 06 | Redis Streams and Consumer Groups | Durable stream entries and consumer groups |
| 07 | Redis Pub/Sub | Transient message broadcasting |
| 08 | Redis Transactions and Lua Scripting | Atomic command groups and server-side scripts |
| 09 | Production Observability and Failure Handling | Metrics, latency, timeout and fallback |
| 10 | Redis in Production Banking Architecture | Reference design and trade-offs |

## Repository structure

```text
redis-examples/
├── README.md
├── .gitignore
├── LICENSE
├── 01-cache-aside-customer-profile/
├── 02-redis-hashes-customer-session/
├── 03-atomic-counters-rate-limiting/
├── 04-ttl-cache-invalidation/
├── 05-distributed-locks/
├── 06-redis-streams-consumer-groups/
├── 07-redis-pub-sub/
├── 08-redis-transactions-lua/
├── 09-observability-failure-handling/
└── 10-production-banking-architecture/
```

## Important distinctions

- **Distributed locks** coordinate access to a shared resource. The `distributed-systems` repository already covers the broader distributed-locking and leader-election concepts; Section 05 here focuses on Redis-specific implementation.
- **Leader election** selects an active coordinator. It is not the same as a lock around one operation.
- **Redis Pub/Sub** broadcasts transient messages to active subscribers; it does not retain messages for offline subscribers and does not support replay.
- **Redis Streams** retain entries and support consumer groups, acknowledgements, and pending-entry recovery patterns.
- **Kafka** is the preferred fit for many durable, high-throughput business event pipelines; Redis Pub/Sub should not be the sole transport for critical financial events.

## Prerequisites

- Java 21
- Maven 3.9+
- Docker Desktop
- Basic Spring Boot and Redis knowledge

Each numbered implementation is an independent Maven project unless its README says otherwise.

## Related learning folders

- `redis` — conceptual Redis architecture and design.
- `distributed-systems` — consistency, Saga, Outbox, idempotency, distributed locking and leader election.
- `resilience-patterns` — timeouts, retries, circuit breakers, bulkheads and graceful degradation.

## License

MIT — Copyright (c) 2026 Ramu Boya.
