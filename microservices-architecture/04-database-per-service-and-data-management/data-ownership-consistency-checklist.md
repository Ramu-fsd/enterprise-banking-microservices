# Data Ownership and Consistency Review Checklist

## Ownership
- [ ] Every business data set has one authoritative owner.
- [ ] Service credentials restrict access to owned schemas/tables.
- [ ] No cross-service direct writes exist.
- [ ] Read replicas/projections are clearly marked as derived data.
- [ ] Data classification, retention, and deletion rules are documented.

## Persistence choice
- [ ] Database choice follows access patterns and consistency requirements.
- [ ] Polyglot persistence has a measurable justification.
- [ ] Team expertise and operational support are available.
- [ ] Backup, restore, monitoring, and patching responsibilities are assigned.

## Cross-service reads
- [ ] API composition has bounded fan-out and timeouts.
- [ ] Partial-result behavior is defined.
- [ ] CQRS projections document freshness and lag limits.
- [ ] Projection replay/rebuild and reconciliation are supported.
- [ ] Analytical queries are kept off operational OLTP paths.

## Reliable messaging
- [ ] Business state and outbox event commit atomically.
- [ ] Outbox publisher is safe under multi-instance deployment.
- [ ] Duplicate publication is expected and tolerated.
- [ ] Consumers use durable inbox/idempotency keys.
- [ ] Unique constraints protect business effects under concurrency.
- [ ] DLT and replay ownership are defined.

## Schema lifecycle and recovery
- [ ] Migrations are versioned and tested.
- [ ] Expand-and-contract is used for compatible rolling changes.
- [ ] Backfills are throttled and observable.
- [ ] Rollback/forward-fix plans are documented.
- [ ] Backup restoration is tested.
- [ ] RPO/RTO and reconciliation procedures are agreed.
