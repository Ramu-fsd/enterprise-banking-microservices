# Trade-offs and production considerations

| Dimension | Modular monolith | Microservices |
|---|---|---|
| Deployment | One deployable unit | Services deployed independently |
| Communication | Usually in-process | Network APIs and/or messaging |
| Scaling | Commonly scale the whole application | Scale selected services |
| Data | Often shared database; modules should still respect ownership | Each service owns its data; avoid shared-table coupling |
| Failure modes | Process-level and dependency failures | Network partitions, timeouts, partial failures |
| Observability | Usually simpler request tracing | Requires cross-service correlation and distributed tracing |
| Testing | Module and application integration tests | Contract, component and end-to-end tests |
| Operations | Lower platform complexity | Higher deployment, monitoring and security complexity |
| Team autonomy | Depends on modularity and release process | Can improve with clear service/team ownership |

## Common microservices costs

- Network calls can fail or time out.
- A workflow spanning services may not have one ACID transaction.
- Data consistency may be eventual.
- Debugging requires correlated logs, metrics and traces.
- API and event contracts need compatibility management.
- More services mean more deployments, configuration and operational ownership.

## Senior engineer / architect decision framework

Ask:
1. Is there a real business boundary?
2. Does independent deployment solve a measurable problem?
3. Does the team have ownership and on-call capability?
4. Can the service own its data?
5. What is the latency and availability impact of remote calls?
6. How will retries, idempotency and duplicate messages be handled?
7. How will the service be secured, observed, deployed and rolled back?

## Production caveat for this module

The sample microservices use synchronous HTTP and in-memory data. They intentionally do not claim to solve production-grade payment processing. Later modules will introduce persistence, API Gateway, discovery, resilience, Kafka, idempotency, outbox and observability.
