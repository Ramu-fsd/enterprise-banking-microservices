# Production internal PKI checklist

1. Use the organization's approved CA hierarchy and certificate issuance workflow.
2. Bind certificates to stable workload identities and validate SAN/service identity.
3. Store private keys in a protected key store, HSM, Vault integration or platform identity mechanism.
4. Automate renewal with overlap windows; alert on expiry and failed renewals.
5. Define revocation and emergency key-compromise procedures.
6. Rotate trust anchors carefully; support controlled dual trust during migration.
7. Restrict certificate issuance permissions and audit issuance/use.
8. Continue JWT/OAuth2 and resource-level authorization; mTLS is not a replacement.
9. Monitor handshake failures, certificate expiry, and unexpected identity changes.
10. Document ownership, incident response and recovery procedures.
