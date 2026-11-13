# 03 — Consistency Models

**Author:** Ramu Boya  
**Java:** 21  
**Spring Boot:** 3.5.7

## Objective

Explore common consistency guarantees and how they affect a banking application when data is updated and read through different service paths.

## Models covered

1. **Strong consistency / linearizable read:** a read reflects the latest completed write in the modeled system.
2. **Eventual consistency:** replicas may temporarily differ but converge after updates propagate.
3. **Read-your-writes:** a client that has written data can subsequently read its own update.
4. **Monotonic reads:** a client should not observe an older version after it has already observed a newer version.
5. **Version-based stale-read detection:** responses expose versions so clients can reason about freshness.

Terminology matters: guarantees are defined by the system's consistency contract, not merely by whether a database is called relational or NoSQL.

## Project scenario

A banking customer updates a contact preference. The primary profile store accepts the update; a read replica receives the change after a configurable propagation delay.

The demo provides:
- Primary read: always returns the current primary version.
- Replica read: can return an older version until replication catches up.
- Session-aware read: uses the caller's minimum observed version to avoid moving backwards.
- A manual replication endpoint for deterministic learning and tests.

This is a single-process simulation of logical primary/replica state, not a real database replication implementation.

## Run

```powershell
mvn spring-boot:run
```

Port: `8084`

## APIs

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/profiles/{customerId}/primary` | Read current primary value |
| GET | `/api/profiles/{customerId}/replica` | Read potentially stale replica |
| PUT | `/api/profiles/{customerId}` | Update profile on primary |
| POST | `/api/replication/sync` | Copy primary state to replica |
| GET | `/api/profiles/{customerId}/session?minVersion=2` | Enforce read-your-writes / minimum version |

## Try it with PowerShell

Read the primary profile:

```powershell
Invoke-RestMethod http://localhost:8084/api/profiles/CUST-1001/primary
```

Update the profile:

```powershell
$body = @{
  email = "customer.new@example.com"
  marketingOptIn = $false
} | ConvertTo-Json

Invoke-RestMethod -Method Put `
  -Uri http://localhost:8084/api/profiles/CUST-1001 `
  -ContentType "application/json" -Body $body
```

Read the replica before synchronization. It may still show the old value:

```powershell
Invoke-RestMethod http://localhost:8084/api/profiles/CUST-1001/replica
```

Synchronize the replica:

```powershell
Invoke-RestMethod -Method Post http://localhost:8084/api/replication/sync
```

Read again:

```powershell
Invoke-RestMethod http://localhost:8084/api/profiles/CUST-1001/replica
```

Use the version from the update response for a session-aware read:

```powershell
Invoke-RestMethod `
  "http://localhost:8084/api/profiles/CUST-1001/session?minVersion=2"
```

If the replica has not reached the requested version, the endpoint returns HTTP 503 rather than silently returning an older value.

## Architect discussion

- Which read paths can safely use a replica?
- How can a UI provide read-your-writes behavior after a profile update?
- Why does a version number help detect stale data?
- What does monotonic-read consistency mean for a user session?
- How would you implement these guarantees across multiple application instances?
- What are the trade-offs of waiting for replica catch-up versus returning a stale value?

## Banking examples

- Customer profile preferences: eventual consistency may be acceptable for non-critical read paths.
- Account debit authorization: must enforce the authoritative balance and transaction invariants; a stale replica must not authorize a debit.
- Transaction history: the UI may display a recently submitted transaction as pending until the read model catches up, with clear status and timestamps.

## Test

```powershell
mvn test
```

## Limitations

This project stores primary and replica snapshots in memory within one JVM. It demonstrates API-level behavior and version checks; it does not implement a distributed database, consensus, durable replication log, or cross-region consistency protocol.
