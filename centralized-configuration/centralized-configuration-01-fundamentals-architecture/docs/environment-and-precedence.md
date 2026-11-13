# Environment Separation and Property Precedence

A typical promotion path is `local → development → test → performance → staging → production`. Promote the same application artifact; inject environment-specific values through configuration and deployment mechanisms.

## Separation rules
- Isolate production endpoints and credentials from non-production.
- Use separate service identities and access policies per environment.
- Restrict production changes to approved reviewers and pipelines.
- Keep profiles consistent across manifests, pipelines, and config files.
- Never copy production customer data into lower environments.

## Property sources
Spring Boot may resolve values from packaged defaults, Config Data imports, OS environment variables, Java system properties, command-line arguments, and platform-provided settings. Exact precedence depends on the Spring Boot and Spring Cloud versions and the loading mechanism.

When troubleshooting, confirm active profiles and inspect effective non-secret property sources safely. Do not expose resolved secrets through logs or Actuator.

## Ownership guidance
- Deployment bootstrap values: platform / environment.
- Centrally governed application properties: Config Server.
- Credentials and private keys: Vault.
- Pod replicas, probes, CPU and memory: OpenShift/Kubernetes.
- Avoid duplicate definitions without a documented override policy.
