# OpenShift operational notes

## Arbitrary UID and SCC
OpenShift commonly runs containers with an arbitrary non-root UID under the restricted SCC. Avoid requiring a fixed UID, privileged mode, hostPath, or writable root filesystem. The sample image uses a non-root user declaration and writes temporary files only under `/tmp`; validate image compatibility with the SCC and your cluster policy.

## Route exposure
The sample Route exposes the Account Service only. Keep Config Server as an internal ClusterIP service. If operations need access, use approved internal ingress, authentication, authorization, and network restrictions rather than a public Route.

## Common commands
```powershell
oc project banking-config
oc get pods,svc,route
oc rollout status deployment/config-server
oc rollout status deployment/account-service
oc logs deployment/config-server
oc logs deployment/account-service
oc describe pod <pod-name>
oc rollout restart deployment/account-service
```

## ROSA / OCP on AWS
For ROSA, use the cluster's approved registry, ingress/DNS, secrets integration, IAM/workload identity approach, network policies, and logging/monitoring stack. Do not assume that a public AWS load balancer should expose Config Server. Keep the configuration control plane private.
