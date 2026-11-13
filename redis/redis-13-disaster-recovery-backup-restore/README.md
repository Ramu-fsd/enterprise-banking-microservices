# 13 — Redis Disaster Recovery, Backup and Restore

A focused operational module for designing and practicing Redis backup, restore, recovery objectives and regional recovery for banking/fintech workloads.

> This module contains documentation and runnable Redis CLI/shell labs. Commands are examples: adapt paths, Redis topology, credentials, retention, encryption and approval controls to your environment.

## Learning objectives
- Distinguish RDB snapshots, AOF persistence and backups.
- Define RPO/RTO by workload rather than applying one policy to every Redis key.
- Create, verify, transfer and restore backups.
- Understand replication versus backup and why replicas are not historical recovery.
- Plan recovery for standalone, Sentinel and Cluster deployments.
- Test recovery regularly and document evidence.

## Folder layout
- `docs/` — architecture, recovery runbook, RPO/RTO worksheet and restore validation.
- `labs/` — Redis CLI commands and PowerShell practice scripts.
- `templates/` — backup inventory and disaster-recovery exercise report.

## Suggested lab setup
Use a non-production Redis instance. For local practice:

```powershell
docker run --name redis-dr-lab -p 6379:6379 -d redis:7
docker exec redis-dr-lab redis-cli PING
```

Run `labs/01-create-and-verify-backup.ps1` from PowerShell. It uses Docker CLI and writes a backup into a local `backups` directory beside the script.

## Key commands

```text
CONFIG GET dir
CONFIG GET dbfilename
INFO persistence
BGSAVE
LASTSAVE
INFO replication
INFO keyspace
```

Do not run destructive restore steps against a production instance without an approved change, verified backup and rollback plan.

## Completion criteria
You should be able to explain the difference between replication and backup, restore a backup into an isolated instance, verify application-level data correctness, and report measured RPO/RTO from a recovery exercise.
