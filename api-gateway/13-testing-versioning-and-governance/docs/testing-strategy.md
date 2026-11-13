# API Testing Strategy

## Test layers and ownership

| Test layer | What it verifies | Owner / environment |
|---|---|---|
| Unit | Route predicates, filters, validators, mapping logic | Gateway team; fast CI |
| Security unit | JWT claim rules, scope mapping, header stripping | Gateway + security |
| Component | Gateway with stubbed downstream services | Gateway CI |
| Contract | Consumer/provider request and response compatibility | API producer and consumers |
| Integration | Gateway, identity provider test tenant, Redis, service dependencies | Shared integration |
| End-to-end | Critical customer journeys across deployed components | Product/platform |
| Performance | Throughput, tail latency, saturation and scale behavior | Performance/SRE |
| Resilience | Pod loss, dependency timeout, Redis/IdP degradation | SRE/platform |
| Penetration | Authentication bypass, injection, authorization, abuse | Security team |

## Minimum route test cases

For every protected route, verify:
- Correct method and path route to the expected service.
- Missing, malformed, expired, wrong-issuer, wrong-audience, and invalid-signature tokens are rejected.
- Valid token without required scope receives 403.
- Valid scope but unauthorized account/customer object is rejected by the domain service.
- Inbound spoofed identity headers are removed or overwritten.
- Oversized body, unsupported content type, and disallowed method are rejected.
- Correlation ID is propagated and returned.
- Rate limit behavior is correct for the authenticated client.
- Downstream timeout maps to a safe, documented error.
- No sensitive data appears in logs or traces.

## Payment-specific tests

- Same idempotency key + same request returns the original result.
- Same key + different request returns conflict.
- Concurrent duplicate requests create one payment.
- Timeout after database commit can be resolved by status lookup.
- Outbox event is committed atomically with the payment.
- Duplicate Kafka delivery does not duplicate downstream effects.
- Gateway retry policy does not create duplicate payment instructions.

## Test data

Use synthetic accounts, beneficiaries, and tokens. Never copy production PII or production credentials into lower environments. Keep test signing keys and client secrets isolated.
