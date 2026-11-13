# Observability and Distributed Tracing — Production Readiness Checklist

## Instrumentation coverage
- [ ] Critical user journeys and business operations are identified.
- [ ] All critical services emit metrics, structured logs, and traces.
- [ ] Service name, environment, version, and deployment metadata are consistent.
- [ ] External and internal dependencies are represented in traces.
- [ ] Kafka producer/consumer context propagation is verified.
- [ ] Important business events have stable, non-sensitive correlation identifiers.

## Metrics and dashboards
- [ ] RED metrics exist for customer-facing APIs.
- [ ] USE metrics exist for critical infrastructure and resources.
- [ ] Latency histograms support meaningful percentile analysis.
- [ ] JVM, GC, thread, and connection-pool metrics are available.
- [ ] Kafka lag, processing duration, and retry/DLT metrics are available.
- [ ] Redis, database, and Kubernetes/OCP health signals are available.
- [ ] Dashboards show customer impact, dependencies, capacity, and deployment changes.
- [ ] Metric labels avoid unbounded cardinality such as raw user IDs or payment IDs.

## Logs and correlation
- [ ] Logs are structured and use consistent timestamps and field names.
- [ ] Trace ID, span ID, and business correlation ID are distinguishable.
- [ ] Inbound correlation IDs are validated and bounded.
- [ ] Tokens, secrets, credentials, and unnecessary PII are redacted.
- [ ] Log access, retention, and deletion policies are defined.
- [ ] Operators can search logs by trace ID and business correlation ID.

## Tracing and telemetry pipeline
- [ ] W3C Trace Context is propagated across supported boundaries.
- [ ] Sampling policy balances cost, privacy, and diagnostic needs.
- [ ] Errors and critical business flows have appropriate trace retention.
- [ ] OpenTelemetry Collector queues and memory limits are bounded.
- [ ] Export timeouts and retry behavior are configured.
- [ ] Telemetry backend outages do not block business requests.
- [ ] Sensitive attributes and baggage are prohibited or filtered.

## SLOs and alerting
- [ ] SLIs measure customer-relevant outcomes.
- [ ] SLO windows, eligibility rules, and exclusions are documented.
- [ ] Error budgets are understood by service owners.
- [ ] Alerts are actionable, owned, and linked to runbooks.
- [ ] Alert noise, deduplication, and escalation are reviewed.
- [ ] Burn-rate or multi-window alerting is considered for important SLOs.

## Incident readiness
- [ ] Teams can pivot from alert to dashboard, trace, and correlated logs.
- [ ] Common failure scenarios have investigation playbooks.
- [ ] Deployment markers and version metadata are available.
- [ ] Liveness, readiness, and startup probes have distinct purposes.
- [ ] Telemetry failure and backpressure have been tested.
- [ ] Incident RCA records root cause, customer impact, mitigation, and preventive actions.

## Architecture review
- [ ] Critical flows and telemetry paths are documented.
- [ ] Ownership, retention, privacy, and cost budgets are agreed.
- [ ] Observability NFRs have measurable targets and owners.
- [ ] Gaps and accepted risks have remediation dates.
