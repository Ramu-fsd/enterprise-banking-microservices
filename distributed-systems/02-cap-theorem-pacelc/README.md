# 02 — CAP Theorem and PACELC

**Author:** Ramu Boya  
**Java:** 21  
**Spring Boot:** 3.5.7

## Objective

Understand distributed data-system trade-offs during a network partition and during normal operation. This module uses a small Spring Boot simulation; it is not a production distributed database.

## Concepts

### CAP theorem

When a network partition prevents nodes from communicating, a distributed data system must make a trade-off:

- **Consistency (C):** every successful read observes the latest successful write according to the system's consistency guarantee.
- **Availability (A):** every request to a non-failing node receives a non-error response, even if it cannot contain the latest data.
- **Partition tolerance (P):** the system continues operating despite communication loss between parts of the system.

CAP is specifically about behavior during a partition. It is not a general statement that a system can only ever have two of the three properties under all conditions.

### PACELC

PACELC extends the discussion:

- If there is a **Partition (P)**, choose between **Availability (A)** and **Consistency (C)**.
- Else (**E**, normal operation), choose between **Latency (L)** and **Consistency (C)**.

PACELC helps explain why consistency choices can affect latency even when the network is healthy.

## Project scenario

A banking account-balance view is replicated across two logical nodes:

- Node A is the preferred write node.
- Node B is a replica.
- A simulated partition toggle blocks synchronization from A to B.
- The `STRICT` policy rejects reads from a stale replica during partition.
- The `AVAILABLE` policy serves the last known replica value and marks it stale.

This demonstrates a trade-off, not a full CAP implementation. There is no real network partition, consensus protocol, durable storage, quorum, or distributed replication.

## Run

```powershell
mvn spring-boot:run
```

Application port: `8083`

## APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/cap/status` | Current primary/replica state |
| POST | `/api/cap/write` | Write a new account balance to primary |
| GET | `/api/cap/read?node=B&policy=STRICT` | Read from a node under a selected policy |
| POST | `/api/cap/partition?enabled=true` | Simulate communication loss |
| POST | `/api/cap/heal` | Restore communication and synchronize replica |

### Example sequence

1. Read the current state.
2. Write a new balance.
3. Enable the simulated partition.
4. Read from Node B with `STRICT`: request is rejected because replica is stale.
5. Read from Node B with `AVAILABLE`: last known balance is returned with `stale=true`.
6. Heal the partition and confirm Node B catches up.

PowerShell examples:

```powershell
Invoke-RestMethod http://localhost:8083/api/cap/status
```

```powershell
$body = @{ accountId = "ACCT-1001"; balance = 12500.00 } | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri http://localhost:8083/api/cap/write `
  -ContentType "application/json" -Body $body
```

```powershell
Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8083/api/cap/partition?enabled=true"
```

```powershell
Invoke-RestMethod "http://localhost:8083/api/cap/read?node=B&policy=STRICT"
Invoke-RestMethod "http://localhost:8083/api/cap/read?node=B&policy=AVAILABLE"
```

```powershell
Invoke-RestMethod -Method Post http://localhost:8083/api/cap/heal
```

## What to observe

| Condition | STRICT read from stale B | AVAILABLE read from stale B |
|---|---|---|
| Partition enabled | HTTP 503 | HTTP 200 with `stale=true` |
| Partition healed | HTTP 200 with latest value | HTTP 200 with latest value |

The API uses a process-local simulation, so restart resets all state.

## Architect-level discussion

- Which business operation can tolerate a stale read: a dashboard summary or a debit authorization?
- Which operations require a strongly consistent decision?
- Is rejecting a request always equivalent to being unavailable under the formal CAP definition? Discuss the request/response guarantee and failure model precisely.
- How do quorum reads/writes affect consistency and availability?
- What are the latency implications of synchronous replication?
- What does PACELC add to a CAP-only discussion?

## Banking design guidance

Do not make a single consistency choice for an entire banking platform. Choose per business invariant and operation. For example, a balance authorization or duplicate debit prevention generally needs stronger correctness controls than a non-critical analytical dashboard. A stale dashboard may be acceptable if it is clearly timestamped and reconciled.

## Test

```powershell
mvn test
```

## Limitations

This is an educational, single-process simulation of two logical replicas. It does not prove the behavior of a real distributed database and should not be described as a production CAP database implementation.
