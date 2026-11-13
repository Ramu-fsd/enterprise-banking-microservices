# Cache Failure Scenarios and Responses

## 1. Database update succeeds, cache invalidation fails

**Risk:** Stale data continues to be served.

**Controls:** Transactional outbox, retryable idempotent invalidation consumer, bounded TTL, version checks, and invalidation-lag alerts.

## 2. Many requests miss one key simultaneously

**Risk:** Cache stampede and database overload.

**Controls:** Request coalescing, TTL jitter, refresh-ahead, carefully scoped lease locks, and source-side concurrency limits.

## 3. Redis becomes unavailable

**Risk:** Cache misses shift traffic to the source database.

**Controls:** Per-operation fail-open/fail-closed policy, short timeouts, bounded retries, circuit breakers, bulkheads, load shedding, and database capacity headroom.

## 4. Duplicate or out-of-order invalidation events

**Risk:** Repeated work or stale values repopulated after newer values.

**Controls:** Idempotent consumers, source record versions, monotonic version checks, and prefer key eviction over blind cache writes when ordering cannot be guaranteed.

## 5. Cold cache after deployment or failover

**Risk:** Sudden increase in source reads.

**Controls:** Gradual traffic ramp, selective warm-up, request coalescing, concurrency limits, and monitoring of database saturation.

## 6. Negative cache hides a newly created record

**Risk:** A valid new record temporarily appears not found.

**Controls:** Short negative TTL, explicit invalidation on create, and business-appropriate not-found caching rules.
