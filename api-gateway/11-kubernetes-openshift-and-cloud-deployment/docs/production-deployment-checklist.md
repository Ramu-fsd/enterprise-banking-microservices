# Production deployment checklist

- [ ] Registry path and immutable image reference are configured.
- [ ] Container runs non-root and drops Linux capabilities.
- [ ] Image scan, SBOM and signature checks are part of CI/CD.
- [ ] ConfigMap contains non-secret configuration only.
- [ ] Secrets come from an approved secret manager or platform integration.
- [ ] CPU/memory requests and limits are load-tested.
- [ ] Startup/readiness/liveness probes match application behavior.
- [ ] HPA metrics are available and scaling behavior is tested.
- [ ] PDB and topology spread protect availability.
- [ ] NetworkPolicy allows only required traffic.
- [ ] Route/Ingress TLS mode and certificate ownership are explicit.
- [ ] Actuator endpoints are not publicly exposed without protection.
- [ ] Rollout, rollback and emergency change processes are tested.
- [ ] Alerts, dashboards and runbooks are ready before production traffic.
