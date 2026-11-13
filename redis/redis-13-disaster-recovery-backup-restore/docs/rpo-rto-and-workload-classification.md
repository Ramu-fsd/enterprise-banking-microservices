# RPO, RTO and Workload Classification

## Definitions
- **RPO (Recovery Point Objective):** maximum acceptable amount of data loss measured in time.
- **RTO (Recovery Time Objective):** maximum acceptable time to restore the service.

These are business requirements, not values to guess from Redis configuration.

## Worksheet

| Workload | Source of truth | Rebuildable? | Proposed RPO | Proposed RTO | Approval owner |
|---|---|---:|---|---|---|
| Customer profile cache | Customer DB | Yes | Define | Define | Product / Operations |
| API rate-limit counters | Policy + runtime state | Partially | Define | Define | Security |
| Session store | Identity/session authority | Depends | Define | Define | IAM |
| Idempotency state | Prefer durable DB | No, if financially significant | Define | Define | Payments |
| Redis Streams | Event source / stream | Depends | Define | Define | Platform |

Fill in values with business, risk, security and operations stakeholders. Do not treat the sample rows as approved targets.

## Example calculation

If the latest verified off-host backup was taken at 02:00 and service recovery begins at 05:30, the potential data-loss window is measured from the backup point to the failure point—not from when the restore finishes. Actual RPO must be measured against the last recoverable consistent backup.

RTO is measured from declared incident start to the point when the service meets its agreed recovery acceptance criteria. Include DNS, secrets, application warm-up, cache rebuild and validation time.

## Questions to ask
1. Can the data be rebuilt from PostgreSQL or another authoritative source?
2. Does restoring old cache values create stale or unsafe decisions?
3. Is a clean cache safer than restoring potentially stale cache data?
4. What is the maximum tolerated unavailability?
5. Who can approve failover and failback?
