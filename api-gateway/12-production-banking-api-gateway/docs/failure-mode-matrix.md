# Failure Mode and Effects Analysis

| Failure | User impact | Detection | Expected behavior | Recovery / owner |
|---|---|---|---|---|
| One gateway pod crashes | Small fraction of requests retry/fail | Pod health, 5xx, restart alerts | Service routes to healthy replicas | Platform team; replace pod |
| All gateway replicas unavailable | API outage | Synthetic probe, ingress errors | Fail closed; no bypass of security controls | Platform incident runbook |
| IdP/JWKS unavailable | New/unknown signing keys cannot validate | JWKS fetch errors, auth failure rate | Use valid cached keys within policy; otherwise fail closed | IAM team |
| Redis unavailable | Distributed quota state unavailable | Redis health and limiter errors | Apply documented fail-open/closed policy by route risk | Platform + API owner |
| Account service slow | Account inquiry latency rises | Trace spans, timeout metrics | Deadline and circuit breaker; safe fallback only if approved | Account team |
| Payment service unavailable | Payment initiation unavailable | Payment 5xx and circuit state | Do not queue/replay blindly at gateway; return controlled error | Payments team |
| Kafka unavailable | Async event processing delayed | Broker health, outbox age, consumer lag | Commit business transaction plus outbox; relay retries | Event platform team |
| Certificate expires | mTLS calls fail | Cert expiry alerts and TLS errors | Rotate before expiry; never silently downgrade trust | PKI team |
| AZ outage | Reduced capacity | Node/AZ metrics, synthetic probes | Remaining AZs serve within tested headroom | SRE/platform |
| Bad gateway release | Elevated errors | Canary metrics and deployment health | Automated rollback to last known good | Release owner |
| DNS/edge issue | Client cannot reach API | External synthetic probes | Follow DNS/edge failover plan | Network/edge team |

## Tabletop exercise

For each scenario, answer:
1. What signal detects it first?
2. Who is incident commander and who owns the dependency?
3. What is the customer impact and business workaround?
4. What is the safe degradation behavior?
5. What evidence is required before recovery is declared?
6. What follow-up action prevents recurrence?
