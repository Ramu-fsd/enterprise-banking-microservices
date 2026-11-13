# High Availability and Disaster Recovery

## Components to protect
- Config Server replicas across failure domains.
- Protected Git provider and backup/mirror.
- Vault HA cluster, snapshots, and DR replication.
- RabbitMQ supported HA topology.
- DNS, internal load balancers, certificates, and identity providers.
- Monitoring and audit pipeline.

## Example failure behavior
- One Config Server pod fails: load balancer routes to healthy replica.
- Git provider is unavailable: Config Server may be unable to resolve new versions; existing services continue with loaded values.
- Vault is unavailable: secret retrieval/renewal may fail; define startup and runtime behavior.
- RabbitMQ is unavailable: refresh events are delayed or lost depending on broker/event configuration; define re-trigger and reconciliation.
- Region failure: restore/promote Git/Vault/broker and redeploy control plane using documented recovery sequence.

## Objectives
Set RTO/RPO with business and risk owners. Validate through scheduled recovery exercises; do not copy generic targets into a production SLA.
