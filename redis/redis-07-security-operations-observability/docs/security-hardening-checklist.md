# Redis Security Hardening Checklist

## Network
- [ ] Redis is not publicly reachable.
- [ ] Access is limited to approved application and operations networks.
- [ ] Cluster bus traffic is restricted to cluster peers.
- [ ] Firewall/security-group rules are reviewed periodically.

## Identity and access
- [ ] Authentication is enabled.
- [ ] Each application has a separate ACL identity where practical.
- [ ] Key patterns are restricted to the application's namespace.
- [ ] Commands are allow-listed; broad `+@all` access is avoided.
- [ ] Administrative credentials are separate and strongly protected.
- [ ] Access is reviewed and revoked when services are decommissioned.

## Encryption and secrets
- [ ] TLS is enabled where supported/required.
- [ ] Clients validate certificates and trust chains.
- [ ] Private keys and passwords are stored in an approved secret manager.
- [ ] Secrets are not committed to source control or written to logs.
- [ ] Credential and certificate rotation is tested.
- [ ] Old credentials are revoked after migration.

## Data handling
- [ ] Cached fields are approved by data classification.
- [ ] Sensitive data is minimized and retention is defined.
- [ ] Backups are encrypted and access-controlled.
- [ ] Restore procedures are tested.

## Operations
- [ ] Monitoring covers availability, latency, memory, replication, persistence, and security events.
- [ ] Alerts have owners and actionable runbooks.
- [ ] Upgrades are staged and reversible.
- [ ] Incident response includes application and downstream database impact.
