# Alerts and SLOs

Illustrative signals for a configuration platform:
- Config Server availability and request error ratio.
- Config fetch latency and Git backend failures.
- Config Client startup failures and configuration import errors.
- Vault authentication errors and token/lease renewal failures.
- RabbitMQ connection and Bus event delivery failures.
- JVM heap pressure, GC pause duration, CPU saturation, and thread exhaustion.

Example SLO framing:
- Config Server API availability: define a monthly target with service owners.
- Config retrieval latency: define a p95 target for startup and refresh flows.
- Configuration change propagation: define an approved maximum propagation time.

Alert on user impact and sustained symptoms, not every isolated metric spike. Pair each alert with an owner, runbook, and severity.
