# High-availability checklist

- [ ] Gateway replicas span availability zones.
- [ ] Front-door load balancer has health checks and removes unhealthy replicas.
- [ ] Gateway is stateless or externalizes required shared state.
- [ ] Downstream services and shared dependencies have HA designs.
- [ ] Readiness, liveness and startup probes have distinct purposes.
- [ ] Graceful shutdown and connection draining are configured.
- [ ] Rolling deployment preserves minimum healthy capacity.
- [ ] PodDisruptionBudget and topology spread are considered on Kubernetes/OCP.
- [ ] Autoscaling metrics and min/max replica limits are reviewed.
- [ ] Multi-AZ failover and zone-loss tests are performed.
- [ ] Certificate, DNS, secrets, telemetry and rate-limit dependencies are not single points of failure.
- [ ] SLOs and recovery objectives are defined and measured.
