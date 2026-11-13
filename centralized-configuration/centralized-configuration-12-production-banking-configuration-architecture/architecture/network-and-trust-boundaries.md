# Network and Trust Boundaries

## Trust zones

1. **Developer/CI zone:** identity-authenticated access to protected Git and deployment pipelines.
2. **Configuration control plane:** private Config Server, Vault, and RabbitMQ endpoints.
3. **Application workload zone:** isolated OpenShift namespaces and service accounts.
4. **Operations zone:** monitoring, logging, and controlled administrative access.

## Network flow matrix

| Source | Destination | Port/protocol | Purpose | Control |
|---|---|---|---|---|
| CI runner | Git provider | HTTPS/443 | Pull/push reviewed configuration | CI identity, branch protection |
| Config Server | Git provider | HTTPS/443 | Read approved config | Read-only deploy identity |
| Service pod | Config Server | HTTPS/443 (production target) | Fetch config | NetworkPolicy, service identity |
| Service pod | Vault | HTTPS/8200 (example) | Retrieve secrets | Workload identity, Vault policy |
| Service pod | RabbitMQ | TLS AMQP (deployment-specific) | Receive refresh events | Broker identity and ACL |
| Prometheus | Metrics endpoints | HTTPS/internal | Scrape metrics | Monitoring network allow-list |
| Workload | Splunk/log collector | Approved TLS endpoint | Ship logs | Agent identity and redaction |

## Authentication design
- Human Git access uses enterprise SSO and MFA.
- CI uses a scoped identity for validation and approved merge operations.
- Config Server uses a read-only Git identity.
- Workloads use service identity for Config Server and Vault access.
- Operations use privileged access management and audited break-glass procedures.

## Certificate and mTLS design
Use enterprise PKI or an approved service-mesh/platform certificate authority. Define certificate issuance, trust-chain distribution, rotation, expiry alerting, revocation, and emergency replacement. Browser-facing user authentication is separate from service-to-service mTLS.
