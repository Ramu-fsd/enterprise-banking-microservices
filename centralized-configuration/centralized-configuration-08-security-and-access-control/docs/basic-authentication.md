# Config Server HTTP Basic authentication

The server protects configuration endpoints using Spring Security HTTP Basic. The demo user is loaded from environment variables and stored in an in-memory user store with a BCrypt password hash.

The client supplies credentials using `spring.cloud.config.username` and `spring.cloud.config.password`. Environment variables are used to avoid hardcoding credentials in application YAML.

This is a teaching example only. In production, use an enterprise identity provider or workload identity, TLS, secret-manager-backed credentials, and per-client authorization.
