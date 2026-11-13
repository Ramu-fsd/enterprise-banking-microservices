# Configuration Resolution and Examples

Config Server endpoint pattern:

`/{application}/{profile}[/{label}]`

Examples:
- `/account-service/default`
- `/account-service/dev`
- `/payment-service/prod`
- `/payment-service/prod/main`

The response includes metadata and property sources. Exact source order and override behavior depend on Config Server/Spring Boot versions and repository settings. Inspect returned sources rather than assuming merge order.

Troubleshooting:
- 404: check application/profile filename and URL.
- Empty response: check Git URI, branch, and files.
- Clone failure: check URI, credentials, SSH host keys, TLS trust, and network.
- Stale value: check label, commit, refresh/cache behavior, and active profile.
- YAML parse error: validate indentation and scalar types.
