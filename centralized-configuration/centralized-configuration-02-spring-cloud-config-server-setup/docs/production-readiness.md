# Production Readiness — Config Server

This local section intentionally uses the native filesystem backend. Before production:

- Use a protected Git backend or an approved configuration platform.
- Require TLS and service authentication.
- Authorize each service to read only permitted configuration.
- Run multiple replicas and monitor readiness, latency, and backend failures.
- Restrict management endpoints to platform/operations networks.
- Define startup behavior when Config Server or its backend is unavailable.
- Define cache freshness and last-known-good behavior.
- Keep credentials, tokens, private keys, and certificates out of Git configuration.
- Add CI validation, policy checks, review approvals, immutable release labels, and rollback.
- Test failure scenarios and configuration refresh behavior.
