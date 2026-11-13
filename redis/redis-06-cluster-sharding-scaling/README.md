# 06 — Redis Cluster, Sharding and Horizontal Scaling

A practical guide to Redis Cluster topology, hash slots, key placement, resharding, client routing, and operational trade-offs for fintech systems.

## Learning objectives

- Explain why Redis Cluster partitions a keyspace into hash slots.
- Understand how keys map to slots and how hash tags influence placement.
- Recognize `MOVED` and `ASK` redirections.
- Plan resharding and horizontal capacity changes.
- Design multi-key operations with slot locality in mind.
- Understand Cluster availability limits and application implications.

## 1. Why Redis Cluster?

A single Redis primary can become constrained by memory, CPU, network throughput, or operational blast radius. Redis Cluster distributes the keyspace across multiple primary nodes, with optional replicas for availability.

Conceptual topology:

```text
                 Application / Cluster-aware client
                              |
                +-------------+-------------+
                |             |             |
             Primary A     Primary B     Primary C
             slots         slots         slots
             0..5460        5461..10922   10923..16383
                |             |             |
             Replica A    Replica B     Replica C
```

The slot ranges above are illustrative. Actual slot ownership can change during resharding.

Redis Cluster has 16,384 hash slots. Each key is mapped to a slot using CRC16 modulo 16,384. The slot, not a node name, is the logical partitioning unit.

## 2. Hash slots and key placement

Conceptually:

`slot = CRC16(key) mod 16384`

A cluster-aware client discovers the slot map and routes commands to the node responsible for the key's slot.

Useful commands:

```redis
CLUSTER INFO
CLUSTER NODES
CLUSTER SLOTS
CLUSTER KEYSLOT customer:100
```

Do not assume a key will remain on the same node after resharding.

## 3. Hash tags and multi-key operations

Redis supports hash tags: when a key contains a non-empty `{...}` substring, only that substring is used for slot calculation.

Example:

```text
account:{123}:balance
account:{123}:holds
account:{123}:metadata
```

These keys share a slot, enabling supported multi-key operations that require slot locality.

Use hash tags deliberately:
- Good: grouping a bounded set of keys that participate in one atomic operation.
- Risky: using a common tag such as `{bank}` for every customer, which can concentrate traffic on one slot and create a hot shard.
- Better: choose a business identifier with enough cardinality, while keeping related keys colocated.

Check slots:

```redis
CLUSTER KEYSLOT account:{123}:balance
CLUSTER KEYSLOT account:{123}:holds
```

Both should return the same slot.

## 4. Redirections: MOVED and ASK

A cluster node may respond with:
- `MOVED`: the slot is served by another node; the client should update its slot map and retry at the owner.
- `ASK`: during slot migration, the client should temporarily send `ASKING` to the target node for that command. It should not permanently replace its slot map solely because of an ASK response.

Use a Redis Cluster-aware client. Avoid manually parsing redirections in application code unless implementing a client library.

## 5. Multi-key command constraints

In Redis Cluster, multi-key commands generally require the involved keys to map to the same hash slot. Otherwise, Redis can return `CROSSSLOT`.

Design keys and workflows with this constraint in mind:
- Use hash tags for related keys participating in one atomic command or Lua script.
- Keep tags narrowly scoped to avoid hot slots.
- If data spans slots, redesign the workflow or coordinate at the application layer; do not assume a cross-shard transaction.

## 6. Resharding and scaling

Scaling usually involves adding nodes and moving hash slots. Resharding changes slot ownership; it is not the same as simply adding a replica.

Operational planning:
1. Review current slot distribution and node utilization.
2. Identify hot keys/slots and uneven traffic.
3. Add nodes with adequate CPU, memory, network, and failure-domain placement.
4. Move slots in a controlled window or according to managed-service tooling.
5. Monitor latency, replication, errors, and migration progress.
6. Verify slot coverage and client behavior after migration.

Useful commands:

```redis
CLUSTER INFO
CLUSTER NODES
CLUSTER SLOTS
```

Use `redis-cli --cluster` tooling or the managed service's supported workflow for cluster creation and resharding. Exact command options depend on Redis version and deployment.

## 7. Availability and failure behavior

Redis Cluster uses primary/replica relationships and cluster coordination. A primary failure may be handled by promoting a replica when the cluster can reach the required majority and conditions are met.

Important implications:
- Cluster availability depends on quorum and slot coverage.
- A cluster can become unavailable for slots if no eligible primary/replica path exists.
- Replication is asynchronous, so failover may lose recent acknowledged writes.
- Clients must refresh topology and handle transient errors.
- Cluster mode does not provide a general cross-slot transaction.

## 8. Capacity and workload design

Measure more than total memory:
- Per-node memory utilization and headroom.
- CPU and network throughput by node.
- Commands per second and latency percentiles.
- Slot/key distribution and hot-key behavior.
- Replication lag and failover readiness.
- Client connection distribution and redirection rates.

A balanced number of keys does not guarantee balanced load: a small number of hot keys can dominate traffic.

## 9. Banking/fintech examples

| Workload | Key design | Cluster consideration |
|---|---|---|
| Customer profile cache | `customer:{customerId}:profile` | Customer-local grouping |
| Account view cache | `account:{accountId}:summary` | Keep account-related keys together when needed |
| Rate-limit bucket | `rate:{clientId}:{window}` | Ensure distribution across clients |
| FX quote cache | `fx:{pair}:quote` | Popular pairs may become hot |
| Session cache | `session:{sessionId}` | High-cardinality distribution |
| Payment idempotency | `payment:{paymentId}:idem` | Durable authority should remain outside Redis when required |

Do not use one global hash tag for all payment or account data. That can collapse distribution into a hot slot.

## 10. Hands-on lab

Use a disposable three-primary Cluster with replicas if possible. Redis Cluster requires multiple nodes and cluster-enabled configuration; a standalone Redis container is not enough.

The example command file is in `examples/cluster-inspection.redis`.

For a local multi-node lab, use a Redis Cluster Docker Compose setup or a supported Redis Stack/Redis image configured with `cluster-enabled yes`, distinct ports, and cluster bus ports. Confirm the image and network configuration before running.

## 11. Interview questions

1. How does Redis Cluster distribute keys?
2. What are the 16,384 hash slots?
3. How does a key map to a slot?
4. What is a hash tag, and when would you use it?
5. Explain `MOVED` vs `ASK`.
6. Why can a multi-key command return `CROSSSLOT`?
7. How do you reshard a Redis Cluster?
8. Why can a cluster have balanced memory but unbalanced CPU?
9. What happens when a primary fails?
10. Does Redis Cluster provide strongly consistent, lossless writes?

## 12. Architecture exercise

Design a Redis Cluster for a fintech platform:
- Three or more primaries distributed across failure domains.
- Replicas for primary failure recovery.
- Customer/account key patterns with deliberate hash tags.
- Client-side slot discovery and redirection handling.
- Monitoring for per-node hot spots, memory, latency, and replication.
- A controlled resharding and failover runbook.

Explain which operations need same-slot atomicity and how cross-customer operations are handled.
