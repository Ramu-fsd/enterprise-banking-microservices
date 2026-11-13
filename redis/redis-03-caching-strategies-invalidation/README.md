# 03 — Redis Caching Strategies and Invalidation

**Learning area:** Redis  
**Level:** Intermediate to advanced  
**Focus:** Cache patterns, consistency, invalidation, stampede protection, and banking/fintech design

## Learning outcomes

After completing this section, you should be able to:

- Compare cache-aside, read-through, write-through, write-behind, and refresh-ahead.
- Select a caching pattern based on read/write ratio, consistency, and failure requirements.
- Design cache keys, TTLs, and invalidation rules.
- Explain stale data, cache stampede, cache penetration, and hot keys.
- Use versioned keys, TTL jitter, request coalescing, and outbox-driven invalidation.
- Explain why Redis cache updates and relational database commits are not one atomic transaction.

## 1. Why caching?

Caching stores a reusable copy of data closer to the application so repeated reads can avoid an expensive source lookup.

Typical benefits:
- Lower read latency.
- Reduced load on relational databases and downstream services.
- Improved throughput for read-heavy workloads.
- Better resilience for eligible non-critical reads.

Typical costs and risks:
- Cache invalidation complexity.
- Stale or inconsistent data.
- Additional infrastructure and operational overhead.
- Memory pressure, eviction, and cold-cache behavior.
- Cache stampedes and hot-key bottlenecks.

A cache is an optimization layer. Decide explicitly whether stale or unavailable cached data is acceptable for each business operation.

## 2. Cache-aside (lazy loading)

The application owns cache lookup and population:

1. Read the cache.
2. If present, return the cached value.
3. If absent, read the source of truth.
4. Populate the cache with a TTL.
5. Return the value.

```mermaid
sequenceDiagram
    participant C as Client
    participant S as Spring Boot Service
    participant R as Redis
    participant D as PostgreSQL

    C->>S: GET customer profile
    S->>R: GET customer:profile:CUST-1001
    alt Cache hit
        R-->>S: Cached profile
    else Cache miss
        R-->>S: nil
        S->>D: SELECT profile
        D-->>S: Profile
        S->>R: SET key value EX 300
    end
    S-->>C: Profile response
```

**Advantages:** Simple, cache only data that is requested, application controls behavior.

**Trade-offs:** First request after expiry is slower; application code handles misses and invalidation; concurrent misses may stampede the source.

Redis CLI illustration:

```redis
GET customer:profile:CUST-1001
SET customer:profile:CUST-1001 "{...}" EX 300
```

## 3. Read-through

The application asks a cache abstraction for data. The cache layer itself loads from the backing store on a miss.

```text
Application -> Cache abstraction -> Redis
                                  -> Loader -> Database (on miss)
```

**Advantages:** Centralizes cache loading and can simplify service code.

**Trade-offs:** Requires a cache abstraction/provider that supports loader semantics; loading and failure behavior may be less visible in business code. Redis itself does not automatically know how to load your database records.

## 4. Write-through

The application writes through a cache abstraction that synchronously updates the backing store and cache as part of the write path.

```text
Application -> Cache layer -> Database write
                         -> Cache update
```

**Advantages:** Cache is updated as part of the successful write workflow, reducing stale reads after completed writes when the implementation is correct.

**Trade-offs:** Adds write latency and still requires careful failure handling. Unless the database and cache participate in a coordinated transaction (which is not automatic), partial failure can leave them inconsistent.

## 5. Write-behind (write-back)

The application writes to a cache/write buffer first; persistence to the backing store occurs asynchronously later.

**Advantages:** Can reduce synchronous write latency and batch writes.

**Trade-offs:** Higher durability and recovery complexity. A cache loss or queue failure can lose unflushed updates. Do not use as the only persistence path for financial ledger or payment state unless a separate durable design guarantees recovery.

## 6. Refresh-ahead

The system refreshes frequently used entries before their TTL expires, often based on access patterns or scheduled refresh.

**Advantages:** Can reduce user-facing cache misses for hot data.

**Trade-offs:** May refresh data that is no longer needed; requires refresh scheduling, jitter, concurrency control, and failure handling.

## 7. Strategy comparison

| Pattern | Read path | Write path | Common fit | Main risk |
|---|---|---|---|---|
| Cache-aside | App checks cache; loads source on miss | Update source, then invalidate/update cache | General read-heavy APIs | Stale cache and miss stampede |
| Read-through | Cache abstraction loads on miss | Depends on provider/policy | Centralized cache loading | Hidden loader/failure behavior |
| Write-through | Cache layer coordinates source and cache | Synchronous source + cache update | Data needing fresh cache after writes | Added write latency / partial failure |
| Write-behind | Read from cache | Cache/buffer then async persistence | Non-critical high-volume writes | Data loss / delayed persistence |
| Refresh-ahead | Cache served while refresh runs | Refresh before expiry | Frequently accessed reference data | Unnecessary refresh work |

## 8. Cache invalidation patterns

### 8.1 TTL-based expiration

Set a bounded TTL so stale entries eventually disappear.

```redis
SET customer:profile:CUST-1001 "{...}" EX 300
TTL customer:profile:CUST-1001
```

TTL is a safety bound, not a substitute for invalidation when freshness must be prompt.

### 8.2 Explicit key deletion

After a successful source update, delete the cache key:

```redis
DEL customer:profile:CUST-1001
```

The next read reloads the authoritative value. A failure between database commit and cache deletion can leave stale data until expiry.

### 8.3 Update the cached value

After updating the database, update the cached value too. This can reduce the next cache miss, but concurrent writes and partial failures can create ordering problems. Use version checks or another consistency strategy.

### 8.4 Event-driven invalidation

Publish a domain event after a source-of-truth update. Cache consumers evict or refresh the affected key.

For important events, use a transactional outbox:
1. Update business data and insert an outbox record in one database transaction.
2. A publisher reads committed outbox records and publishes them to Kafka or another durable event mechanism.
3. A cache invalidation consumer processes the event idempotently.
4. Monitor retries, lag, and failed events.

Do not rely solely on Redis Pub/Sub for critical invalidation if missing a notification can violate the business consistency requirement; Pub/Sub messages are not retained for disconnected subscribers.

### 8.5 Versioned keys

Include a data version in the cache key or value. When the source version changes, readers use the new versioned key. Old keys expire naturally.

Example:

```text
customer:profile:CUST-1001:v17
customer:profile:CUST-1001:v18
```

Version management must itself be reliable and must avoid stale readers continuing to use an old version.

## 9. Cache stampede, penetration, and hot keys

### Cache stampede

Many requests miss or expire the same key simultaneously and all hit the database.

Mitigations:
- Request coalescing / single-flight per key.
- Short-lived distributed refresh lock where appropriate.
- TTL jitter to spread expirations.
- Refresh-ahead for known hot entries.
- Database connection limits and load shedding.

### Cache penetration

Repeated requests for keys that do not exist in the source can continuously hit the database.

Mitigations:
- Validate identifiers and request shape.
- Short-lived negative caching for safe not-found results.
- Bloom filter where the scale and false-positive trade-off justify it.
- Rate limiting and abuse detection.

Negative caching must be short-lived and must not hide a newly created record longer than the business contract allows.

### Hot key

A single popular key receives disproportionate traffic.

Mitigations:
- Local in-process caching for safe, short-lived copies.
- Replicate or split read traffic where the topology supports it.
- Precompute or partition the value if semantics allow.
- Avoid turning one global counter or key into a serialization bottleneck.

## 10. TTL jitter

If thousands of keys are populated with the same TTL, they may expire together. Add a small random offset to spread expiry load.

Example policy:
- Base TTL: 5 minutes.
- Random jitter: 0–60 seconds.
- Effective TTL: 300–360 seconds.

Do not use jitter when a precise expiry time is a business requirement.

## 11. Banking/fintech example — customer profile cache

Suggested design:
- PostgreSQL/customer master is authoritative.
- Cache key: `customer:profile:{customerId}`.
- Cache value includes a schema version and source record version.
- TTL: choose based on acceptable staleness; document the rationale.
- On profile update: commit database transaction, write outbox event, publish event, invalidate cache.
- On Redis outage: choose fallback behavior based on database capacity and API criticality.
- Protect the source with request coalescing, bounded retries, circuit breakers, and load shedding.
- Track hit ratio, miss rate, latency, evictions, stale-read indicators, and invalidation lag.

Never use a cached profile to authorize a financial transaction if the decision requires fresher authoritative data.

## 12. Failure scenarios to reason about

| Scenario | Potential result | Design response |
|---|---|---|
| DB commit succeeds, cache delete fails | Stale cache | Outbox retry, bounded TTL, alert on invalidation lag |
| Cache expires for a hot key | Many concurrent DB reads | Single-flight, lock, TTL jitter, refresh-ahead |
| Redis is unavailable | All requests become misses | Explicit fail-open/closed, DB protection |
| Invalidation event is duplicated | Repeated eviction | Idempotent consumer |
| Invalidation event arrives out of order | Old data may overwrite newer cache | Version checks; prefer eviction over blind update |
| Cache is cold after deployment | Database load spike | Warm-up, gradual traffic, concurrency limits |
| Negative cache survives record creation | Newly created data appears missing | Short TTL or explicit invalidation |

## 13. Hands-on Redis CLI lab

Start Redis:

```powershell
docker run --name redis-caching-lab -p 6379:6379 -d redis:7.4-alpine
docker exec -it redis-caching-lab redis-cli
```

Run the command examples in `examples/cache-invalidation.redis`.

Remove the container when finished:

```powershell
docker rm -f redis-caching-lab
```

## 14. Design exercise

Design caching for a banking customer-profile API with:
- 5,000 read requests/second at peak.
- 300 profile updates/second.
- A business-defined maximum staleness requirement.
- PostgreSQL as the source of truth.
- Redis deployed as a highly available service.

Document:
1. Selected cache pattern and why.
2. Key/value schema and TTL.
3. Write/update and invalidation sequence.
4. Outbox/event delivery and idempotency.
5. Stampede and cold-start protection.
6. Redis outage behavior and database protection.
7. Metrics, SLOs, and alerts.
8. Consistency limitations and residual risks.

Treat the traffic numbers as exercise assumptions, not production sizing conclusions.

## 15. Interview questions

1. Explain cache-aside and read-through.
2. What is the difference between write-through and write-behind?
3. Why is cache invalidation difficult?
4. How can a database commit succeed while cache invalidation fails?
5. How does the transactional outbox pattern help?
6. What is a cache stampede, and how do you prevent it?
7. What is cache penetration?
8. How does TTL jitter help?
9. How would you handle a hot key?
10. Why is Redis Pub/Sub not sufficient for critical invalidation?
11. How can versioned cache keys help?
12. What is your strategy when Redis is unavailable?

## Further reading

- Redis client-side caching: https://redis.io/docs/latest/develop/clients/client-side-caching/
- Redis key expiration: https://redis.io/docs/latest/develop/use/keyspace/
- Redis commands: https://redis.io/docs/latest/commands/

## License

MIT. Copyright (c) Ramu Boya.
