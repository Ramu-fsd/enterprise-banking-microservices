# Security architecture – design review notes

## Trust zones

1. External client zone: untrusted web/mobile/partner clients.
2. Edge zone: WAF, ingress/load balancer and API gateway.
3. Application zone: internal service workloads.
4. Data zone: databases, event backbone and protected storage.
5. Operations zone: metrics, logs, traces, secrets and deployment control plane.

## Identity layers

- End-user/client identity: OAuth2/OIDC access token.
- Workload identity: mTLS certificate or approved platform identity.
- Business authorization: scopes, roles, tenant/resource checks and domain rules.
- Infrastructure identity: cloud IAM and Kubernetes/OpenShift service accounts.

Do not treat one identity layer as a substitute for another.
