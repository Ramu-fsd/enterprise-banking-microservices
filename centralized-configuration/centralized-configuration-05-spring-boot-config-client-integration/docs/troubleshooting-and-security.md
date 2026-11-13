# Troubleshooting and security checklist

| Symptom | Checks |
|---|---|
| Client cannot connect | Confirm Config Server is listening on 8890 and reachable from the client process |
| Application not found | Check `spring.application.name` and matching YAML filenames |
| Wrong profile values | Check `SPRING_PROFILES_ACTIVE`, profile-specific filename, and returned `profiles` |
| Config Server cannot clone | Run the initialization script; verify Git is installed and local repo contains a commit |
| Property is null or defaulted | Check YAML indentation, key spelling, and the Config Server response |
| Port already in use | Stop the previous process or change the configured port |

## Production security considerations
- Use HTTPS and authenticate Config Server clients.
- Use a least-privilege, read-only Git identity for Config Server.
- Protect the configuration repository with reviews, branch protection, audit history, and rollback.
- Keep secrets out of Git; retrieve them from Vault or an approved secrets manager.
- Restrict Actuator endpoints. This demo exposes only `health` and `info`.
- Avoid logging full environment/configuration payloads.
- Treat configuration changes as production changes: validate, approve, stage, deploy, and monitor.
