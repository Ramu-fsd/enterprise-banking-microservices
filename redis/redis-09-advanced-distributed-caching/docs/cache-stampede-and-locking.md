# Cache Stampede and Redis Locking

## Problem

When a popular cache entry expires, many concurrent requests can miss simultaneously and load the same record from the database. This is commonly called a cache stampede or thundering herd.

## Pattern used in this project

1. Read cache.
2. On miss, attempt a tokenized Redis lock with `SET NX PX`.
3. Lock owner rechecks cache.
4. One owner loads from the source and writes cache.
5. Owner releases only its own lock using compare-and-delete Lua.
6. Other callers wait for a bounded interval and retry.
7. A bounded fallback prevents indefinite waiting.

## Limitations

- A lock TTL that is too short can expire while the owner is still loading.
- A lock TTL that is too long delays recovery after a crashed owner.
- Waiting requests consume application threads in this simple example.
- Fallback reads can still create load if the lock holder is slow or fails.
- For strict correctness when coordinating writes, consider fencing tokens and enforce them at the protected resource.
- Do not use this cache lock as a financial transaction lock or ledger consistency mechanism.

## Alternatives

- Request coalescing within a process.
- Stale-while-revalidate.
- Probabilistic early refresh.
- Background refresh.
- Per-key concurrency limits.
- Database-side protection and admission control.
