# 09 — Leader Election and Coordination

**Java 21 · Spring Boot 3.5 · Redis · Leases · Scheduled coordination**

A practical learning module showing how multiple application replicas compete to become the active coordinator for a cluster task.

## Banking scenario

Several replicas may run a daily payment reconciliation scheduler. Running the same non-idempotent job on every pod can duplicate work. Leader election chooses one active coordinator for a named cluster while other replicas remain standby.

## Architecture

```mermaid
flowchart TD
 A[Pod A: node-a] --> S[Spring Boot Coordination Service]
 B[Pod B: node-b] --> S
 C[Pod C: node-c] --> S
 S -->|SET key nodeId NX EX lease| R[(Redis)]
 S -->|Renew / resign with owner check| R
 S --> J[Leader-only scheduled task]
```

## Run locally (Windows PowerShell)

```powershell
cd D:\MY-DEVELOPMENT\07-microservices\distributed-systems\09-leader-election-coordination
docker compose up -d
$env:NODE_ID = "node-a"
mvn spring-boot:run
```

App: `http://localhost:8090`

To simulate another node, open another terminal and use another port:

```powershell
$env:NODE_ID = "node-b"
$env:SERVER_PORT = "8091"
mvn spring-boot:run
```

For the second process, override Spring's port using `--server.port=8091`:

```powershell
mvn spring-boot:run "-Dspring-boot.run.arguments=--server.port=8091"
```

## API examples

Campaign to become leader:

```powershell
Invoke-RestMethod -Method Post "http://localhost:8090/api/clusters/payments/leader/campaign?nodeId=node-a&leaseSeconds=15"
```

Check current leader:

```powershell
Invoke-RestMethod "http://localhost:8090/api/clusters/payments/leader"
```

Renew the lease:

```powershell
Invoke-RestMethod -Method Post "http://localhost:8090/api/clusters/payments/leader/renew?nodeId=node-a&leaseSeconds=15"
```

Resign:

```powershell
Invoke-RestMethod -Method Delete "http://localhost:8090/api/clusters/payments/leader?nodeId=node-a"
```

## Coordination model

- Redis `SET NX EX` grants the lease to the first contender while the key is absent.
- The node ID is the owner value in this educational implementation.
- Lease expiry allows another node to campaign after a crashed leader stops renewing.
- Renewal and resignation use Lua scripts to ensure the current owner is the one changing or deleting the key.
- The scheduled component demonstrates a leader-only reconciliation tick.

## Important production caveats

1. This is a **simple Redis lease-based election demo**, not a consensus algorithm such as Raft or ZooKeeper's coordination protocol.
2. A node can pause beyond its lease and resume after a new leader has been elected. Use fencing tokens and enforce them at the protected resource.
3. A Redis failover may affect lock/election guarantees depending on persistence and replication configuration. Assess the failure model; do not assume a Redis primary provides consensus.
4. Use a unique, stable node identity per process instance. This demo uses configured `NODE_ID`; do not run multiple contenders with the same ID.
5. Leader-only work must be idempotent and recoverable. Persist job checkpoints and use database constraints.
6. Avoid doing long-running payment execution inside the election heartbeat. The elected leader should coordinate bounded work; durable work ownership belongs in the job/database design.
7. The included scheduler repeatedly campaigns and renews when it believes it is leader. For a production heartbeat, separate campaign/renewal state, monitor lease loss, and stop work immediately when renewal fails.
8. For high-assurance coordination, evaluate a consensus-backed coordinator and define failover, quorum, split-brain, and fencing behavior explicitly.

## Tests

```powershell
mvn test
```

The unit test mocks Redis to verify that only the first campaign wins. It does not require a Redis server.

## License

MIT — Copyright (c) 2026 Ramu Boya.
