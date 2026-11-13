# Banking NFRs and Capacity Considerations

The values below are examples of questions and measurable dimensions, not prescribed targets. Agree numeric targets with business, risk, SRE, security, and platform owners.

| NFR | What to define | Example validation |
|---|---|---|
| Availability | Config API availability by environment | Multi-replica failover exercise |
| Performance | p95/p99 config fetch latency | Startup/refresh load test |
| Scalability | Concurrent clients and refresh burst size | Simulate rolling deployment |
| Resilience | Behavior during Git/Vault/broker outage | Fault injection |
| Security | Identity, TLS, least privilege, audit | Threat model and access review |
| Integrity | Approved and traceable config changes | Git commit and pipeline evidence |
| Consistency | Maximum permitted stale configuration | Multi-instance refresh test |
| Recoverability | RTO/RPO for Git, Vault, broker, Config Server | Restore/DR rehearsal |
| Operability | Alert quality and runbook coverage | Incident simulation |
| Compliance | Retention, access traceability, change approval | Audit evidence review |

## Capacity model inputs
- Number of services and environments.
- Average and peak replica count per service.
- Startup/restart rate during deployments and node replacement.
- Config fetch size and number of property sources.
- Refresh frequency and fan-out.
- Git fetch latency and rate limits.
- Vault request rate and lease renewal volume.
- Monitoring scrape interval and metric cardinality.

## Example calculation approach
Estimate peak config requests as:

`peak requests/sec = simultaneous starting pods / startup window seconds`

Estimate refresh fan-out as:

`refresh deliveries = number of active service instances targeted by the event`

Then load-test with headroom for rolling deploys, autoscaling, node drains, and incident recovery. Do not size only for steady-state traffic.
