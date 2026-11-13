# Inter-Service Communication Review Checklist

## Communication style
- [ ] Immediate response requirement is explicit.
- [ ] REST/gRPC/messaging choice is justified by semantics and NFRs.
- [ ] Commands and business events are distinguished.
- [ ] Synchronous call chains and fan-out are bounded.

## Resilience
- [ ] End-to-end latency budget is documented.
- [ ] Connect/read/overall timeouts are configured.
- [ ] Retryable and permanent errors are classified.
- [ ] Retries are bounded and use backoff/jitter where appropriate.
- [ ] Side-effecting operations are idempotent.
- [ ] Circuit breaker behavior and fallback policy are business-approved.
- [ ] Bulkheads isolate critical dependencies.

## Contracts
- [ ] Request/response and event schemas are documented.
- [ ] Error model avoids leaking internal details.
- [ ] Backward compatibility is tested.
- [ ] Deprecation and migration plans exist.
- [ ] Consumer-driven contract tests are considered.

## Security and observability
- [ ] Caller identity and authorization are validated.
- [ ] Tokens are not blindly forwarded across trust boundaries.
- [ ] mTLS/TLS and broker ACLs follow platform standards.
- [ ] Trace context and correlation IDs propagate across boundaries.
- [ ] Sensitive data is redacted from logs and telemetry.

## Operations
- [ ] Dependency latency, errors, saturation, and retries are monitored.
- [ ] Timeout-after-commit and duplicate-request scenarios are tested.
- [ ] Broker outage and consumer lag behavior are documented.
- [ ] Runbooks and ownership are defined.
