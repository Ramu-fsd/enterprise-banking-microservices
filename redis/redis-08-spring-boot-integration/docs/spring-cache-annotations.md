# Spring Cache Annotation Guide

| Annotation | Behavior | Example use |
|---|---|---|
| `@Cacheable` | Reads cache first; invokes method on cache miss and stores result | Customer profile lookup |
| `@CachePut` | Always invokes method and stores the returned value | Update customer profile and refresh cache |
| `@CacheEvict` | Removes an entry or all entries from a cache | Explicit invalidation after a change |

## Important details

- Cache annotations are applied through Spring's proxy mechanism in the common proxy-based configuration.
- Self-invocation within the same bean may bypass proxy interception.
- Choose cache keys carefully; avoid accidental collisions across tenants or data domains.
- Configure TTL and serialization intentionally.
- Null caching is disabled in this example.
- A cache annotation does not make a database update and Redis update one distributed atomic transaction.
- For cross-service invalidation, consider durable event delivery (for example, an outbox) and idempotent consumers.
