# 11 — Kubernetes, OpenShift and Cloud Deployment

A deployment-focused API Gateway module for Java 21 and Spring Boot, with container packaging, Kubernetes manifests, OpenShift Route, probes, HPA, PodDisruptionBudget, network policy guidance and a Jenkins pipeline starter.

## Architecture

```mermaid
flowchart TB
  U[External Client] --> DNS[DNS]
  DNS --> WAF[WAF / AWS Load Balancer]
  WAF --> R[OpenShift Route / Ingress]
  R --> S[api-gateway Service]
  S --> P1[Gateway Pod 1]
  S --> P2[Gateway Pod 2]
  P1 --> AS[account-service Service]
  P2 --> AS
  AS --> A1[Account Pod 1]
  AS --> A2[Account Pod 2]
  P1 -. metrics .-> O[Observability]
  P2 -. metrics .-> O
```

This is a reference learning deployment, not a drop-in production platform blueprint. Adapt ingress, TLS termination, network policies, image registry, resource limits and security controls to your cluster standards.

## Technology
- Java 21
- Spring Boot 3.4.4
- Spring Cloud 2024.0.1
- Maven
- Docker / OCI image
- Kubernetes / OpenShift (ROSA on AWS discussion)
- Jenkins pipeline starter

## Build and run locally

From this directory:

```powershell
mvn clean package
```

Build the gateway image (Dockerfile uses the packaged jar):

```powershell
docker build -t api-gateway:1.0.0 -f deployment/docker/Dockerfile .
```

Run locally:

```powershell
docker run --rm -p 8080:8080 api-gateway:1.0.0
```

The local application route points to `account-service` at `http://localhost:8081`; for a containerized end-to-end local test, run the account service and gateway on a shared Docker network or use the Compose file.

## Kubernetes deployment

Update the image in `deployment/kubernetes/deployment.yaml` to an image available to your cluster, then:

```powershell
kubectl apply -k deployment/kubernetes
kubectl get pods
kubectl get svc
kubectl get hpa
```

For OpenShift, use the OpenShift overlay:

```powershell
oc apply -k deployment/openshift
oc get route
oc get pods
```

The OpenShift overlay adds a Route and uses the same base Deployment/Service resources. The Route TLS termination mode must match your enterprise ingress design.

## ROSA / OpenShift on AWS notes

A common north-south flow is:

```text
Client
 -> DNS (enterprise DNS / Route 53 as applicable)
 -> WAF / AWS Load Balancer
 -> OpenShift ingress/router or approved Route
 -> API Gateway Service
 -> Gateway pods
 -> internal Kubernetes Services
 -> application pods
```

The actual placement of WAF, ALB, router and TLS termination varies by cluster and network design. Confirm ownership for certificates, client IP forwarding, WAF policy, DNS records and health checks.

## Deployment contents

- `deployment/docker/`: Dockerfile and `.dockerignore`.
- `deployment/kubernetes/`: Deployment, Service, ConfigMap, HPA, PDB, NetworkPolicy and Kustomize base.
- `deployment/openshift/`: Kustomize overlay and OpenShift Route.
- `deployment/jenkins/Jenkinsfile`: build, test, image build/push and deployment stages.
- `docs/`: rollout, probes, security and OCP/ROSA architecture notes.

## Important production requirements

- Use an approved image registry and immutable image tags/digests.
- Run as non-root and avoid privileged containers.
- Define CPU/memory requests and limits based on load testing.
- Configure startup, readiness and liveness probes with different purposes.
- Use HPA with a meaningful scaling signal and validate metrics-server/custom-metrics availability.
- Spread replicas across zones and configure PodDisruptionBudget.
- Use NetworkPolicy to restrict east-west traffic.
- Store secrets in an approved secret manager; do not commit real credentials.
- Configure graceful termination and ingress connection draining.
- Protect actuator/management endpoints.
- Add image scanning, SBOM, signature verification and deployment approvals in CI/CD.

## Exercises

1. Change replicas from 2 to 3 and observe rollout behavior.
2. Change readiness probe path and observe how Service endpoints react.
3. Explain why liveness should not fail just because a remote database is unavailable.
4. Add topology spread constraints for zone distribution.
5. Define HPA behavior for a gateway with CPU and request-rate signals.
6. Explain how an OpenShift Route differs from a Kubernetes Service and an AWS ALB.
7. Design a Jenkins promotion flow from dev to test to production.

## Interview checkpoints

- Deployment vs StatefulSet for stateless gateway pods.
- Service, Ingress and OpenShift Route responsibilities.
- Readiness, liveness and startup probes.
- HPA, requests/limits and PodDisruptionBudget.
- Rolling update, rollback and graceful shutdown.
- Image security and non-root containers.
- ROSA north-south traffic flow and TLS termination.
