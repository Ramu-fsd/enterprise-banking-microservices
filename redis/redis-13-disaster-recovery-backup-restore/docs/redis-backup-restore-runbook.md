# Redis Backup and Restore Runbook

## A. Before backup
1. Identify topology and Redis version.
2. Confirm `dir`, `dbfilename`, persistence settings and storage capacity.
3. Decide whether RDB, AOF or both are required.
4. Confirm the snapshot is suitable for the intended recovery point.
5. Record backup timestamp, source node, version, topology and checksum.
6. Transfer the backup to approved off-host storage with encryption and access controls.

## B. Create an RDB snapshot
On a non-production instance:

```text
BGSAVE
LASTSAVE
INFO persistence
```

`BGSAVE` starts a background save. Do not assume completion merely because the command returned. Check `INFO persistence` for `rdb_bgsave_in_progress:0` and inspect `rdb_last_bgsave_status:ok`.

Locate the configured RDB file using `CONFIG GET dir` and `CONFIG GET dbfilename`. Copy only after the snapshot has completed. For containerized Redis, copy the file from the mounted data volume or use `docker cp`.

## C. Verify and protect
- Calculate SHA-256 checksum.
- Verify file size is plausible and non-zero.
- Store backup metadata with the file.
- Encrypt before transfer if storage encryption is not already guaranteed.
- Restrict access and define retention/deletion policy.
- Periodically perform an isolated restore test; a checksum alone does not prove application-level recoverability.

## D. Restore into an isolated instance
1. Stop the target Redis process.
2. Preserve the target's existing data directory for rollback.
3. Place the verified RDB file in the target's configured data directory using the configured filename.
4. Confirm ownership and permissions.
5. Start Redis in isolation.
6. Inspect logs and `INFO persistence`.
7. Verify expected keys, types, TTL behavior and representative values.
8. Run application-level smoke tests before routing traffic.

Do not copy an RDB file over a running Redis data directory and assume it has been loaded.

## E. AOF considerations
AOF behavior and rewrite strategy depend on Redis version and configuration. Inspect `appendonly`, `appendfilename`, `appenddirname` and `INFO persistence`. Follow the version-specific Redis documentation for AOF restore and repair. Preserve an untouched copy before attempting any repair.

## F. Failover and failback
- Failover: restore service in the approved recovery region/topology and validate application dependencies before traffic shift.
- Failback: do not simply point traffic back to the old primary. Reconcile writes made during DR, confirm replication direction and data consistency, then execute an approved controlled switch.
- Record all operator actions and timestamps.

## G. Evidence to capture
Backup ID, source, timestamp, Redis version, topology, persistence status, checksum, storage location, restore start/end, validation results, measured RPO/RTO, deviations and approver.
