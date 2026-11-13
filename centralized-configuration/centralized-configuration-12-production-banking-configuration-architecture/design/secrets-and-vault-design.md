# Secrets and Vault Design

## Secret categories
- Database credentials
- API client credentials and tokens
- TLS private keys and certificates
- Signing/encryption key material (subject to enterprise key-management policy)
- Third-party integration credentials

## Recommended model
1. Each service/environment has a distinct Vault identity and policy.
2. Use Kubernetes auth or another approved workload identity integration.
3. Policies grant only the exact secret paths or dynamic database role needed.
4. Prefer dynamic database credentials with short TTLs where supported.
5. Applications renew leases or obtain replacement credentials and refresh connection pools safely.
6. Vault audit logs are shipped to the security monitoring platform.

## Rotation workflow
- Create/issue replacement credential.
- Allow old and new credentials to overlap where the backend supports it.
- Update or renew workload access.
- Verify new connections and monitor authentication failures.
- Revoke old credential after successful adoption.
- Record evidence and close the change.

Do not assume KV updates automatically mutate already-injected singleton fields or live database connection pools.
