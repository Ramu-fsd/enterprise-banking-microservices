# Operations Runbook

## Redis unavailable
- Confirm customer impact and Redis health.
- Check Redis timeout/error and cache miss metrics.
- Protect PostgreSQL from a cache-miss surge with admission control.
- Restore Redis and monitor cache warm-up.

## Kafka unavailable
- Check broker and producer health.
- Monitor pending outbox count and oldest event age.
- Restore Kafka and allow controlled relay recovery.
- Verify invalidation lag returns to normal.

## Outbox backlog
- Inspect Kafka availability, relay logs, and database connectivity.
- Do not delete pending outbox rows to clear a backlog.
- This sample relay is single-instance oriented; multiple relay instances require safe row claiming/locking.

## Slow transfers
- Inspect database lock waits and transaction duration.
- Review account row contention and stable lock ordering.
- Do not replace database transaction locks with Redis locks.

## Dashboard
- Transfer completion count and latency.
- Account cache hit/miss and Redis errors.
- Redis memory, evictions, command latency.
- Kafka producer failures, consumer lag, outbox pending count/age.
- PostgreSQL connection pool, lock waits, and transaction latency.
