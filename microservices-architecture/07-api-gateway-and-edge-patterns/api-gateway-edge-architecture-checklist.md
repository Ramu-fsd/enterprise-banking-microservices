# API Gateway and Edge Patterns - Architecture Review Checklist

## Entry points and topology
- [ ] Public, partner, and internal clients are identified.
- [ ] DNS, CDN, WAF, load balancer, gateway, ingress, and service responsibilities are documented.
- [ ] Every network hop has a clear reason, owner, and failure mode.
- [ ] Backend services cannot be reached through an unintended bypass path.
- [ ] Public and private API routes are separated appropriately.

## Routing and API design
- [ ] Routes are explicit and least-privilege.
- [ ] API aggregation/BFF has bounded fan-out and a total deadline.
- [ ] Partial-failure behavior is defined.
- [ ] Domain rules remain in domain-owning services.
- [ ] OpenAPI contracts and API owners are discoverable.
- [ ] Versioning, deprecation, and consumer migration are defined.

## Identity and security
- [ ] Token signature, issuer, audience, expiry, and required claims/scopes are validated.
- [ ] Key rotation and JWKS refresh behavior are defined.
- [ ] Untrusted identity/forwarding headers are stripped or overwritten.
- [ ] Services enforce domain-level authorization.
- [ ] Gateway-to-service workload authentication is defined.
- [ ] mTLS trust, certificate issuance, rotation, and revocation are covered where used.
- [ ] Secrets and certificates are not embedded in images or exposed in logs.
- [ ] WAF, payload limits, and security headers are configured as appropriate.

## Traffic protection
- [ ] Rate-limit and quota keys use trusted identities.
- [ ] Burst and concurrency limits are defined.
- [ ] Distributed enforcement and rate-limit-store failure behavior are understood.
- [ ] Payment retries require safe idempotency semantics.
- [ ] Timeouts share an end-to-end deadline budget.
- [ ] Retry amplification is prevented.
- [ ] CORS origins, methods, and headers are narrowly scoped.

## Reliability and operations
- [ ] Gateway instances are highly available across supported failure domains.
- [ ] Health checks, draining, rollout, and rollback are tested.
- [ ] Auth/policy dependency fail-open versus fail-closed behavior is explicit.
- [ ] Route-level request rate, latency, errors, and throttling are monitored.
- [ ] Trace context and correlation IDs are propagated.
- [ ] Sensitive values are redacted and metric cardinality is controlled.
- [ ] Load tests cover peak traffic and policy overhead.

## Architecture governance
- [ ] ADR explains the selected edge topology and alternatives.
- [ ] API inventory includes owner, consumers, classification, and lifecycle.
- [ ] Gateway configuration is versioned and deployed through CI/CD.
- [ ] Operational runbooks cover auth outage, gateway outage, throttling, and backend saturation.
