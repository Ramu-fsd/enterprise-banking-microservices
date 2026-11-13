# ConfigMaps, Secrets, and networking

## ConfigMap
Use ConfigMaps for non-sensitive configuration such as service URLs, feature-independent defaults, and profile selection.

## Secret
Use Kubernetes/OpenShift Secrets or an approved external secrets integration for Git tokens, Vault credentials, certificates, and private keys. Kubernetes Secret values are base64-encoded, not encrypted merely by being base64. Enable encryption at rest, restrict RBAC, and avoid committing populated Secret manifests.

## Network controls
- Allow Account Service pods to reach Config Server on port 8888.
- Allow Config Server pods to reach only the approved Git endpoint and required identity/secrets endpoints.
- Restrict inbound access to Config Server from approved namespaces/workloads.
- Apply NetworkPolicies and egress controls where supported.
- Use TLS and service authentication for cross-boundary traffic.
