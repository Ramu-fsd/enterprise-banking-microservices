# 11 — Kubernetes / OpenShift Deployment

Deploy a Spring Cloud Config Server and a Spring Boot Config Client to Kubernetes or OpenShift. This section focuses on containerization, Kubernetes resources, externalized settings, probes, service discovery, and platform security.

## Learning objectives
- Containerize Java 21 Spring Boot applications.
- Deploy Config Server and Config Client with Deployment and Service resources.
- Configure clients to reach Config Server through cluster DNS.
- Use ConfigMaps for non-sensitive settings and platform Secrets for credentials.
- Configure readiness, liveness, and startup probes.
- Understand OpenShift Routes, non-root execution, SCC constraints, and rollout operations.

## Architecture

```mermaid
flowchart TB
  G[Protected Git Config Repository] --> CS[Config Server Pods]
  CS --> SVC[ClusterIP Service: config-server]
  APP[Account Service Pods] -->|http://config-server:8888| SVC
  APP --> DB[(Banking Database)]
  OPS[Platform Operations] -->|oc / kubectl| K[Kubernetes or OpenShift]
  K --> CM[ConfigMaps]
  K --> SEC[Secrets]
```

## Prerequisites
- Java 21 and Maven 3.9+
- Docker or Podman
- Kubernetes cluster with kubectl, or OpenShift cluster with oc
- A container registry accessible by the cluster
- A reachable protected Git configuration repository

## Build and push images

Build both applications from their project folders:

```powershell
cd .\config-server
mvn clean package
docker build -t registry.example.com/banking/config-server:1.0.0 .
docker push registry.example.com/banking/config-server:1.0.0

cd ..\account-service
mvn clean package
docker build -t registry.example.com/banking/account-service:1.0.0 .
docker push registry.example.com/banking/account-service:1.0.0
```

Replace the sample registry paths in the manifests with your actual registry and image tags.

## Deploy to Kubernetes

1. Create a namespace and required secret:
   ```powershell
   kubectl apply -f .\k8s\namespace.yaml
   kubectl -n banking-config create secret generic config-server-git `
     --from-literal=username='<read-only-git-user>' `
     --from-literal=password='<git-access-token>'
   ```
2. Edit `k8s/config-server-deployment.yaml` and set the protected Git URI and image.
3. Apply Config Server resources:
   ```powershell
   kubectl apply -f .\k8s\config-server-configmap.yaml
   kubectl apply -f .\k8s\config-server-deployment.yaml
   kubectl apply -f .\k8s\config-server-service.yaml
   ```
4. Deploy Account Service:
   ```powershell
   kubectl apply -f .\k8s\account-service-configmap.yaml
   kubectl apply -f .\k8s\account-service-deployment.yaml
   kubectl apply -f .\k8s\account-service-service.yaml
   ```
5. Verify:
   ```powershell
   kubectl -n banking-config get pods,svc
   kubectl -n banking-config rollout status deployment/config-server
   kubectl -n banking-config rollout status deployment/account-service
   ```

## Deploy to OpenShift

Log in and create a project:

```powershell
oc login <cluster-api>
oc new-project banking-config
```

Create the Git credential secret:

```powershell
oc -n banking-config create secret generic config-server-git `
  --from-literal=username='<read-only-git-user>' `
  --from-literal=password='<git-access-token>'
```

Apply the manifests in `k8s/` (or use the same YAML with `oc apply -f`). For external client access, expose only the required business API using an OpenShift Route. Do not expose the Config Server publicly. Example Route template is in `openshift/account-service-route.yaml`.

## Important production notes
- The manifests use placeholders for container images and Git URI. Replace them before deployment.
- The Git credential Secret is created imperatively; do not commit real credentials or base64-encoded secrets.
- Use TLS to the Git provider and Config Server where required. Prefer Vault or an approved external secrets manager and workload identity.
- The sample Config Server uses a remote Git repository. Avoid local filesystem Git repositories in ephemeral containers.
- Use persistent storage only if your chosen backend requires it; a remote Git provider is generally preferable.
- Set CPU/memory requests and limits based on load testing.
- Configure NetworkPolicies, RBAC, image scanning, signed images, and admission controls.
- OpenShift may assign an arbitrary non-root UID. The Dockerfiles avoid fixed user IDs and write only to `/tmp`.
- The manifests are learning templates, not a production-certified deployment.

## Useful commands

```powershell
kubectl -n banking-config logs deployment/config-server
kubectl -n banking-config logs deployment/account-service
kubectl -n banking-config describe pod <pod-name>
kubectl -n banking-config rollout restart deployment/account-service
kubectl -n banking-config rollout undo deployment/account-service
```

OpenShift equivalents use `oc` in place of `kubectl`.

Maven, Docker, kubectl, and oc have not been executed in your Windows environment.
