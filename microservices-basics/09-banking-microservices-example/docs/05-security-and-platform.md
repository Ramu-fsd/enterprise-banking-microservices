# Security and platform architecture

## Identity and access

- Use an enterprise Identity Provider (for example, PingFederate) for user authentication and token issuance.
- Validate JWT issuer, audience, signature, expiry and relevant scopes/claims.
- Enforce object-level authorization in domain services; a valid token alone does not authorize access to every account.
- Use service identities and least-privilege policies for service-to-service access.

## Network security

- TLS for external and internal service traffic.
- mTLS for service-to-service identity where supported by the platform and PKI.
- Public browsers normally use HTTPS with server authentication; browser-to-service mTLS is a separate managed-client use case and is not a universal browser requirement.
- Apply WAF, rate limiting, network segmentation and private service endpoints as appropriate.

## Secrets and certificates

- Store secrets in a managed secret system such as HashiCorp Vault.
- Use dynamic credentials or short-lived leases where supported.
- Rotate credentials and certificates with overlap, reload and rollback procedures.
- Never commit secrets, private keys or production credentials to Git.

## Platform and delivery

- Containerize services and deploy to an orchestrated platform such as OpenShift on AWS (ROSA).
- Use CI/CD pipelines for build, test, scan, image publish, deployment and verification.
- Manage infrastructure and platform configuration as code.
- Use centralized logs, metrics and distributed tracing.
- Define readiness/liveness probes, resource requests/limits, autoscaling and disruption budgets.
