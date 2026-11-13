# Runbook — Config Server Outage

## Detection
Alerts show Config Server unavailable, elevated 5xx, or client bootstrap failures.

## Response
1. Confirm impact: existing pods versus new pod startups.
2. Check internal load balancer target health and Config Server replicas.
3. Inspect Git provider health, DNS, network, TLS, credentials, and rate limits.
4. Route traffic to healthy replicas; scale only after identifying resource/dependency cause.
5. Avoid mass restarts while configuration retrieval is impaired.
6. If approved, use documented last-known-good behavior; do not invent or manually inject unreviewed values.
7. Validate representative service config fetch and business API health.
8. Record outage timeline, affected versions, and corrective actions.

## Recovery
Restore normal replica count, verify Git commit resolution, clear incident state, and review whether startup/refresh policies need adjustment.
