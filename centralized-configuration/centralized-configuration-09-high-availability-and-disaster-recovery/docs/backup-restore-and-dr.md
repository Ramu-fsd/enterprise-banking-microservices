# Backup, restore, and disaster recovery

## Git configuration
- Use a remote Git provider with replicated storage and protected branches.
- Maintain a mirror or scheduled backup outside the primary failure domain.
- Record commit IDs and release labels used by each production deployment.
- Test repository restore and Config Server access after recovery.

## Vault
- Follow the supported storage backend's snapshot and DR replication procedures.
- Protect snapshots, seal material, and recovery keys separately.
- Test restore and DR promotion regularly; document who can authorize failover.
- Monitor replication lag, token/lease behavior, and audit-device availability.

## Recovery sequence (illustrative)
1. Declare incident and establish recovery authority.
2. Confirm the source of truth and integrity of Git/Vault backups.
3. Restore or promote the required dependency.
4. Validate identity, policy, TLS, and application access.
5. Restore Config Server capacity and validate representative clients.
6. Confirm configuration version and secret lease behavior.
7. Monitor error rates and latency before closing the incident.
