# Production observability checklist

- [ ] Actuator endpoints are exposed only on a protected management interface.
- [ ] Prometheus scraping is authenticated/network-restricted as appropriate.
- [ ] Dashboards include request rate, error rate and p50/p95/p99 latency.
- [ ] Gateway and downstream services share trace context.
- [ ] Sampling policy is documented and cost-tested.
- [ ] Logs include service, environment, trace ID and correlation ID.
- [ ] Authorization headers, cookies, tokens and sensitive payloads are redacted.
- [ ] Metrics use bounded-cardinality labels.
- [ ] Alerts are tied to SLOs and user impact.
- [ ] Retention, access control and data residency for telemetry are defined.
- [ ] Clock synchronization and telemetry pipeline health are monitored.
- [ ] Incident runbooks identify owners and diagnostic queries.
