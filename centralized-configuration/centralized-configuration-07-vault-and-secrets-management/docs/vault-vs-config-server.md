# Config Server versus Vault

| Concern | Spring Cloud Config Server | Vault |
|---|---|---|
| Typical content | Feature flags, limits, timeouts, non-secret URLs | Passwords, tokens, certificates, private keys |
| Versioning | Usually Git history and labels | KV versioning and secret engine lifecycle |
| Primary control | Repository access and review | Identity, policy, lease, audit |
| Dynamic values | Usually static configuration snapshots | Can issue dynamic credentials with TTLs |

Do not put credentials in Config Server Git repositories, even if the repository is private. A private Git repository is not a secrets-management system.
