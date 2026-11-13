# Testing and operational complexity

## Testing layers

1. Unit tests for domain rules.
2. Component tests for service behavior and persistence.
3. API contract tests between independently owned services.
4. Integration tests with real dependencies or faithful containers.
5. End-to-end tests for critical business journeys.
6. Resilience tests for timeout, restart, overload and dependency failure.

## Operational challenges

- More deployable units and pipelines.
- Configuration and secret distribution.
- Version compatibility between independently deployed services.
- Database migrations and event schema evolution.
- On-call ownership, dashboards and runbooks.
- Cost of network hops, brokers, observability and infrastructure.

Microservices are not automatically simpler or cheaper. Use them when independent scaling, deployment, ownership or fault isolation justify the distributed-systems cost.
