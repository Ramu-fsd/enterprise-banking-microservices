# Security and Access Control

## Git controls
- Private repository with SSO/MFA and protected branches.
- Write access only for approved maintainers.
- CODEOWNERS / required reviewers for production paths.
- Secret scanning and audit logging.
- Dedicated read-only identity for Config Server.

## Config Server controls
- TLS and service authentication.
- Private network exposure.
- Per-application authorization where supported.
- Restricted management endpoints.
- No repository credentials or secrets in logs/errors.

## Secret boundary
Do not store plaintext secrets in Git. Use Vault or an approved secret manager for passwords, tokens, private keys, and certificates. Encrypted secrets in Git require an explicitly approved enterprise encryption/key-management workflow.
