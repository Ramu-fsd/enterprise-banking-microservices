# Microservices Deployment — Production Readiness Checklist

## Source and build
- [ ] Pull request review and branch protections are enabled.
- [ ] Build uses a controlled Java and Maven toolchain.
- [ ] Unit, integration, contract, and smoke tests are defined.
- [ ] Static analysis and dependency vulnerability checks run.
- [ ] Build output and test reports are retained.
- [ ] Release is traceable to a source commit.

## Container and supply chain
- [ ] Base image is trusted, patched, and pinned.
- [ ] Runtime image is minimal and runs as non-root where supported.
- [ ] No secrets are embedded in image layers.
- [ ] SBOM and vulnerability scan evidence are produced.
- [ ] Image signature/provenance verification is applied where available.
- [ ] Image digest is recorded and promoted unchanged across environments.

## Deployment strategy
- [ ] Rolling, blue-green, or canary strategy is selected intentionally.
- [ ] Readiness, liveness, and startup probes have correct semantics.
- [ ] Graceful shutdown and connection draining are tested.
- [ ] Rollout surge fits available cluster capacity.
- [ ] Pod disruption budgets and topology constraints are appropriate.
- [ ] Old and new application versions can coexist safely.
- [ ] Canary metrics and automatic pause/rollback guardrails are defined.

## Configuration and data
- [ ] Environment-specific configuration is external to the image.
- [ ] Secrets are injected from an approved secret-management system.
- [ ] Pipeline logs do not expose secrets or sensitive configuration.
- [ ] Database migrations use a compatibility-first approach.
- [ ] Event and API contract compatibility is checked.
- [ ] Rollback limitations for data changes are documented.

## GitOps and platform
- [ ] Desired state is version-controlled and reviewed.
- [ ] Argo CD or equivalent reconciliation health is monitored.
- [ ] Helm/Kustomize environment overlays are controlled.
- [ ] Cluster quotas, HPA bounds, and node capacity are validated.
- [ ] Production deployment identity has least privilege.

## Release governance and operations
- [ ] Required approvals and change references are recorded.
- [ ] Commit, image digest, test evidence, and deployment are linked.
- [ ] Smoke tests validate important business journeys.
- [ ] Dashboards and alerts are available before rollout.
- [ ] Rollback/forward-fix decision criteria and owner are clear.
- [ ] Deployment outcome and release evidence are retained.
- [ ] Post-deployment observation window is completed.
