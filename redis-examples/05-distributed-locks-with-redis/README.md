# Section 05 — Distributed Locks with Redis

**Java 21 · Spring Boot 3.5.7 · Spring Data Redis · Redis 7**

A practical Redis-based lease lock implementation for coordinating work such as a scheduled payment reconciliation or settlement batch.

## What this section demonstrates

- Atomic lock acquisition using Redis `SET key token NX PX`.
- A unique UUID owner token for every acquisition.
- Safe release using Lua compare-and-delete (a client cannot delete another owner's lock).
- Safe lease renewal using Lua compare-and-`PEXPIRE`.
- Lease expiry so a crashed process does not hold a lock forever.
- API endpoints and unit tests for acquisition/contention/validation.

## Architecture

```text
Worker A ── acquire(resource) ──┐
                                ▼
                         Redis SET NX PX
                                │
                    ┌───────────┴───────────┐
                    ▼                       ▼
               Lock granted             Lock busy
                    │
             Work within lease
                    │
          Lua compare token + DEL
                    ▼
               Lock released
```

The Redis key is `lock:{resource}` and its value is a random owner token. The TTL is the lease duration.

## Run on Windows PowerShell

From this section directory:

```powershell
docker compose up -d
mvn clean test
mvn spring-boot:run
```

Application: `http://localhost:8095`

Build a runnable JAR and Docker image:

```powershell
mvn clean package
docker build -t redis-distributed-locks:1.0.0 .
```

## API examples

Acquire a 15-second lease:

```powershell
$lock = Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8095/api/locks/payment-reconciliation?leaseMillis=15000"

$lock
```

If acquired, save the returned `ownerToken`. A second acquisition for the same resource should return `acquired: false` until release or expiry.

Renew the lease (only the current owner token can renew):

```powershell
$body = @{
  ownerToken = $lock.ownerToken
  leaseMillis = 15000
} | ConvertTo-Json

Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8095/api/locks/payment-reconciliation/renew" `
  -ContentType "application/json" -Body $body
```

Release the lock:

```powershell
$body = @{ ownerToken = $lock.ownerToken } | ConvertTo-Json

Invoke-RestMethod -Method Delete `
  -Uri "http://localhost:8095/api/locks/payment-reconciliation" `
  -ContentType "application/json" -Body $body
```

## Important correctness considerations

1. **Never release by key alone.** The owner token prevents an old process from deleting a lock that expired and was acquired by another process.
2. **A lease can expire while work is still running.** A paused or slow worker may continue after another worker acquires the lock.
3. **Use fencing tokens for stronger protection.** A monotonically increasing fencing token should be checked by the protected resource (for example, in a database conditional update). This sample does not implement fencing tokens.
4. **Keep critical financial correctness in the database.** Use unique constraints, optimistic version checks, idempotency keys, and conditional state transitions. A Redis lock is coordination, not the source of truth.
5. **Redis failover is not a consensus protocol.** Replication is asynchronous in common Redis deployments; failover can create edge cases. Evaluate the failure model before using a Redis lock for correctness-critical work.
6. **Choose lease and renewal policy carefully.** A short lease risks expiry during legitimate work; a long lease delays recovery after a crash. Renewal should be bounded and monitored.
7. **Avoid lock reentrancy assumptions.** This sample is not a reentrant lock and does not automatically release locks if a client process exits.

## Banking/fintech scenarios

- Prevent two scheduler instances from starting the same reconciliation run.
- Coordinate a single active batch for a business date.
- Avoid duplicate execution of a non-idempotent maintenance task (while still enforcing idempotency at the data layer).

Do not use this lock as the only protection against duplicate payment posting or settlement updates.

## Tests and scope

The unit tests mock Redis and validate the service's acquisition behavior and input validation. They do not replace integration tests against a real Redis instance. Add Testcontainers-based integration tests before production use.

## Relationship to the distributed-systems module

The broader concepts of distributed locking and leader election are covered in the separate `distributed-systems` learning area. This section focuses on the Redis-specific implementation. A lock coordinates access to a resource; leader election selects a coordinator. They are related but not interchangeable.

## Interview questions

1. Why is `SET NX PX` safer than separate `SETNX` and `EXPIRE` commands?
2. Why must a lock have a unique owner token?
3. Why should release and renewal use Lua scripts?
4. What happens if the worker pauses beyond its lease?
5. What is a fencing token, and where should it be validated?
6. Why is a Redis lock not a replacement for database constraints or idempotency?
7. How do Redis replication and failover affect lock guarantees?

## License

MIT. Copyright (c) Ramu Boya.
