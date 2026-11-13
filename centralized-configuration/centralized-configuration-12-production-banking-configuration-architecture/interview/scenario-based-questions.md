# Scenario-Based Solution Architect Questions

## 1. Config Server is unavailable during a production deployment. What happens?
Discuss existing pods versus new pods, required/optional import, replica health, Git dependency, deployment pause, and safe last-known-good policy.

## 2. A payment limit was changed incorrectly and propagated to all pods.
Discuss change approvals, blast radius, stop propagation, rollback commit, controlled refresh, business validation, audit, and incident review.

## 3. Vault is unavailable but services are healthy.
Discuss cached/leased credential behavior, renewal deadlines, new pod startup, database connection pool behavior, fail-closed versus degraded mode, and escalation.

## 4. Refresh events are not reaching all instances.
Discuss broker health, client Bus dependency, credentials/ACLs, event observability, targeted re-trigger, and reconciliation.

## 5. How do you size Config Server for a large OpenShift estate?
Discuss service count, replicas, rollout concurrency, startup storm, config payload, Git latency, refresh fan-out, JVM metrics, load testing, and headroom.

## 6. How do you secure public-facing APIs while keeping internal configuration private?
Discuss edge WAF/ingress for business APIs, internal-only Config Server, service identity, TLS/mTLS, NetworkPolicy, Vault policy, and restricted Actuator exposure.

## 7. How do you prove compliance?
Discuss Git history, pull-request approvals, CI results, deployed commit ID, refresh audit, Vault audit logs, access reviews, and retention.
