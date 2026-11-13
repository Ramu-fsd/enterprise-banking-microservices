# OpenShift / ROSA architecture notes

## North-south traffic

A possible enterprise flow:

1. Enterprise DNS resolves the public application name.
2. WAF applies edge inspection and protection.
3. AWS load balancer and/or OpenShift ingress/router receives traffic according to cluster topology.
4. OpenShift Route directs traffic to the gateway Service.
5. Gateway pods route to internal Services.
6. Service endpoints select ready application pods.

The exact AWS and OpenShift components vary by ROSA deployment mode and enterprise network architecture. Confirm whether an AWS ALB, NLB, OpenShift router, or a combination is in use; avoid assuming every deployment has the same chain.

## TLS termination choices

- Edge termination: TLS ends at the OpenShift router; router-to-pod traffic is typically HTTP unless re-encryption is configured.
- Re-encrypt: router terminates external TLS and establishes TLS to the backend.
- Passthrough: router passes encrypted traffic to the backend, which terminates TLS.

Select the mode based on certificate ownership, mTLS requirements, visibility and platform policy. A public TLS certificate does not automatically secure every internal hop.

## OCP operational controls

- DeploymentConfig is not required for every workload; Kubernetes Deployment is a common default.
- Use Routes/Ingress for north-south exposure and Services for stable in-cluster endpoints.
- Use SCC-compatible non-root images and avoid assuming root access.
- Configure resource requests/limits, HPA, PDB and topology spread.
- Keep secrets out of ConfigMaps and Git.
- Use NetworkPolicy and service-level authorization to limit east-west access.
