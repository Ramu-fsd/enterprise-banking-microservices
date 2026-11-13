# Topology-Specific Recovery Considerations

## Standalone
- Restore a verified backup to an isolated instance.
- Validate data and application behavior before cutover.
- Plan for a single-node outage and the storage failure domain.

## Primary-replica
- Replication can reduce recovery time for node failure.
- Confirm replica freshness and replication offsets before promotion.
- Do not assume the replica protects against logical deletion or bad writes; those can replicate.

## Sentinel
- Sentinel coordinates monitoring and primary promotion.
- Test quorum, network partition behavior, authentication and client re-discovery.
- Sentinel failover does not roll back data to a historical backup.

## Redis Cluster
- Understand hash slots, primary/replica placement and cluster state.
- Back up every relevant shard consistently enough for the chosen recovery objective.
- Test restore/rebuild of the full cluster, not just one node.
- Validate `CLUSTER INFO` and `CLUSTER NODES` after recovery.

## Regional disaster
- Define whether to rebuild from authoritative databases, restore backups, or promote a replicated DR environment.
- Replication across regions may propagate logical corruption or deletion.
- Define write ownership, split-brain prevention, DNS/client cutover and failback.
- Test secrets, certificates, ACLs, network routes, monitoring and capacity in the recovery region.
