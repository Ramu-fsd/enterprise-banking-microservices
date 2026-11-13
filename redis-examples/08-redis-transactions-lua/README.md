# Section 08 — Redis Transactions and Lua Scripting

**Java 21 · Spring Boot 3.5.7 · Spring Data Redis · Redis 7**

This module demonstrates atomic inventory reservation using a Redis Lua script and explains where Redis transactions fit.

## Learning objectives

- Understand `MULTI`, `EXEC`, `DISCARD`, and `WATCH`.
- Understand optimistic concurrency with `WATCH`.
- Understand why a sequence of independent Redis commands can race.
- Execute a Lua script atomically with `EVAL` semantics.
- Apply atomic validation-and-decrement to a simple inventory reservation.
- Recognize Redis atomicity versus database transaction guarantees.

## Why atomicity matters

A naïve implementation might:

1. Read available inventory.
2. Compare it with the requested quantity.
3. Decrement inventory.

Two concurrent requests can both read the same available quantity and both decide they can reserve it. A Lua script performs the read, validation, and decrement as one atomic Redis operation, preventing this interleaving on the Redis server.

## Architecture

```text
Client reservation request
          |
          v
Spring Boot service
          |
          | EVAL Lua script
          v
Redis executes script atomically
   |                    |
available >= qty    available < qty
   |                    |
DECRBY quantity      no mutation
   |                    |
reserved=true       reserved=false
```

## Run on Windows PowerShell

```powershell
docker compose up -d
mvn clean test
mvn spring-boot:run
```

Application: `http://localhost:8098`

## API walkthrough

Initialize available inventory:

```powershell
Invoke-RestMethod -Method Put `
  -Uri "http://localhost:8098/api/inventory/SKU-100/available?quantity=10"
```

Reserve three units:

```powershell
$body = @{ quantity = 3 } | ConvertTo-Json

Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8098/api/inventory/SKU-100/reserve" `
  -ContentType "application/json" -Body $body
```

Try reserving more than the remaining quantity to see the rejected reservation.

## Redis CLI: transactions

Connect:

```powershell
docker exec -it redis-transactions redis-cli
```

Basic transaction:

```text
MULTI
SET demo:account:A 100
INCR demo:transaction-count
EXEC
```

Discard a queued transaction:

```text
MULTI
SET demo:key value
DISCARD
```

Optimistic concurrency using `WATCH` (interactive CLI illustration):

```text
WATCH demo:account:A
GET demo:account:A
MULTI
DECRBY demo:account:A 10
EXEC
```

If another client changes a watched key before `EXEC`, Redis aborts the transaction (`EXEC` returns a null result). The application must retry the read/compute/write flow when appropriate.

## Transactions vs Lua scripts

| Aspect | MULTI/EXEC + WATCH | Lua script |
|---|---|---|
| Execution | Queued commands execute sequentially at EXEC | Script runs atomically on Redis |
| Conditional logic | Client may need WATCH/retry | Logic runs server-side |
| Network round trips | Often multiple | Usually one invocation |
| Best fit | Grouping commands; optimistic concurrency | Compact read-check-write logic |
| Failure handling | WATCH conflict requires retry | Script errors need explicit handling |

Redis transactions do not provide relational database rollback semantics. Commands queued in `MULTI` execute at `EXEC`; a runtime error in one command does not roll back other commands in the transaction.

## Important banking/fintech cautions

- Redis atomicity applies to the Redis operation, not to a combined Redis + SQL database transaction.
- Do not treat this sample's inventory counter as the authoritative ledger for money or settlement balances.
- For financial state changes, use a transactional database, durable idempotency keys, unique constraints, and explicit state transitions.
- If coordinating updates across Redis and a database, design an outbox/saga or another recovery strategy; there is no implicit distributed transaction.
- Validate numeric bounds and key ownership. Lua scripts should be short and bounded because they block other Redis command execution while running.
- In Redis Cluster, all keys touched by a multi-key script/transaction must be in the same hash slot. The example uses a hash tag `{sku}` in its key pattern to make a future same-SKU multi-key operation slot-compatible.

## Production improvements

1. Add integration tests against Redis, including concurrent reservation requests.
2. Add idempotency per reservation request so client retries cannot reserve twice.
3. Persist authoritative inventory and reservation state in a transactional database.
4. Add compensation/reconciliation for partial cross-system workflows.
5. Set limits for script inputs and execution time; monitor Redis latency.
6. Define Redis persistence, replication, backup, and recovery objectives.

## Interview questions

1. What do `MULTI`, `EXEC`, and `DISCARD` do?
2. How does `WATCH` implement optimistic locking?
3. Does Redis `MULTI/EXEC` support rollback?
4. Why can Lua prevent a read-check-write race?
5. Are Lua scripts atomic? What is the operational trade-off?
6. Can one Redis transaction atomically update Redis and PostgreSQL?
7. What is the Redis Cluster hash-slot constraint for multi-key operations?

## Scope note

The demo initializes and reserves an inventory counter in Redis. It is a concurrency/atomicity exercise, not a production inventory or financial ledger. The tests mock Redis command execution; they do not test real Redis concurrency.

## License

MIT. Copyright (c) Ramu Boya.
