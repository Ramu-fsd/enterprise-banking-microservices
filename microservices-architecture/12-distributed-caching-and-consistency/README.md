# 12 - Distributed Caching and Consistency

## 1. Purpose

Caching stores data closer to the consumer to reduce latency, database load, or repeated computation. A distributed cache such as Redis lets multiple application instances share cached data.

Caching is an optimization, not the authoritative source of financial truth. For banking systems, a cache may accelerate customer views, reference data, and idempotency lookups, but critical balance, authorization, and ledger decisions must follow the authoritative data and consistency model.

## 2. Cache placement patterns

Common cache locations:
- Browser or mobile client cache.
- CDN / edge cache for static or safely cacheable HTTP responses.
- Application-local in-memory cache.
- Distributed cache such as Redis.
- Database buffer/cache layers.

Each layer has different invalidation, freshness, security, and observability behavior. More layers can reduce latency but make stale-data behavior harder to reason about.

```mermaid
flowchart LR
    C[Client] --> E[CDN / Edge Cache]
    E --> A[Application Service]
    A --> L1[Local Cache]
    L1 --> R[(Redis Distributed Cache)]
    R --> DB[(Authoritative Database)]
```

Define the cache key, owner, TTL, invalidation strategy, and acceptable staleness for every cached data set.

## 3. Common caching patterns

### Cache-aside (lazy loading)

The application checks the cache first. On a miss, it loads from the database, stores the result, and returns it.

```mermaid
sequenceDiagram
    participant A as Application
    participant C as Redis
    participant D as Database
    A->>C: GET account-summary:123
    C-->>A: Cache miss
    A->>D: SELECT summary
    D-->>A: Result
    A->>C: SET key value EX 60
    A-->>A: Return result
```

Advantages:
- Simple and widely used.
- Only requested data is loaded.
- Cache failure can often fall back to the database, subject to capacity protection.

Risks:
- Cache miss adds database latency.
- Concurrent misses can create a cache stampede.
- Data can become stale until invalidated or expired.

### Read-through

The cache abstraction loads missing data from the data source automatically. The application interacts with the cache as the read interface.

### Write-through

A write updates the cache and backing store as part of the cache/write path. Exact atomicity depends on the implementation; do not assume Redis and a relational database share one transaction.

### Write-behind / write-back

The application writes to the cache and the cache asynchronously persists changes to the backing store. This can improve write latency but introduces durability, ordering, and data-loss risks. It is generally inappropriate as the only persistence path for critical financial records.

### Refresh-ahead

Frequently accessed values are refreshed before expiry. This can reduce misses but requires refresh scheduling, jitter, and protection against unnecessary refresh load.

## 4. Cache-aside update and invalidation

A common update sequence is:
1. Commit the authoritative database change.
2. Invalidate the corresponding cache key.
3. On the next read, repopulate from the database.

Do not update the cache before the database commit; a failed database transaction could leave an incorrect cached value.

There is still a race: a reader may load old data before the write commits and repopulate the cache after invalidation. Mitigations include:
- Versioned cache values or generation keys.
- Transactional outbox events to invalidate/update cache.
- Short TTLs as a safety bound.
- Read-through consistency checks for critical operations.
- Single-flight loading to reduce concurrent misses.

Cache invalidation is a distributed consistency problem. Document the expected stale window and recovery behavior.

## 5. TTL, eviction, and cache capacity

- **TTL:** maximum intended lifetime of a cache entry.
- **Eviction:** removal when memory pressure or policy requires it.
- **Expiration:** removal when TTL elapses; actual physical removal timing depends on the implementation.
- **Cache warming:** preloading frequently needed entries before traffic or after restart.

Redis eviction policies commonly include:
- `noeviction`
- `allkeys-lru`
- `allkeys-lfu`
- `volatile-lru`
- `volatile-lfu`
- `allkeys-random`
- `volatile-random`
- `volatile-ttl`

Select based on workload and failure semantics. `noeviction` can cause writes to fail when memory is exhausted. An eviction policy can remove data that an application expected to remain cached. Monitor memory, evictions, expirations, hit ratio, and rejected writes.

Use TTL jitter to avoid many keys expiring at the same instant:

```text
effectiveTTL = baseTTL + random(0, jitterWindow)
```

## 6. Cache stampede, penetration, and avalanche

### Stampede / thundering herd

Many requests miss the same popular key and simultaneously query the database.

Mitigations:
- Single-flight request coalescing.
- Per-key distributed lock where justified.
- Refresh-ahead.
- Stale-while-revalidate for data that may safely be served stale.
- TTL jitter.

### Cache penetration

Requests repeatedly query keys that do not exist, bypassing the cache.

Mitigations:
- Short-lived negative caching for safe not-found results.
- Input validation.
- Bloom filters for suitable large key sets.
- Rate limiting and abuse controls.

### Cache avalanche

Many keys expire together or the cache becomes unavailable, creating a surge against the database.

Mitigations:
- TTL randomization.
- Staggered warming.
- Bounded concurrency and admission control.
- Database capacity headroom.
- Graceful degradation and circuit breaking.
- Avoid synchronized deployments that flush all caches at once.

## 7. Redis data structures and use cases

| Redis structure | Example use |
|---|---|
| String | Cached value, counter, token metadata |
| Hash | Compact object fields |
| List | Simple queue-like data where semantics fit |
| Set | Unique membership |
| Sorted set | Leaderboard, time/rank index |
| Stream | Append-oriented event/message use cases |
| Bitmap / HyperLogLog | Compact analytics and approximate counting |
| Geospatial | Location lookup use cases |

Choose data structures based on access patterns and operational requirements. Redis data structures do not automatically provide a durable business ledger.

## 8. Distributed locks

A distributed lock can coordinate work across multiple application instances, but it is not a substitute for database constraints or transaction isolation.

A basic lease-based lock design needs:
- A unique random lock token per acquisition.
- Atomic acquisition with an expiry.
- Release only if the stored token still matches.
- A bounded lease duration.
- A strategy for long-running work and lease renewal.
- Protection against a paused process continuing after its lease expires.

Example conceptual Redis acquisition:

```text
SET lock:rebuild:account-index <unique-token> NX PX 10000
```

Release must compare the token and delete atomically (for example, using a Lua script). Never use an unconditional `DEL lock:key`, because an expired lock may have been acquired by another owner.

### Fencing tokens

For operations where a stale lock holder could still write, use monotonically increasing fencing tokens and make the protected resource reject older tokens. A lease alone cannot stop a paused process from resuming after expiration.

For critical financial invariants, prefer database uniqueness, row/version checks, or other authoritative concurrency controls. Use distributed locks only when the use case truly requires cross-instance coordination.

## 9. Cache consistency models

| Model | Meaning | Typical use |
|---|---|---|
| Strong consistency | Reads observe the latest committed value under the defined system model | Critical authoritative decisions |
| Eventual consistency | Replicas/caches converge after updates stop | Dashboards and projections |
| Read-your-writes | A client sees its own successful update on subsequent reads | User-facing update confirmation |
| Monotonic reads | A client does not move backward to an older value | Session-oriented views |
| Bounded staleness | Data may lag but within a defined bound | Some operational views |

The exact guarantees depend on the database, cache, replication topology, and application protocol. Do not describe Redis as providing strong consistency for an application merely because it is a single primary instance.

## 10. Banking cache design

Possible safe candidates, subject to explicit freshness and authorization requirements:
- Product and fee reference data.
- Branch and routing metadata.
- Static configuration that is not secret.
- Customer dashboard summaries with visible freshness.
- Read-only search results.
- Short-lived idempotency response records, with durable authoritative storage where required.

Use caution or avoid cache as the decision source for:
- Available balance during a debit.
- Ledger posting and accounting invariants.
- Payment authorization decisions.
- Account freeze or sanctions status where stale data could cause harm.
- One-time security and authorization decisions.

Example architecture:

```mermaid
flowchart TB
    U[Customer UI] --> API[Account Query API]
    API --> R[(Redis: dashboard summary)]
    R -->|Miss| DB[(Account Read Store)]
    DB --> API
    API --> U
    PAY[Payment Command Service] --> CORE[(Authoritative Account / Ledger)]
    PAY -.->|Invalidate or publish version event| R
```

The payment command path must validate against authoritative state. The dashboard cache is a convenience view, not the source of truth.

## 11. Spring Boot and Redis integration

Typical Spring Boot dependencies include Spring Data Redis and a Redis client selected by the application. Let the Spring Boot dependency management or an approved BOM control compatible versions.

Illustrative configuration:

```yaml
spring:
  data:
    redis:
      host: redis.internal
      port: 6379
      timeout: 2s
```

Illustrative cache configuration:

```java
@Configuration
@EnableCaching
class CacheConfiguration {

    @Bean
    RedisCacheConfiguration redisCacheConfiguration() {
        return RedisCacheConfiguration.defaultCacheConfig()
            .entryTtl(Duration.ofSeconds(60))
            .disableCachingNullValues();
    }
}
```

Illustrative service:

```java
@Service
@RequiredArgsConstructor
class ProductCatalogService {

    private final ProductRepository repository;

    @Cacheable(cacheNames = "product-catalog", key = "#productId")
    public Product findById(String productId) {
        return repository.findById(productId)
            .orElseThrow(() -> new ProductNotFoundException(productId));
    }

    @CacheEvict(cacheNames = "product-catalog", key = "#product.id")
    public Product update(Product product) {
        return repository.save(product);
    }
}
```

Important:
- `@Cacheable` and `@CacheEvict` behavior depends on Spring proxy invocation; self-invocation can bypass caching advice.
- Eviction should occur after a successful authoritative update.
- Define serialization explicitly and avoid unsafe polymorphic deserialization.
- Do not cache entities with lazy ORM relationships without understanding serialization and session behavior.
- Avoid caching secrets, tokens, or sensitive personal data by default.
- Use connection, command, and pool timeouts.
- Test cache outage and stale-data behavior.
- Annotation-based cache eviction does not solve cross-service invalidation by itself.

## 12. Cache outage and graceful degradation

Decide per cache:
- Is cache required for correctness or only performance?
- Can the application bypass cache and read the database?
- What database load occurs if every instance bypasses cache?
- Should the service reject or shed load rather than overload the database?
- Is stale data acceptable for this endpoint?
- How are cache recovery and warming performed?
- How are Redis failover and client reconnection handled?

A cache outage can become a database outage if the system has no fallback capacity or admission control. Test this scenario rather than assuming cache bypass is always safe.

## 13. Observability and NFRs

Monitor:
- Cache hit and miss ratio by cache name.
- Command latency p50/p95/p99.
- Redis connection count and pool wait time.
- Memory usage, fragmentation, evictions, and rejected writes.
- Key count and keyspace growth.
- Expiration rate and hot keys.
- Replication lag and failover events where applicable.
- Cache load duration and database fallback rate.
- Invalidation event lag and stale-value incidents.

Define freshness SLOs per data set. A global hit ratio can hide a critical cache with poor performance or stale values.

## 14. Anti-patterns

- **Cache as source of truth:** rely on cached balance or ledger state for financial decisions.
- **No invalidation design:** assume TTL alone meets freshness needs.
- **Cache everything:** add complexity and stale-data risk without measurable benefit.
- **Unbounded key growth:** no TTL, capacity, or cardinality controls.
- **Synchronized TTLs:** many hot keys expire simultaneously.
- **Unsafe distributed lock:** unconditional release or no fencing for stale holders.
- **Unbounded cache bypass:** Redis outage overloads the database.
- **Insecure serialization:** deserialize untrusted or unsafe polymorphic payloads.
- **No tenant/user key isolation:** one user's cached response can leak to another.
- **No cache metrics:** use hit ratio alone without latency, evictions, and freshness.

## 15. Architecture decision record exercise

Create an ADR for Redis caching in a banking platform.

Include:
- Data sets selected for caching and explicit exclusions.
- Cache key naming, tenant/user isolation, and serialization.
- Pattern: cache-aside, read-through, write-through, or refresh-ahead.
- TTL, jitter, eviction, and capacity policy.
- Invalidation and outbox/event strategy.
- Acceptable staleness and read-your-writes behavior.
- Cache outage and database protection plan.
- Distributed lock/fencing need, if any.
- Security, encryption, access control, and data retention.
- Metrics, SLOs, failover, and recovery tests.

## 16. Hands-on exercises

1. Add Redis to a local Spring Boot application using Docker Compose.
2. Implement cache-aside for product/reference data.
3. Add TTL and TTL jitter.
4. Invalidate cache after a successful database update.
5. Simulate a concurrent cache miss and implement request coalescing.
6. Compare negative caching with a Bloom filter for a high-volume lookup scenario.
7. Implement safe token-based lock acquisition and compare-and-delete release.
8. Demonstrate why a stale lock holder needs fencing for protected writes.
9. Stop Redis and measure database fallback load.
10. Build metrics for hit ratio, p95 latency, evictions, and invalidation lag.

## 17. Architect-level interview questions

1. What is cache-aside and how does it differ from read-through?
2. Compare write-through and write-behind.
3. How do you handle cache invalidation after a database update?
4. What is a cache stampede and how do you prevent it?
5. Explain cache penetration and cache avalanche.
6. How do TTL and eviction differ?
7. Which Redis eviction policy would you choose and why?
8. How do you design a safe distributed lock?
9. Why is a lease alone insufficient for some distributed-lock use cases?
10. What is a fencing token?
11. Which banking data should not be trusted from cache?
12. How do you prevent a Redis outage from overwhelming the database?
13. How do you ensure tenant isolation in cache keys?
14. How would you measure cache freshness and invalidation lag?
15. When would you avoid Redis entirely?

## 18. Suggested interview answer

**Question: How would you use Redis in a high-volume banking microservices platform?**

“I would first classify data by its consistency and freshness requirements. Redis is useful for reference data, product metadata, and customer-facing read summaries where a bounded stale window is acceptable. I would use cache-aside or refresh-ahead based on access patterns, define TTL with jitter, and invalidate after successful authoritative updates, potentially using an outbox-driven event.

I would not use a cached balance as the source for a debit decision or treat cache availability as a financial correctness guarantee. Payment and ledger commands would validate against authoritative data with database-level concurrency controls. Cache keys would include the appropriate tenant or security scope, and serialization and access controls would be reviewed.

Operationally, I would monitor hit/miss ratio, latency, memory, evictions, hot keys, invalidation lag, and database fallback load. I would test Redis outage and failover to ensure the database is protected by bounded concurrency and load shedding. I would introduce distributed locks only for a justified coordination problem and use fencing or authoritative version checks where stale lock holders could cause damage.”

## 19. Completion criteria

- [ ] Cache candidates and authoritative data sources are explicitly classified.
- [ ] Cache pattern and invalidation strategy are documented.
- [ ] TTL, jitter, eviction, and capacity are defined.
- [ ] Stampede, penetration, and avalanche risks are mitigated.
- [ ] Cache keys enforce tenant and user isolation.
- [ ] Distributed locks use safe ownership and release semantics.
- [ ] Critical financial decisions do not depend on stale cache values.
- [ ] Cache outage does not overwhelm the database.
- [ ] Freshness, latency, hit ratio, and failure metrics are monitored.
- [ ] Security, retention, and serialization risks are addressed.
