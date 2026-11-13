# Dynamic secrets, leases, and rotation

## Static KV versus dynamic secrets
KV v2 stores versioned key/value data. A database secrets engine can generate unique credentials with a lease duration and revoke them when the lease expires or is revoked.

## Typical dynamic credential lifecycle
1. A workload authenticates to Vault using a workload identity.
2. Vault checks the attached policy.
3. The workload requests a database credential.
4. Vault creates a database user with a TTL and returns credentials plus lease metadata.
5. The application renews the lease when allowed, or requests a replacement.
6. Vault revokes the database user when the lease expires or is revoked.

## Rotation strategy
For static credentials, create a new credential, deploy/reload consumers, verify successful connections, and only then revoke the old credential. For dynamic credentials, use lease renewal and replacement behavior supported by the secrets engine and client library.

Never assume that updating KV automatically changes values already injected into a singleton bean. Define refresh, connection-pool replacement, and failure behavior explicitly.
