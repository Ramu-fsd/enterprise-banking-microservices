# 01 — Redis Fundamentals and Architecture

**Learning area:** Redis  
**Level:** Beginner to intermediate  
**Focus:** Core concepts, architecture, data model, command execution, and banking/fintech use cases

## Learning outcomes

After completing this section, you should be able to:

1. Explain what Redis is and when it is a good architectural choice.
2. Describe Redis's in-memory data model and key/value access model.
3. Select an appropriate Redis data structure for a use case.
4. Explain the request path from a Spring Boot service to Redis.
5. Distinguish cache, database, message broker, and coordination use cases.
6. Discuss Redis persistence, replication, high availability, and clustering at a conceptual level.
7. Identify situations where Redis should not be the system of record.

## 1. What is Redis?

Redis is an in-memory data store that exposes data structures through commands. It is commonly used for low-latency access patterns such as caching, counters, short-lived state, rate limiting, and coordination.

Redis is often described as a key-value store, but its values can be richer data structures rather than only strings.

Typical characteristics:

- Data is served primarily from memory.
- Commands operate on keys and their associated values.
- Many individual commands are atomic.
- Optional persistence can write data to disk.
- Replication and clustering support availability and scale-out designs.
- TTLs allow keys to expire automatically.

Redis is not automatically a replacement for a relational database. Choose it based on access patterns, durability requirements, consistency expectations, operational capability, and cost.

## 2. Redis architecture and request flow

```text
Spring Boot / Java Service
          |
          | Redis client connection
          v
     Redis Server
          |
          +---- Keyspace
          |       |
          |       +-- String
          |       +-- Hash
          |       +-- List
          |       +-- Set
          |       +-- Sorted Set
          |       +-- Stream
          |
          +---- Expiration / eviction
          |
          +---- Persistence (optional configuration)
          |
          +---- Replication / Cluster (deployment topology)
```

A service sends a command through a Redis client. Redis processes the command and returns a response. The application should manage connection pooling, timeouts, error handling, and serialization deliberately.

## 3. Redis data structures

| Structure | What it represents | Example use |
|---|---|---|
| String | Binary-safe string or scalar value | Cache entry, counter, token metadata |
| Hash | Field-value map | Customer/session attributes |
| List | Ordered sequence | Simple queue-like workflows |
| Set | Unique unordered members | Tags, membership, deduplication sets |
| Sorted Set | Members ordered by score | Leaderboards, ranking, time-based indexes |
| Stream | Append-oriented log of entries | Retained event/work feed with consumer groups |
| Bitmap / bitfield | Bit-level operations | Compact flags and activity markers |
| HyperLogLog | Approximate cardinality | Approximate unique visitor counts |
| Geospatial | Coordinates and radius queries | Nearby-location lookup |

Choose a structure based on the commands and query patterns required. Do not choose a structure solely because its name resembles the business concept.

## 4. Keys and naming conventions

Use predictable, namespaced keys:

```text
customer:profile:CUST-1001
customer:session:SESSION-abc
payment:status:PAY-9001
rate-limit:client-42:2026110613
inventory:{SKU-100}:available
```

Recommended practices:

- Include a domain and entity type in the key.
- Use a consistent separator, commonly `:`.
- Avoid putting sensitive personal or payment data in key names.
- Keep keys bounded in length.
- Define TTL expectations for temporary data.
- Use Redis Cluster hash tags (`{...}`) only when related keys must share a hash slot.

## 5. TTL, expiration, and eviction

TTL (time to live) controls how long a key remains eligible to exist.

Examples:

```redis
SET customer:profile:CUST-1001 "{...}" EX 300
TTL customer:profile:CUST-1001
EXPIRE customer:profile:CUST-1001 300
PERSIST customer:profile:CUST-1001
```

Expiration and eviction are different:

- **Expiration:** a key reaches its configured TTL.
- **Eviction:** Redis removes keys under memory pressure according to the configured eviction policy.

A TTL is not a guarantee that a key will be physically removed at the exact millisecond it expires. Treat expired data as unavailable even if internal cleanup has not yet occurred.

## 6. Atomic commands and concurrency

Redis commands execute atomically at the command level. For example, `INCR` avoids the race that would occur if an application performed a separate read, increment, and write.

```redis
SET api:requests:client-42 0
INCR api:requests:client-42
INCRBY api:requests:client-42 5
```

Atomicity of an individual Redis command does not create a transaction across Redis and another database. Multi-command workflows may require transactions, Lua scripts, idempotency, or a durable database transaction depending on the requirement.

## 7. Persistence, replication, and clustering — overview

### Persistence

- **RDB snapshots:** point-in-time snapshots of the dataset.
- **AOF (Append Only File):** records write operations for replay, subject to configured fsync policy.
- Deployments may use one method or both, depending on recovery objectives.

### Replication and high availability

Redis replication provides primary/replica data copying. Sentinel can monitor a non-clustered Redis deployment and coordinate failover. Replication is generally asynchronous, so understand the potential data-loss window and failover behavior.

### Cluster and sharding

Redis Cluster partitions keyspace across multiple primaries and supports replicas for availability. Multi-key operations have hash-slot constraints: keys used together in a cluster operation generally need to map to the same slot.

These capabilities are not interchangeable: persistence protects against certain restart scenarios; replication provides copies; Sentinel coordinates failover; Cluster partitions the keyspace.

## 8. Where Redis fits in a banking/fintech architecture

| Use case | Redis role | Source of truth / guardrail |
|---|---|---|
| Customer profile reads | Cache-aside | Customer master database |
| Product/reference data | Cache | Authoritative configuration service/database |
| API rate limiting | Atomic counters / Lua | Security policy and gateway |
| Short-lived session metadata | Hashes with TTL | Identity provider |
| UI refresh notifications | Pub/Sub | Notification is best effort |
| Retained lightweight event feed | Streams | Define retention and recovery |
| Batch-job coordination | Lease lock | Use fencing/idempotency/database constraints |
| Account balance | Usually not authoritative | Ledger/account database remains source of truth |

**Financial correctness rule:** Never rely solely on a Redis cache, counter, lock, or transient Pub/Sub message to record a payment, ledger entry, or authoritative account balance.

## 9. When Redis may not be the right choice

Avoid using Redis as the primary store when the use case requires relational joins, complex ad-hoc queries, durable audit history, or strict financial transaction semantics that are better provided by a transactional database.

Also consider whether the operational cost of memory, replication, persistence, failover, and cache invalidation is justified by the latency or throughput benefit.

## 10. Hands-on Redis CLI lab

Start a local Redis container:

```powershell
docker run --name redis-fundamentals -p 6379:6379 -d redis:7.4-alpine
docker exec -it redis-fundamentals redis-cli
```

Run these commands inside `redis-cli`:

```redis
PING
SET customer:name:CUST-1001 "Asha"
GET customer:name:CUST-1001
HSET customer:profile:CUST-1001 name "Asha" tier "GOLD"
HGETALL customer:profile:CUST-1001
INCR api:counter:client-42
EXPIRE customer:profile:CUST-1001 300
TTL customer:profile:CUST-1001
TYPE customer:profile:CUST-1001
DBSIZE
```

Clean up the lab container when finished:

```powershell
docker rm -f redis-fundamentals
```

## 11. Interview questions

1. What is Redis, and why is it commonly used as a cache?
2. Is Redis only a key-value store?
3. What is the difference between a Redis Hash and a JSON document stored as a String?
4. What is the difference between expiration and eviction?
5. What does it mean when a Redis command is atomic?
6. How do RDB and AOF persistence differ?
7. What is the difference between replication, Sentinel, and Redis Cluster?
8. Does Redis replication guarantee zero data loss?
9. Why should Redis generally not be the source of truth for a bank ledger?
10. When would you choose Redis Streams instead of Pub/Sub?

## 12. Practical design exercise

Design a customer-profile read API for a digital banking application.

Your design should explain:

- Redis key format and value structure.
- Cache TTL and why you selected it.
- Cache miss behavior.
- How profile updates invalidate or refresh the cache.
- What happens when Redis is unavailable.
- How to protect the database during a cold-cache event.
- Which metrics and alerts you would add.
- Why the database remains authoritative.

Write your answer in `docs/customer-profile-cache-design.md` and include a sequence diagram.

## Further reading

- Redis command reference: https://redis.io/docs/latest/commands/
- Redis data types: https://redis.io/docs/latest/develop/data-types/
- Redis persistence: https://redis.io/docs/latest/operate/oss_and_stack/management/persistence/
- Redis replication: https://redis.io/docs/latest/operate/oss_and_stack/management/replication/
- Redis Cluster: https://redis.io/docs/latest/operate/oss_and_stack/management/scaling/

## License

MIT. Copyright (c) Ramu Boya.
