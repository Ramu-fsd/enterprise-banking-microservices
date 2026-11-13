# RDB and AOF Decision Guide

## Choose based on recovery requirements

| Requirement | Consideration |
|---|---|
| Fast point-in-time backup | RDB snapshots are often useful |
| Smaller backup artifact | RDB may be more compact |
| Lower recent-write loss window | AOF with an appropriate fsync policy may help |
| Lower write latency overhead | Compare fsync settings under representative load |
| Both backup and restart recovery options | Consider RDB and AOF together, then test actual behavior |

## Questions to answer before production

1. What is the acceptable RPO?
2. What is the required RTO?
3. How much write latency can the application tolerate?
4. What is the dataset size and expected AOF rewrite duration?
5. Is there enough disk and memory headroom during persistence operations?
6. Where are backups stored, and who can access them?
7. When was the last successful restore test?

## Operational cautions

- AOF `everysec` is not zero data loss.
- RDB snapshots can omit writes made after the snapshot point.
- Persistence does not protect against every operational or logical data-loss event.
- Replication is not a backup.
- Validate behavior on the exact Redis version and managed service in use.
