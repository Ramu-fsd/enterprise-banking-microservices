# Vault policy and production hardening

A narrowly scoped KV v2 read policy for this lab's logical path could look like:

```hcl
path "secret/data/account-service/dev" {
  capabilities = ["read"]
}
```

KV v2 policy paths include `data/` for secret data access. Listing metadata uses a different path and should not be granted unless needed.

Production controls:
- TLS verification; never disable certificate validation.
- Kubernetes auth or AppRole with short-lived, narrowly scoped credentials.
- Separate policies per application and environment.
- Audit device enabled and protected.
- HA storage backend and tested backup/restore.
- Unseal keys protected with an approved KMS/HSM process.
- Rotation runbooks, lease monitoring, and emergency revocation procedures.
- Secret redaction in logs and telemetry.
