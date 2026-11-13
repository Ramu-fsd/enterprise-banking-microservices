# Production checklist

- [ ] JWT/OAuth2 validation runs before resolving a user/client key.
- [ ] Caller cannot spoof `X-Client-Id`, tenant or subject headers.
- [ ] Policy is documented per route, client tier and operation.
- [ ] Redis is highly available, network-restricted and authenticated/TLS protected.
- [ ] Redis timeout and outage policy is tested (fail-open versus fail-closed).
- [ ] 429 response contract and retry guidance are documented.
- [ ] Payment endpoints require idempotency protection for safe retries.
- [ ] Metrics cover allowed/denied requests, 429 ratio, Redis latency and errors.
- [ ] Load tests include bursts, many distinct keys, hot keys and gateway replicas.
- [ ] Operational overrides have audit trail, expiry and approval.
- [ ] Business transaction limits remain enforced in the domain service.
