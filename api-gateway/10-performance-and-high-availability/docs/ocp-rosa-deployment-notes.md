# OpenShift / ROSA deployment notes

A typical gateway workload may use:
- Deployment with multiple replicas;
- ClusterIP Service;
- Route or ingress integration for north-south traffic;
- readiness/liveness/startup probes;
- HPA with CPU plus carefully selected custom metrics;
- topology spread constraints or pod anti-affinity;
- PodDisruptionBudget;
- resource requests/limits based on measured load;
- graceful termination and preStop/termination grace configuration as required by platform policy.

Example probe intent (illustrative only):

```yaml
readinessProbe:
  httpGet:
    path: /actuator/health/readiness
    port: 8080
  initialDelaySeconds: 10
  periodSeconds: 5
livenessProbe:
  httpGet:
    path: /actuator/health/liveness
    port: 8080
  initialDelaySeconds: 30
  periodSeconds: 10
```

Do not copy these values without validating the app's startup time, shutdown behavior and platform conventions. Ensure the management endpoint is exposed safely and that probe configuration matches the actual actuator health groups.
