# Section 10 — Redis in Production Banking Architecture

**Architecture-focused module · Java 21 / Spring Boot / Redis / Kafka / PostgreSQL / AWS / OpenShift**

This section brings the Redis learning path together in a production-oriented banking architecture. It focuses on where Redis belongs, where it must not become the source of financial truth, and how to operate it safely.

## Business scenario

A digital banking platform exposes customer and payment APIs. Redis is used selectively to reduce read latency and coordinate transient workloads. PostgreSQL remains authoritative for account and payment state; Kafka carries durable business events; Redis is an acceleration and coordination layer.

## High-level architecture

```mermaid
flowchart LR
    U[Mobile / Web Channels] --> EDGE[WAF / CDN / Load Balancer]
    EDGE --> GW[API Gateway]
    GW --> SVC[Spring Boot Services on OpenShift]
    SVC --> R[(Redis Cluster)]
    SVC --> DB[(PostgreSQL / Oracle)]
    SVC --> K[Kafka]
    K --> CONS[Event Consumers]
    CONS --> DB
    SVC --> OBS[Metrics / Logs / Traces]
    R --> OBS
    DB --> OBS
    K --> OBS
```

## Redis placement and responsibilities

| Use case | Redis pattern | Authoritative system / caution |
|---|---|---|
| Customer profile read optimization | Cache-aside with TTL | Customer master database |
| Reference data / product configuration | Cache-aside or refresh-ahead | Configuration database/service |
| API throttling | Atomic counters / Lua | Gateway or policy service defines limits |
| Short-lived session state | TTL-backed keys / hashes | Identity provider remains authoritative |
| Best-effort UI notification | Pub/Sub | Notification may be missed while subscriber is offline |
| Retained lightweight work/event feed | Streams + consumer groups | Define retention, recovery and idempotency |
| Scheduled job coordination | Token-based lease lock | Database constraints/fencing protect correctness |
| Hot counters / ephemeral aggregation | Atomic operations / Lua | Reconcile against durable source when needed |

## Payment request flow

```text
1. Client submits payment request
2. API Gateway authenticates and applies edge throttling
3. Payment Service validates request and idempotency key
4. PostgreSQL transaction records payment state / ledger movement
5. Transactional outbox records the business event in the same DB transaction
6. Outbox publisher sends event to Kafka
7. Cache invalidation / UI notification may be published to Redis Pub/Sub
8. Read APIs use Redis cache-aside, falling back to the authoritative database
```

**Critical design rule:** Do not use a Redis cache, counter, lock, or Pub/Sub message as the sole record of a financial transaction or account balance.

## Cache-aside sequence

```mermaid
sequenceDiagram
    participant C as Client
    participant S as Spring Boot Service
    participant R as Redis
    participant D as PostgreSQL

    C->>S: GET customer profile
    S->>R: GET customer:profile:{id}
    alt Cache hit
        R-->>S: Cached profile
    else Cache miss
        R-->>S: nil
        S->>D: SELECT profile
        D-->>S: Current profile
        S->>R: SET value EX TTL
    end
    S-->>C: Profile response
```

### Cache invalidation after an update

- Commit the authoritative database update first.
- Publish invalidation through a reliable mechanism, preferably an outbox-driven event for important changes.
- Evict or version the cache key.
- Accept that invalidation can be delayed; define a bounded TTL and consistency contract.
- Do not claim that deleting a Redis key and committing a database transaction are one atomic operation.

## Resilience and failure policy

| Failure | Recommended design question |
|---|---|
| Redis unavailable | Can this operation safely bypass cache? |
| Redis latency spike | Are command timeouts and bulkheads configured? |
| Cache stampede | Can requests be coalesced or refreshed asynchronously? |
| Hot key | Can traffic be partitioned, replicated, or locally cached safely? |
| Memory pressure / eviction | Is the eviction policy aligned with key purpose? |
| Primary failover | What consistency and recovery behavior is acceptable? |
| Region/network partition | Is the operation allowed to proceed without Redis? |
| Stale cache | What is the maximum tolerated staleness? |

Fail-open is often acceptable for a non-critical cache read if the database can absorb the load. It is not automatically acceptable for risk checks, authorization, rate limiting, or financial controls.

## Security architecture checklist

- Keep Redis on private network segments; do not expose it directly to public clients.
- Require authentication and TLS where supported by the deployment.
- Use least-privilege ACL users and separate credentials per application/environment.
- Store credentials in Vault or an approved secret manager; rotate them and avoid logging them.
- Apply network policies/security groups and restrict allowed service identities.
- Avoid storing passwords, OTPs, PINs, full card data, or unnecessary sensitive customer data.
- Use TLS/mTLS between services where required by the enterprise security design; Redis transport support and client configuration must be verified for the deployed service.
- Restrict and authenticate administrative/monitoring endpoints.

## Deployment topology

A typical production topology may use a managed Redis service or a self-managed Redis deployment with replication and automated failover. The exact choice depends on cloud standards, operational ownership, data classification, RTO/RPO, throughput, and availability requirements.

For OpenShift on AWS (ROSA/OCP), application pods should access Redis through private endpoints and controlled network paths. Keep Redis lifecycle, backup, failover, patching, and capacity ownership explicit; do not assume that deploying the application to OpenShift means Redis should run inside the same application pod.

## Observability and SRE

Track service-level indicators and Redis-specific signals:

- API p50/p95/p99 latency and error rate.
- Cache hit/miss ratio by domain.
- Redis command latency, slow log, connected clients, rejected connections.
- Memory used, fragmentation, evictions, keyspace size, TTL distribution.
- Replication lag, failover events, persistence and backup status.
- Connection pool saturation, timeout count, retry count.
- Hot keys and high-cardinality key growth.
- Consumer lag/pending age for Streams if used.

Define SLOs from business needs. Alert on user-visible impact and sustained symptoms, not every isolated metric fluctuation.

## Capacity and performance design

Estimate:
- Peak requests per second and cacheable-read percentage.
- Average and p99 value size.
- Key count and TTL distribution.
- Memory overhead per key and fragmentation headroom.
- Network bandwidth and cross-zone/region latency.
- Expected failover throughput and cold-cache database load.

Load test hot-key, cold-cache, expiry bursts, failover, and Redis recovery. Plan for database protection during cache warm-up and outage.

## Architecture decisions to document

1. Managed Redis vs self-managed Redis.
2. Cluster mode / sharding and key distribution.
3. Replication and failover expectations.
4. Persistence (RDB/AOF) and backup/restore objectives.
5. Eviction policy and TTL standards per key namespace.
6. Cache consistency and invalidation approach.
7. Fail-open/fail-closed decision per business operation.
8. Security, ACL, TLS, secrets rotation and audit.
9. Monitoring, SLOs, capacity and on-call ownership.
10. Disaster recovery, regional strategy, RTO and RPO.

## Interview discussion points

1. Why should PostgreSQL/Oracle remain the financial source of truth?
2. How would you design cache invalidation for customer profile updates?
3. How do you protect a database when Redis fails and all traffic becomes cache misses?
4. When would you use Pub/Sub, Streams, or Kafka?
5. How do Redis locks interact with fencing tokens and database constraints?
6. How do you choose TTL and eviction policies?
7. How would you size Redis for a high-volume banking application?
8. What changes when deploying the application on OpenShift on AWS?
9. What are the RTO/RPO implications of Redis persistence and replication?
10. How do you prove that cache behavior does not compromise payment correctness?

## Scope note

This is a reference architecture and design checklist, not a deployable production banking system. Validate topology, security, durability, regulatory requirements, and service limits against the actual cloud/Redis platform and enterprise standards before implementation.

## License

MIT. Copyright (c) Ramu Boya.
