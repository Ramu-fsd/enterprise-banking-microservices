# Activating Profiles on OpenShift / Kubernetes

A Deployment can set profile and bootstrap configuration using environment variables:

```yaml
env:
  - name: SPRING_PROFILES_ACTIVE
    value: "prod"
  - name: SPRING_CONFIG_IMPORT
    value: "configserver:http://config-server:8888"
```

This snippet is illustrative. The Config Server URL, TLS, authentication, namespace/service DNS, and import behavior must match the actual platform design and Spring Cloud Config Client version.

## Recommended practices
- Keep environment-specific activation in deployment manifests or deployment pipeline variables.
- Do not package production profile activation into the application JAR.
- Use separate namespaces/projects and service identities where required.
- Restrict Config Server network access to approved workloads.
- Keep credentials out of plain environment values and ConfigMaps.
- Review profile and Config Server endpoint changes as production-impacting changes.

## Startup behavior
Decide whether the application should fail startup when remote configuration is unavailable. For critical settings, fail-fast may be appropriate; for explicitly safe defaults, a controlled fallback may be acceptable. Test both the expected startup path and failure path.
