# 01 — Cache-Aside: Customer Profile

**Java 21 · Spring Boot 3.5 · Spring Data Redis · Docker**

Demonstrates cache-aside for a read-heavy customer profile endpoint.

## Flow

1. Check Redis using `customer:profile:{customerId}`.
2. On hit, deserialize and return the cached profile.
3. On miss, load from the repository, cache for five minutes, and return.
4. Eviction endpoint removes the cached value.

The repository is an in-memory stand-in for a database so the cache behavior is easy to observe. Replace it with PostgreSQL/JPA in a database-backed exercise.

## Run (Windows PowerShell)

```powershell
cd D:\MY-DEVELOPMENT\07-microservices\enterprise-banking-microservices\redis-examples\01-cache-aside-customer-profile
docker compose up -d
mvn spring-boot:run
```

Application: `http://localhost:8091`

## Try it

```powershell
Invoke-RestMethod http://localhost:8091/api/customers/CUST-1001
Invoke-RestMethod http://localhost:8091/api/customers/CUST-1001
Invoke-RestMethod http://localhost:8091/api/customers/_stats/database-reads
```

First lookup returns `source: DATABASE`; the second should return `source: CACHE`. The database-read counter should not increment on the cache hit.

Evict and repeat:

```powershell
Invoke-RestMethod -Method Delete http://localhost:8091/api/customers/CUST-1001/cache
Invoke-RestMethod http://localhost:8091/api/customers/CUST-1001
```

## Tests

```powershell
mvn test
```

Unit tests mock Redis and verify cache hit/miss behavior. They do not require a Redis server.

## Production considerations

- Cache-aside can return stale values until TTL expiry or explicit invalidation.
- Invalidate after a successful source-of-truth update; define behavior if invalidation fails.
- Protect against cache stampedes for hot keys using request coalescing, jittered TTLs, or controlled refresh.
- Bound payload size and cache only data with an explicit staleness policy.
- Configure timeouts and a deliberate Redis outage fallback. Do not let cache failure silently become unbounded database load.
- Do not cache authoritative account balances or ledger entries as the source of truth.
- This sample has an in-memory repository and a simple process-local read counter; these are educational, not production persistence or metrics.

## License

MIT — Copyright (c) 2026 Ramu Boya.
