# SLIs, SLOs and alerting

- **SLI:** a measured indicator of service behavior, such as successful request ratio or p95 latency.
- **SLO:** a target for an SLI over a defined window, such as 99.9% successful requests over 30 days.
- **SLA:** an externally agreed commitment, often with contractual consequences.
- **Error budget:** the allowed unreliability implied by an SLO.

Example discussion targets for an interview (not universal production recommendations):
- Availability SLI: successful eligible requests / total eligible requests.
- Latency SLI: percentage of eligible requests completed under a defined threshold.
- Alert on sustained user-impacting symptoms and fast error-budget burn, not every transient spike.
- Include runbooks, ownership, severity, escalation and recovery steps in alert definitions.

For a payment platform, distinguish technical HTTP success from business success. A 200 response can still represent a declined payment; track approved, declined, pending and failed outcomes separately without high-cardinality or sensitive labels.
