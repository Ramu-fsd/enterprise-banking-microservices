# 08 — Distributed Locking

**Java 21 · Spring Boot 3.5 · Redis · Lua · REST**

Learn how multiple service instances coordinate access to a shared resource using a Redis lease-based lock.

## Banking scenario

Two batch workers may attempt to settle the same payment batch at the same time. A process-local `synchronized` block is insufficient because each pod has its own JVM. A Redis lock coordinates contenders across application instances.

## Architecture

```mermaid
flowchart TD
 W1[Worker / Pod A] --> API[Spring Boot Lock Service]
 W2[Worker / Pod B] --> API
 API -->|SET key token NX PX lease| R[(Redis)]
 API -->|Lua compare-and-delete| R
 API -->|Lua compare-and-renew| R
 API --> B[Payment Batch Operation]
```

## Run locally (Windows PowerShell)

```powershell
cd D:\MY-DEVELOPMENT\07-microservices\distributed-systems\08-distributed-locking
docker compose up -d
mvn spring-boot:run
```

App: `http://localhost:8089`

## API examples

Acquire a 15-second lease:

```powershell
Invoke-RestMethod -Method Post "http://localhost:8089/api/locks/account-123?leaseMs=15000"
```

Use the returned `ownerToken` to renew:

```powershell
Invoke-RestMethod -Method Post "http://localhost:8089/api/locks/account-123/renew?ownerToken=<TOKEN>&leaseMs=20000"
```

Release only with the owner token:

```powershell
Invoke-RestMethod -Method Delete "http://localhost:8089/api/locks/account-123?ownerToken=<TOKEN>"
```

Execute the sample payment batch:

```powershell
Invoke-RestMethod -Method Post "http://localhost:8089/api/payment-batches/BATCH-9001/execute"
```

## Implementation details

- Acquire uses Redis `SET key token NX PX <lease-ms>` via Spring Data Redis `setIfAbsent(key, token, duration)`.
- A random UUID is the ownership token. Never release a lock using only `DEL key`.
- Release uses a Lua compare-and-delete script, so an expired lock reacquired by another owner is not accidentally deleted by the old owner.
- Renewal uses a Lua compare-and-`PEXPIRE` script; only the current owner can extend the lease.
- A lease bounds how long an abandoned lock can block progress.

## Critical limitations and production design

1. **Lease expiry does not stop a paused process.** A worker can pause beyond its lease and later resume while another worker owns the lock.
2. **Fencing tokens are needed for protected writes.** Use a monotonically increasing token from a strongly consistent coordinator and require the downstream resource/database to reject stale tokens. A random UUID is an ownership token, not a fencing token.
3. **Redis failover semantics matter.** A single Redis primary with asynchronous replication can lose a recently acknowledged lock during failover. Understand the guarantees and failure model before using this for money movement.
4. **Prefer database constraints for correctness.** Unique constraints, optimistic version checks, conditional updates, and transaction boundaries should protect financial invariants. A distributed lock is coordination, not a replacement for durable correctness.
5. **Keep critical sections short.** Set a lease based on measured work duration, renew only while ownership is valid, and handle renewal failure by stopping protected work.
6. **The sample batch service uses in-memory state.** It demonstrates lock acquisition flow only; it is not a durable payment settlement implementation.
7. **This starter does not implement fencing tokens or Redlock.** Do not describe it as a complete production-grade distributed lock solution.

## Tests

```powershell
mvn test
```

The unit test checks that release is ownership-guarded. It uses Mockito and does not require Redis.

## License

MIT — Copyright (c) 2026 Ramu Boya.
