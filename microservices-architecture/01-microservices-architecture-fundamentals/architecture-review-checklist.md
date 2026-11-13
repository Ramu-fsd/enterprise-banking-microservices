# Microservices Architecture Review Checklist

Use this checklist during HLD reviews and architecture interviews.

## Business and boundaries
- [ ] Each service maps to a clear business capability.
- [ ] Service responsibilities are cohesive.
- [ ] Bounded contexts and ownership are documented.
- [ ] Each service has an accountable team and operational owner.
- [ ] No service exists only to wrap a database table or technical layer.

## Data
- [ ] Authoritative data ownership is explicit.
- [ ] No cross-service direct table writes.
- [ ] Data consistency model is documented.
- [ ] Duplicate processing and idempotency are addressed.
- [ ] Reconciliation and repair processes exist for critical workflows.

## Communication
- [ ] REST/gRPC vs messaging choice is justified.
- [ ] Contracts are versioned and backward compatibility is planned.
- [ ] Timeouts and retry policies are bounded.
- [ ] Synchronous call chains are limited.
- [ ] Events have stable identifiers, keys, timestamps, and schema ownership.

## Resilience
- [ ] Circuit breakers and bulkheads are used where appropriate.
- [ ] Retries use backoff and jitter where appropriate.
- [ ] Fallback and graceful degradation behavior is defined.
- [ ] Poison messages and DLT handling are owned.
- [ ] Failure and recovery scenarios are tested.

## Security
- [ ] Authentication and authorization boundaries are clear.
- [ ] Service-to-service identity is established.
- [ ] Secrets are centrally managed and rotated.
- [ ] Sensitive data is minimized in logs and events.
- [ ] Network and data access follow least privilege.

## Operations
- [ ] SLOs and alert thresholds are defined.
- [ ] Logs, metrics, and traces are correlated.
- [ ] Deployment and rollback are automated.
- [ ] Capacity and scaling assumptions are load-tested.
- [ ] Backup, RTO, RPO, and DR exercises are documented.
