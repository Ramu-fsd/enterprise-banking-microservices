# Runbook — Vault Credential Rotation

1. Identify the secret/role, consumers, owner, expiry, and rotation window.
2. Confirm Vault availability, policy, audit, and downstream database/API readiness.
3. Issue or generate replacement credentials.
4. Update consumers using the approved workload identity and reload/lease mechanism.
5. Verify new connections and monitor authentication failures.
6. Revoke old credentials after successful adoption and overlap period.
7. Confirm lease cleanup and audit events.
8. Record completion and update expiry/rotation monitoring.

For dynamic credentials, follow the secrets engine's lease renewal and revocation behavior. Do not treat KV value updates as automatic connection-pool rotation.
