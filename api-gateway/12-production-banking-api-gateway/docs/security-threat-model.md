# API Gateway Security Threat Model

## Assets

- Access tokens, client credentials, signing keys, and certificates.
- Customer PII, account identifiers, payment instructions, and transaction metadata.
- API availability and downstream capacity.
- Audit records and correlation identifiers.
- Administrative and deployment credentials.

## Threats and controls

| Threat | Example | Controls |
|---|---|---|
| Token spoofing | Forged JWT or wrong audience | Signature, issuer, audience, time and algorithm validation; key rotation |
| Broken object authorization | User changes account ID in URL | Domain-service ownership/entitlement checks on every object |
| Header spoofing | Caller sends `X-User: admin` | Strip untrusted identity headers; derive context from validated claims |
| Credential leakage | Authorization header logged | Redaction at gateway, services, tracing, and Splunk |
| Replay / duplicate payment | Client retries after timeout | Idempotency key, request hash, durable deduplication and status lookup |
| DoS / resource exhaustion | Expensive search or request flood | WAF, per-client quotas, payload limits, concurrency limits, bounded queues |
| SSRF / route abuse | User-controlled destination | Static route configuration; never proxy arbitrary user-supplied URLs |
| mTLS misconfiguration | Expired or untrusted client cert | Internal PKI, trust bundle management, expiry alerts, rotation tests |
| Secret exposure | Credentials in ConfigMap or image | Vault/secret manager, workload identity, no secrets in Git |
| Sensitive data leakage | PII in logs or errors | Data minimization, structured redaction, generic external errors |
| Supply-chain compromise | Vulnerable dependency or image | SBOM, image scanning, signed artifacts, pinned versions, patch cadence |

## Security review checklist

- [ ] All protected routes require TLS and validated access tokens.
- [ ] Validate `iss`, `aud`, `exp`, `nbf`, signature, and permitted algorithms.
- [ ] Route scopes are coarse-grained; domain authorization is enforced downstream.
- [ ] Strip inbound identity and forwarding headers that are not trusted.
- [ ] Enforce request size, content type, method, and path allowlists.
- [ ] Apply rate limits by verified identity and risk tier.
- [ ] Payment writes require idempotency and durable duplicate protection.
- [ ] Internal service hops use the approved mTLS/workload identity pattern.
- [ ] Secrets and private keys are not embedded in images, source, or ConfigMaps.
- [ ] Logs/traces redact tokens, secrets, PAN, and unnecessary PII.
- [ ] Admin/Actuator endpoints are private and least-privilege.
- [ ] Certificate and signing-key rotation are tested.
- [ ] Threat model and penetration tests are repeated after material route changes.
