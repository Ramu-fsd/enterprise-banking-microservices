# Production API Gateway Operations Runbook

## First five minutes of an API incident

1. Confirm customer impact with external synthetic probes and route-level 5xx/latency.
2. Check gateway replica health, restarts, CPU/memory, HPA, and recent deployments.
3. Break down traces by gateway and downstream spans.
4. Check WAF/ALB/OpenShift router errors and TLS/certificate health.
5. Check IdP/JWKS refresh, Redis latency/errors, and downstream service health.
6. Declare incident severity and assign incident commander plus dependency owners.
7. Apply the safest mitigation; do not bypass authentication or authorization.

## Common symptoms

### 401 / 403 spike
- Compare issuer, audience, expiry, signing-key rotation, and scope changes.
- Check IdP/JWKS reachability and cached key age.
- Distinguish invalid token (401) from insufficient permission (403).
- Do not weaken validation as an emergency workaround.

### 429 spike
- Inspect quota key, client identity derivation, route policy, and Redis health.
- Verify that the identity key comes from a verified principal, not a caller-controlled header.
- Coordinate temporary quota changes with security and product owners.

### 502 / 503 / 504 spike
- Identify which hop returns the status.
- Inspect downstream latency, connection pool exhaustion, DNS, TLS, circuit-breaker state, and pod readiness.
- Do not increase timeouts blindly; check end-to-end latency budget and queueing.

### Payment timeout
- Do not replay payment blindly.
- Query status using the payment reference or idempotency key.
- Confirm whether the payment transaction committed and whether the outbox event is pending.
- Engage payment operations before any manual correction.

### mTLS failures
- Check certificate expiry, SAN/identity mapping, issuer chain, trust bundle, clock skew, and rotation rollout.
- Never fall back to plaintext or disable certificate verification.

## Release and rollback

- Deploy progressively (canary or rolling) with health gates.
- Compare route-level latency/error rate before and after rollout.
- Roll back on sustained SLO burn, authentication regressions, or downstream saturation.
- Preserve deployment metadata and trace/log correlation for post-incident analysis.

## Operational hygiene

- Review certificate and signing-key expiry weekly.
- Review API consumer quotas and deprecated-version usage monthly.
- Run one-pod and one-AZ failure tests on a defined cadence.
- Validate backup/restore and regional DR independently from gateway deployment.
- Keep runbooks, service ownership, and escalation contacts current.
