# 04 — TTL and Cache Invalidation

**Java 21 · Spring Boot 3.5 · Spring Data Redis · Docker**

Demonstrates cache expiration, explicit eviction, and cache-aside invalidation using a customer profile in a banking application.

## Concepts

- **TTL (time to live):** cache entry automatically expires after 30 seconds.
- **Explicit invalidation:** after the source record is updated, the application deletes the corresponding cache key.
- **Cache-aside:** reads check Redis first and load the source repository on a miss.
- **Version field:** the source record increments its version when the segment changes, making stale-vs-fresh observations easier to discuss.

## Flow

```mermaid
sequenceDiagram
 participant Client
 participant API as Spring Boot API
 participant Redis
 participant DB as Source Repository
 Client->>API: GET /api/customer-profiles/CUST-2001
 API->>Redis: GET customer:profile:CUST-2001
 alt Cache hit
  Redis-->>API: Cached profile
 else Cache miss / expired
  Redis-->>API: nil
  API->>DB: Load profile
  DB-->>API: Current profile
  API->>Redis: SET profile EX 30
 end
 API-->>Client: Profile + source + TTL
 Client->>API: PATCH segment
 API->>DB: Update source and increment version
 API->>Redis: DEL profile key
 API-->>Client: Updated + cacheInvalidated
```

## Run locally (Windows PowerShell)

```powershell
cd D:\MY-DEVELOPMENT\07-microservices\enterprise-banking-microservices\redis-examples\04-ttl-cache-invalidation
docker compose up -d
mvn spring-boot:run
```

Application: `http://localhost:8094`

## Try it

Read twice; the first response should show `SOURCE`, the second `CACHE`:

```powershell
Invoke-RestMethod http://localhost:8094/api/customer-profiles/CUST-2001
Invoke-RestMethod http://localhost:8094/api/customer-profiles/CUST-2001
```

Check source read count:

```powershell
Invoke-RestMethod http://localhost:8094/api/customer-profiles/_stats/source-reads
```

Check TTL directly:

```powershell
docker exec -it redis-ttl-invalidation redis-cli TTL customer:profile:CUST-2001
```

Update the source record. The cache entry is invalidated:

```powershell
$body = @{ segment = "GOLD" } | ConvertTo-Json
Invoke-RestMethod -Method Patch `
  -Uri http://localhost:8094/api/customer-profiles/CUST-2001/segment `
  -ContentType "application/json" -Body $body
```

Read again; it should load the updated version from the source repository.

## Tests

```powershell
mvn test
```

Tests mock Redis and verify cache population TTL and invalidation after an update. They do not require Redis to be running.

## Production considerations

- TTL is a safety net, not a complete consistency strategy.
- Invalidate only after the source-of-truth transaction commits. If cache invalidation fails, use retry/outbox-based invalidation or version-aware strategies.
- Concurrent reads during updates can still repopulate stale values; consider version checks, write-through designs, or short TTLs based on the consistency requirement.
- Avoid caching authoritative balances, ledger entries, or authorization decisions without a carefully reviewed consistency model.
- Cache stampedes can occur when a popular key expires; use jitter, request coalescing, or controlled refresh.
- The repository is in-memory and the source-read counter is process-local for learning purposes, not production persistence or telemetry.
- The example uses a fixed 30-second TTL; production TTL should be chosen by data volatility, acceptable staleness, and load.

## License

MIT — Copyright (c) 2026 Ramu Boya.
