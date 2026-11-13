# Probes and resource sizing

## Probe intent
- Startup probe: allows a slow JVM startup before liveness checks begin.
- Readiness probe: controls whether a pod receives Service traffic.
- Liveness probe: detects a process that needs restart.

The sample exposes Spring Boot probe paths through Actuator. Confirm they are enabled and available in the exact application build before deploying.

## Resource sizing
The sample requests 200m CPU / 512Mi memory and limits 1 CPU / 1Gi memory only as starting placeholders. Measure:
- JVM heap and native memory
- startup duration and config-fetch latency
- CPU under concurrent config requests
- Git fetch/clone behavior
- traffic and replica count

Tune requests, limits, JVM container awareness, and HPA thresholds from load-test and production telemetry.
