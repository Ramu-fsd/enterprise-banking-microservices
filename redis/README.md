# Redis — Enterprise Banking Microservices

**Redis architecture, data structures, caching, persistence, scaling, security and Spring integration**

This repository contains the conceptual and architecture-focused Redis learning path. Runnable hands-on applications are maintained separately in `redis-examples`.

## Learning roadmap

| Section | Topic | Status |
|---|---|---|
| 01 | Fundamentals and Architecture | Starter included |
| 02 | Data Structures and Command Patterns | Planned |
| 03 | Caching Strategies and Cache Invalidation | Planned |
| 04 | TTL, Eviction and Memory Management | Planned |
| 05 | Persistence, Replication and High Availability | Planned |
| 06 | Redis Cluster, Sharding and Scaling | Planned |
| 07 | Security, Operations and Observability | Planned |
| 08 | Redis with Spring Boot and Spring Data Redis | Planned |

## Repository structure

```text
redis/
├── README.md
├── .gitignore
├── LICENSE
├── 01-fundamentals-architecture/
├── 02-data-structures-command-patterns/
├── 03-caching-strategies-invalidation/
├── 04-ttl-eviction-memory-management/
├── 05-persistence-replication-ha/
├── 06-cluster-sharding-scaling/
├── 07-security-operations-observability/
└── 08-spring-boot-integration/
```

## How to use this repository

- Work through the numbered sections in order.
- Each section should contain its own focused `README.md`, diagrams, command examples, and decision notes.
- Keep runnable Spring Boot projects in the separate `redis-examples` repository folder to avoid mixing conceptual notes with implementation exercises.
- Use Java 21 and practical banking/fintech scenarios for implementation examples.

## Prerequisites

- Redis fundamentals and basic command-line familiarity.
- Java 21 and Spring Boot knowledge for integration topics.
- Docker Desktop for local Redis environments.
- PowerShell and Maven on Windows.

## Related learning folders

- `redis-examples` — runnable Redis + Spring Boot examples.
- `distributed-systems` — distributed locks, coordination, consistency, and failure handling.
- `resilience-patterns` — timeouts, retries, circuit breakers, bulkheads, and graceful degradation.

## License

MIT — Copyright (c) 2026 Ramu Boya.
