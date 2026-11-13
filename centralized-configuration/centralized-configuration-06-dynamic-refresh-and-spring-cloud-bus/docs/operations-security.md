# Operations and security

- Secure Config Server and Actuator endpoints with authentication and role-based authorization.
- Never expose `busrefresh`, `refresh`, `/env`, or `/configprops` to the public internet.
- Use TLS for broker connections and unique least-privilege RabbitMQ credentials in non-local environments.
- The `guest/guest` credentials are strictly local-learning defaults.
- Use durable Git review, protected branches, validation, audit trails, and rollback.
- Consider refresh blast radius: a global event can refresh many services simultaneously.
- Monitor broker connectivity, event delivery, refresh failures, and application health.
- Keep secrets in Vault or an approved secret manager, not in Git configuration.
- Validate compatibility of changed values before broadcasting to production instances.
