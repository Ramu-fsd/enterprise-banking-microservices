# Section 09 — Production Observability and Failure Handling

**Java 21 · Spring Boot 3.5.7 · Spring Data Redis · Actuator · Micrometer · Prometheus**

This module demonstrates basic cache instrumentation, health visibility, and an explicit fail-open policy for a non-critical cache read.

## What this section covers

- Redis connectivity health endpoint.
- Spring Boot Actuator health, metrics, and Prometheus endpoints.
- Micrometer counters and timers for cache outcomes and Redis failures.
- Cache hit/miss visibility.
- Explicit fallback behavior when Redis is unavailable.
- Operational trade-offs between fail-open and fail-closed.

## Run on Windows PowerShell

```powershell
docker compose up -d
mvn clean test
mvn spring-boot:run
```

Application: `http://localhost:8099`

## API endpoints

Cache read (first call is a miss, following calls should be hits):

```powershell
Invoke-RestMethod "http://localhost:8099/api/redis-ops/cache?key=customer:CUST-1001"
```

Redis ping status:

```powershell
Invoke-RestMethod "http://localhost:8099/api/redis-ops/health"
```

Actuator endpoints:

```powershell
Invoke-RestMethod "http://localhost:8099/actuator/health"
Invoke-RestMethod "http://localhost:8099/actuator/metrics"
Invoke-WebRequest "http://localhost:8099/actuator/prometheus"
```

## Failure experiment

1. Start Redis and the Spring Boot application.
2. Call the cache endpoint twice; observe `MISS` then `HIT`.
3. Stop Redis:

```powershell
docker stop redis-ops
```

4. Call the cache endpoint again. The demo catches a Redis connection failure and returns a fallback value with `cacheStatus=BYPASS`.
5. Check `/api/redis-ops/health`; it should report `DOWN`.
6. Restart Redis:

```powershell
docker start redis-ops
```

The fallback is intentionally limited to a non-critical cache read. Do not apply this policy blindly to payment authorization, account balances, or settlement decisions.

## Metrics

The sample registers custom Micrometer metrics:

- `redis.cache.requests` tagged with `result=hit|miss`
- `redis.failures` tagged with operation name
- `redis.operation.duration` timer tagged with operation name

Prometheus scrape endpoint:

```text
http://localhost:8099/actuator/prometheus
```

In production, configure Prometheus to scrape this endpoint and build dashboards/alerts around request rate, error rate, latency percentiles, connection failures, memory, evictions, replication health, and application-level cache hit ratio.

## Production failure-handling checklist

### Availability and resilience
- Set connection and command timeouts; avoid unbounded waits.
- Decide fail-open or fail-closed per use case and document the rationale.
- Use bounded retries with backoff and jitter; avoid retry storms.
- Consider circuit breakers and bulkheads for dependent services.
- Define degraded-mode behavior and recovery after Redis returns.

### Redis capacity and performance
- Monitor memory usage, fragmentation, evictions, rejected connections, command latency, and slow log.
- Monitor key cardinality and TTL distribution.
- Track cache hit ratio by cache domain, not only globally.
- Avoid large keys, hot keys, and expensive commands on production data.
- Set memory limits and choose an eviction policy deliberately.

### High availability and data protection
- Monitor replication lag, failover events, persistence health, backup/restore, and recovery time.
- Test node failure and restore procedures.
- Remember that a cache is rebuildable only if the source of truth is available and the rebuild load is controlled.

### Security and operations
- Use private networking, authentication and TLS where appropriate, least privilege, secret rotation, and audit controls.
- Do not expose detailed actuator endpoints publicly.
- Keep customer identifiers and sensitive data out of metric labels and logs; high-cardinality labels can overload monitoring systems.
- Correlate application traces/logs with request IDs without logging secrets or payment credentials.

## Fail-open vs fail-closed examples

| Use case | Typical policy | Reason |
|---|---|---|
| Product/catalog cache | Often fail open to database | Cache is an optimization |
| Dashboard summary cache | Often serve stale/fallback | Availability may matter more than freshness |
| Rate limiting | Depends on abuse and business risk | Bypass can expose service; strict failure can block traffic |
| Payment authorization decision | Do not silently bypass required controls | Must preserve correctness and risk controls |
| Account balance / ledger | Read authoritative store | Cache must not become financial source of truth |

The right policy depends on the business contract, consistency requirement, security posture, and downstream capacity.

## Architecture view

```text
Client
  |
  v
Spring Boot API
  |---------------------> Actuator / Micrometer
  |                              |
  v                              v
Redis cache                 Prometheus scrape
  |
  +-- success: HIT/MISS
  |
  +-- connection failure: bounded fallback for eligible cache reads
```

## Interview questions

1. What Redis metrics would you monitor in production?
2. How do you calculate cache hit ratio?
3. When would you choose fail-open vs fail-closed?
4. Why are unbounded retries dangerous during a Redis outage?
5. How do you avoid a cache stampede after Redis recovery?
6. What is a hot key, and how would you detect it?
7. Why should customer IDs not be metric labels?
8. What is the difference between liveness and readiness?

## Scope and limitations

This is a learning sample. The fallback is a simple demonstration, not a complete resilience strategy. The custom metrics are registered in-process; production alert thresholds, Prometheus deployment, dashboards, tracing, circuit breakers, and failover drills must be designed for the target environment. The test mocks Redis and does not validate an actual outage.

## License

MIT. Copyright (c) Ramu Boya.
