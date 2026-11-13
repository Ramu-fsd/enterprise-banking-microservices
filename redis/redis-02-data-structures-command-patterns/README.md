# 02 — Redis Data Structures and Command Patterns

**Learning area:** Redis  
**Level:** Intermediate  
**Focus:** Choosing Redis structures, understanding command complexity, and applying command patterns to banking/fintech workloads

## Learning outcomes

By completing this project, you should be able to:

- Choose between Strings, Hashes, Lists, Sets, Sorted Sets, Streams, Bitmaps, HyperLogLog, and Geospatial indexes.
- Use common Redis commands and understand their behavior.
- Explain key design, TTL, atomic operations, and command complexity.
- Recognize anti-patterns such as `KEYS *`, unbounded collections, and large blocking operations.
- Map data structures to realistic banking/fintech scenarios.

## 1. Redis data structure selection guide

| Structure | Common commands | Typical fit | Important consideration |
|---|---|---|---|
| String | `GET`, `SET`, `MGET`, `INCR`, `EXPIRE` | Cache values, counters, flags | Values are opaque; serialize deliberately |
| Hash | `HSET`, `HGET`, `HGETALL`, `HINCRBY` | Customer/session attributes | Avoid huge hashes and unbounded field growth |
| List | `LPUSH`, `RPUSH`, `LRANGE`, `LPOP`, `RPOP` | Ordered collections, simple queues | Blocking/queue patterns need careful recovery |
| Set | `SADD`, `SREM`, `SISMEMBER`, `SINTER` | Unique membership, tags | Large set operations can be expensive |
| Sorted Set | `ZADD`, `ZRANGE`, `ZREVRANGE`, `ZRANK` | Ranking, priority and time indexes | Score precision and tie-breaking need design |
| Stream | `XADD`, `XREAD`, `XREADGROUP`, `XACK` | Retained event/work log | Retention, pending recovery, idempotency |
| Bitmap | `SETBIT`, `GETBIT`, `BITCOUNT` | Compact boolean flags | Indexes map to bit offsets |
| HyperLogLog | `PFADD`, `PFCOUNT`, `PFMERGE` | Approximate distinct counts | Approximate result, not exact membership |
| Geospatial | `GEOADD`, `GEOSEARCH` | Location proximity queries | Validate privacy and location data handling |

## 2. Strings — cache values and counters

Strings can store text, serialized JSON, or numeric values.

```redis
SET customer:profile:CUST-1001 "{\"name\":\"Asha\",\"tier\":\"GOLD\"}" EX 300
GET customer:profile:CUST-1001
MSET feature:payments:on true feature:offers:on false
MGET feature:payments:on feature:offers:on
INCR api:requests:client-42
INCRBY api:requests:client-42 10
```

Use `MGET`/`MSET` when multiple independent string keys can be fetched or written together. Do not assume these commands provide a transaction with a relational database.

## 3. Hashes — structured attributes

Hashes are useful when you want to update or read individual fields without rewriting a complete serialized object.

```redis
HSET customer:profile:CUST-1001 name "Asha" tier "GOLD" country "IN"
HGET customer:profile:CUST-1001 tier
HMGET customer:profile:CUST-1001 name tier
HGETALL customer:profile:CUST-1001
HINCRBY customer:profile:CUST-1001 loginCount 1
HDEL customer:profile:CUST-1001 country
```

Design fields with a clear schema and lifecycle. Avoid storing secrets such as passwords, PINs, OTPs, or full payment credentials in ordinary Redis hashes.

## 4. Lists — ordered collections

Lists preserve insertion order and support operations at both ends.

```redis
LPUSH notification:queue notification-1001
RPUSH notification:queue notification-1002
LRANGE notification:queue 0 -1
LPOP notification:queue
RPOP notification:queue
LLEN notification:queue
```

A Redis List can support simple queue patterns, but production work queues need explicit visibility timeout, retry, poison-message, and recovery design. For retained consumer-group workflows, evaluate Streams.

## 5. Sets — unique membership

Sets store unique members and support membership and set algebra.

```redis
SADD customer:CUST-1001:active-products savings current-account card
SISMEMBER customer:CUST-1001:active-products card
SMEMBERS customer:CUST-1001:active-products
SREM customer:CUST-1001:active-products card
SCARD customer:CUST-1001:active-products
```

Set operations:

```redis
SINTER campaign:eligible:customers campaign:premium:customers
SUNION segment:retail segment:business
SDIFF campaign:eligible:customers campaign:already-contacted
```

Be cautious with large set algebra operations because they can consume significant server time and memory.

## 6. Sorted Sets — ranking and priority

Sorted Sets associate each unique member with a numeric score.

```redis
ZADD branch:service:ranking 98 branch-HYD-01 91 branch-BLR-02 95 branch-MUM-03
ZREVRANGE branch:service:ranking 0 2 WITHSCORES
ZRANK branch:service:ranking branch-HYD-01
ZSCORE branch:service:ranking branch-HYD-01
ZINCRBY branch:service:ranking 2 branch-BLR-02
ZREM branch:service:ranking branch-MUM-03
```

Use cases include leaderboards, priority indexes, and time-ordered indexes (for example, epoch timestamps as scores). Define tie-breaking behavior and score precision.

## 7. Streams — retained event records

Streams provide append-oriented entries with IDs and consumer-group support.

```redis
XADD payments:events * paymentId PAY-1001 status AUTHORIZED amount 1250.50
XRANGE payments:events - +
XGROUP CREATE payments:events payment-workers 0 MKSTREAM
XREADGROUP GROUP payment-workers worker-1 COUNT 10 STREAMS payments:events >
XACK payments:events payment-workers 1730000000000-0
XPENDING payments:events payment-workers
```

The acknowledgement ID above is illustrative; in a real workflow, use the exact ID returned by Redis. Production consumers need pending-entry recovery, idempotent processing, retry limits, dead-letter handling, and retention planning.

## 8. Bitmaps — compact flags

```redis
SETBIT customer:login:2026-11 42 1
GETBIT customer:login:2026-11 42
BITCOUNT customer:login:2026-11
```

Bitmaps can represent compact boolean state, such as whether a customer was active on a given day. Define the mapping from customer identifier to bit offset and validate its range.

## 9. HyperLogLog — approximate cardinality

```redis
PFADD campaign:unique-visitors visitor-1 visitor-2 visitor-3
PFCOUNT campaign:unique-visitors
PFMERGE campaign:all-visitors campaign:unique-visitors campaign:other-visitors
```

HyperLogLog is useful when approximate distinct counts are sufficient. It cannot tell you whether a specific visitor is present and should not be used for exact financial counts.

## 10. Geospatial — location queries

```redis
GEOADD branches 78.4867 17.3850 HYD-01
GEOADD branches 77.5946 12.9716 BLR-01
GEOSEARCH branches FROMLONLAT 78.4867 17.3850 BYRADIUS 100 km WITHDIST
```

Use geospatial data only when the use case justifies it and privacy, consent, data minimization, and retention requirements are addressed.

## 11. Command complexity and production safety

Check command complexity in the Redis command reference before using a command at scale.

| Pattern | Guidance |
|---|---|
| `KEYS *` | Avoid on production keyspaces; use incremental `SCAN` |
| `HGETALL` | Appropriate for bounded hashes; avoid huge hashes |
| `SMEMBERS` | Can return a large set; consider `SSCAN` |
| `LRANGE key 0 -1` | Avoid for unbounded lists |
| `ZRANGE` | Bound result count and use pagination |
| `XREADGROUP` | Choose batch size and blocking duration deliberately |
| `DEL` large key | Consider `UNLINK` for asynchronous freeing where appropriate |
| Large Lua script | Keep short and bounded; scripts block other Redis command execution |

Use `SCAN`, `HSCAN`, `SSCAN`, and `ZSCAN` for incremental iteration. Iteration is not a consistent snapshot; account for duplicates and concurrent modifications in application logic.

## 12. Hands-on labs

Run Redis:

```powershell
docker run --name redis-data-structures -p 6379:6379 -d redis:7.4-alpine
docker exec -it redis-data-structures redis-cli
```

Execute the command labs in `labs/`:

1. `01-strings-and-counters.redis`
2. `02-hashes.redis`
3. `03-lists-and-sets.redis`
4. `04-sorted-sets.redis`
5. `05-streams.redis`
6. `06-bitmap-hll-geo.redis`

Stop and remove the lab container:

```powershell
docker rm -f redis-data-structures
```

## 13. Design exercise — choose the structure

For each scenario, choose a Redis structure and justify it:

- Customer profile cache with partial field updates.
- API request counter per client and time window.
- Top 100 branches ranked by service score.
- Unique customer membership in a campaign.
- Durable-ish payment event work feed with consumer groups.
- Approximate unique daily website visitors.
- Best-effort UI refresh notification.
- Short-lived customer session metadata.

For every choice, document key format, TTL/retention, expected cardinality, command complexity, and failure behavior.

## 14. Interview questions

1. When would you choose a Hash over a serialized String?
2. What is the difference between a Set and a Sorted Set?
3. How would you model a top-N leaderboard?
4. Why is `KEYS *` dangerous in production?
5. When would you use Streams instead of Lists?
6. What are the limitations of HyperLogLog?
7. How do Bitmaps map identifiers to offsets?
8. Why should large `HGETALL` or `SMEMBERS` calls be avoided?
9. What does a Redis Cluster hash tag do?
10. How would you select a Redis data structure for API rate limiting?

## Further reading

- Redis data types: https://redis.io/docs/latest/develop/data-types/
- Redis commands: https://redis.io/docs/latest/commands/
- Redis keyspace scanning: https://redis.io/docs/latest/commands/scan/
- Redis Streams: https://redis.io/docs/latest/develop/data-types/streams/

## License

MIT. Copyright (c) Ramu Boya.
