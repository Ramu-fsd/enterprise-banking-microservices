# Capacity Planning Template

Copy this worksheet for each environment and API family.

## Workload assumptions

| Input | Value |
|---|---|
| API family / environment | TBD |
| Average RPS | TBD |
| Peak RPS | TBD |
| Burst RPS and duration | TBD |
| Request / response average bytes | TBD |
| p95 / p99 latency objective | TBD |
| Growth over 12 months | TBD |
| Availability objective | TBD |

## Gateway test results

| Metric | One pod | Planned replica count | Peak test |
|---|---:|---:|---:|
| Sustainable RPS at target p95 | TBD | TBD | TBD |
| CPU utilization | TBD | TBD | TBD |
| Memory working set | TBD | TBD | TBD |
| In-flight requests | TBD | TBD | TBD |
| Active downstream connections | TBD | TBD | TBD |
| Redis ops/sec | TBD | TBD | TBD |
| Error rate | TBD | TBD | TBD |

## Decisions to record

- Pod requests/limits and HPA min/max.
- Topology spread, anti-affinity, PDB.
- Connection pool and pending-acquire limits.
- Per-route timeout and retry policy.
- Redis timeout and outage behavior.
- JWKS cache/refresh behavior.
- Load-test evidence and bottleneck owner.
- One-pod and one-AZ failure headroom.
