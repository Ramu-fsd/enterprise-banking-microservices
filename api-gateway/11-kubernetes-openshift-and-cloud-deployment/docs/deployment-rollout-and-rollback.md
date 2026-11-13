# Deployment rollout and rollback

## Kubernetes commands

```powershell
kubectl apply -k deployment/kubernetes
kubectl rollout status deployment/api-gateway
kubectl get pods -l app=api-gateway
kubectl rollout history deployment/api-gateway
kubectl rollout undo deployment/api-gateway
```

## OpenShift commands

```powershell
oc apply -k deployment/openshift
oc rollout status deployment/api-gateway
oc get route api-gateway
oc describe deployment api-gateway
oc rollout undo deployment/api-gateway
```

## Safe rollout checklist

- Build once and promote the same immutable image digest through environments.
- Run unit, integration, security and image scans before deployment.
- Verify readiness before shifting traffic.
- Use rolling update limits appropriate to capacity.
- Observe error rate and p95/p99 during rollout.
- Stop promotion automatically when health checks or SLO guardrails fail.
- Keep rollback image available and validate database/API backward compatibility.
- Ensure shutdown grace period exceeds expected request drain time.
