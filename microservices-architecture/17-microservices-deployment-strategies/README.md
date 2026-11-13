# 17. Microservices Deployment Strategies

## Learning objectives

Design repeatable, secure, observable deployment pipelines for independently deployable services. This section uses a Java 21 / Spring Boot banking platform deployed to OpenShift on AWS (ROSA/OCP), with Jenkins and Bitbucket as a representative delivery stack.

## 1. Deployment architecture

A typical delivery flow:

```text
Developer
   |
   v
Bitbucket (source + pull request)
   |
   v
Jenkins Pipeline
   |-- compile / unit tests
   |-- static analysis / dependency checks
   |-- build container image
   |-- image and vulnerability scan
   |-- publish image to registry
   |-- deploy to non-production
   |-- integration / smoke / contract tests
   |-- approval and production promotion
   v
OpenShift on AWS
   |-- Deployment / Pods
   |-- Services / Routes
   |-- ConfigMaps / Secrets references
   |-- HPA / probes / policies
   v
Monitoring, logs, traces and release evidence
```

Separate build from deployment. Build an immutable artifact once, identify it by digest, and promote the same artifact through environments rather than rebuilding different images for each environment.

## 2. CI vs CD

- **Continuous Integration (CI):** validate changes frequently through build, tests, static analysis, and artifact creation.
- **Continuous Delivery:** keep changes deployable and require approval or policy gates before production.
- **Continuous Deployment:** automatically release qualifying changes to production after all required gates pass.

A mature pipeline makes deployment repeatable, traceable, reversible where possible, and observable.

## 3. Jenkins pipeline stages

Typical stages:

1. Checkout a specific commit from Bitbucket.
2. Compile using the agreed Java toolchain.
3. Run unit tests and publish reports.
4. Run static analysis and code-quality gates.
5. Scan dependencies and container base images.
6. Package the Spring Boot application.
7. Build and scan the container image.
8. Push the image to an approved registry.
9. Deploy to development/test environments.
10. Run smoke, integration, API contract, and security tests.
11. Obtain required change approval.
12. Promote the same image digest to production.
13. Verify health and business smoke tests.
14. Publish deployment evidence and release metadata.

Do not put long-lived credentials in Jenkinsfiles. Use the CI platform's credential integration or workload identity with least privilege.

## 4. Example Jenkinsfile

Illustrative pipeline; adapt tool installations, registry, credentials, test commands, and OpenShift authentication to your environment.

```groovy
pipeline {
    agent any

    tools {
        jdk 'jdk-21'
        maven 'maven-3'
    }

    environment {
        IMAGE = 'registry.example.com/banking/payment-service'
        IMAGE_TAG = "${env.GIT_COMMIT}"
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build and Unit Test') {
            steps {
                sh 'mvn -B clean verify'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Build Image') {
            steps {
                sh 'docker build -t $IMAGE:$IMAGE_TAG .'
            }
        }

        stage('Image Scan') {
            steps {
                echo 'Run the organization-approved image scanner here'
            }
        }

        stage('Push Image') {
            steps {
                echo 'Authenticate to the registry using managed credentials'
                sh 'docker push $IMAGE:$IMAGE_TAG'
            }
        }

        stage('Deploy to Test') {
            steps {
                echo 'Deploy immutable image to the test OpenShift namespace'
            }
        }

        stage('Smoke Tests') {
            steps {
                sh 'mvn -B -DskipUnitTests verify'
            }
        }

        stage('Production Approval') {
            steps {
                input message: 'Approve production promotion?'
            }
        }

        stage('Promote to Production') {
            steps {
                echo 'Promote the tested image digest to production'
            }
        }
    }
}
```

The shell commands above are illustrative. In a real pipeline, avoid rebuilding or retagging an unverified image in a way that changes its content; record and promote the immutable digest.

## 5. Container image design

Recommended practices:

- Use a trusted, minimal, patched base image.
- Run as a non-root user where supported.
- Use multi-stage builds to keep build tools out of runtime images.
- Pin base images and dependencies to controlled versions or digests.
- Do not include secrets in image layers.
- Generate an SBOM and scan dependencies and image layers.
- Sign images and verify signatures where the platform supports it.
- Keep images immutable and identify releases by digest.
- Set CPU/memory requests and limits at deployment time.

Illustrative multi-stage Dockerfile:

```dockerfile
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN mvn -B clean package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/target/payment-service.jar app.jar
USER 1001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
```

Choose base images approved for your enterprise and verify that the runtime image supports the target OpenShift security constraints. The UID shown is illustrative.

## 6. Deployment strategies

| Strategy | How it works | Strengths | Risks / considerations |
|---|---|---|---|
| Recreate | Stop old instances, then start new | Simple | Downtime |
| Rolling | Replace instances gradually | Standard, resource-efficient | Mixed versions coexist temporarily |
| Blue-green | Maintain two environments and switch traffic | Fast traffic switch and rollback | Extra capacity; database compatibility |
| Canary | Send a small traffic percentage to new version | Limits exposure | Requires routing and good telemetry |
| A/B | Route cohorts based on rules for comparison | Supports controlled experiments | Requires careful cohort and data design |

Choose based on service criticality, compatibility, traffic controls, rollback needs, and platform capability.

## 7. Rolling deployment

A rolling deployment gradually replaces old pods with new pods.

Important controls:
- `maxSurge` and `maxUnavailable`.
- Readiness probes before traffic admission.
- Startup probes for slow-starting applications.
- Graceful shutdown and connection draining.
- Pod disruption budgets for voluntary disruptions.
- Backward-compatible API and event contracts.
- Capacity to run old and new replicas simultaneously.

Illustrative Deployment strategy:

```yaml
spec:
  replicas: 4
  strategy:
    type: RollingUpdate
    rollingUpdate:
      maxSurge: 1
      maxUnavailable: 0
```

Zero unavailable replicas does not guarantee zero downtime by itself. Readiness, load balancer behavior, application shutdown, and dependencies must also be correct.

## 8. Blue-green deployment

Maintain a stable blue version and a green candidate:

1. Deploy green with the new immutable image.
2. Run health, smoke, integration, and business checks.
3. Verify green capacity and dependency connectivity.
4. Switch route or service traffic to green.
5. Monitor latency, error rate, and business outcomes.
6. Keep blue available for a defined rollback window.
7. Retire blue after confidence and policy checks.

Database changes must be compatible with both versions during the transition. A route switch cannot roll back an incompatible schema migration or an irreversible business-data change.

## 9. Canary deployment

A canary releases to a small portion of traffic first.

Example progression (illustrative):
- 1% for initial health validation.
- 5% after initial checks.
- 25% after sufficient observation.
- 50%, then 100% after policy gates pass.

Use automated analysis for:
- Error-rate increase.
- p95/p99 latency regression.
- CPU/memory saturation.
- Dependency failures.
- Business KPIs such as payment authorization outcomes.

Use a statistically meaningful observation period and traffic volume. A tiny sample may not reveal rare failures. Define automatic pause and rollback conditions before release.

## 10. GitOps, Argo CD, Helm and Kustomize

In GitOps, the desired deployment state is stored in version control and reconciled by an agent such as Argo CD.

Conceptual flow:

```text
Application source repository
          |
          v
CI builds, tests, scans and publishes image
          |
          v
GitOps config repository updated with image digest
          |
          v
Argo CD detects desired-state change
          |
          v
OpenShift cluster reconciles manifests
          |
          v
Health / sync status / rollout verification
```

- **Helm:** package and parameterize Kubernetes resources using charts and values.
- **Kustomize:** compose and patch manifests using bases and overlays.
- **Argo CD:** continuously reconciles Git-defined desired state with the cluster.

Keep environment-specific configuration in controlled overlays or values. Avoid secrets in Git; use an approved external secret integration.

## 11. Configuration and secret management

Separate configuration from the container image:

- ConfigMaps for non-sensitive runtime configuration.
- Secrets or an external secrets provider for sensitive material.
- Vault or approved secret-management integration for dynamic credentials and rotation.
- Environment-specific values managed with review and audit.
- Controlled rollout when configuration changes require restart.

Avoid printing resolved configuration in pipeline logs. Ensure applications can safely refresh rotated secrets or restart under a controlled deployment.

## 12. Database migration strategy

Use an expand-and-contract approach for zero/low-downtime schema changes:

1. **Expand:** add nullable columns, tables, or compatible structures.
2. Deploy application code that supports both old and new representations.
3. Backfill data in controlled batches.
4. Switch reads/writes to the new representation.
5. Validate data and application behavior.
6. **Contract:** remove old structures only after all old application versions are gone and rollback windows have closed.

Use migration tools such as Flyway or Liquibase with controlled ownership and execution. Avoid destructive schema changes in the same release that first depends on the new schema.

## 13. Release governance and rollback

Every release should have:
- Change reference and approver where required.
- Source commit and immutable image digest.
- Test, scan, and SBOM evidence.
- Deployment environment and timestamp.
- Health and business verification.
- Rollback or forward-fix decision criteria.
- Owner and incident contact.

Rollback is not always safe. If a release performs irreversible data transformations or publishes incompatible events, a forward fix or compensating action may be required.

## 14. Production deployment checklist

Before deployment:
- Verify artifact digest and provenance.
- Confirm tests, scans, approvals, and change record.
- Check capacity, HPA bounds, quotas, and rollout surge.
- Validate configuration, secret references, and certificates.
- Confirm database and event schema compatibility.
- Confirm probes, graceful shutdown, and dashboards.
- Define canary/rollout gates and rollback decision owner.

During deployment:
- Observe rollout status and pod events.
- Check readiness and error/latency metrics.
- Run business smoke tests.
- Watch database, Kafka, and downstream dependencies.
- Pause or roll back on defined guardrail breach.

After deployment:
- Confirm expected version and digest are running.
- Verify key business flows.
- Record release evidence.
- Monitor through the agreed observation window.
- Close change only after verification.

## 15. Deployment NFRs

| Area | Example requirement |
|---|---|
| Deployment availability | No planned customer-visible downtime for selected APIs |
| Rollout time | Complete within a defined release window |
| Rollback | Restore a known-good application version within a target |
| Traceability | Every production pod maps to commit and image digest |
| Security | Images pass policy and vulnerability gates |
| Compatibility | Old and new versions coexist during rollout |
| Recovery | Failed rollout is detected and stopped automatically |
| Audit | Approvals and production actions are attributable |

Set actual thresholds according to service criticality and release policy.

## 16. Hands-on exercises

1. Create a Jenkins pipeline for a Java 21 Spring Boot service.
2. Build a multi-stage container image and run it as non-root.
3. Publish an image tagged with the Git commit and record its digest.
4. Deploy to a non-production OpenShift namespace.
5. Configure readiness, liveness, and startup probes.
6. Perform a rolling deployment with zero unavailable replicas and observe behavior.
7. Simulate a canary using a small traffic percentage and latency/error guardrails.
8. Model blue-green traffic switching and rollback.
9. Create Helm values or Kustomize overlays for dev, test, and production.
10. Perform an expand-and-contract database migration.
11. Demonstrate how a GitOps controller reconciles a manifest change.
12. Create a release evidence record linking commit, image digest, approval, and deployment.

## 17. Architect-level interview questions

1. Explain CI, continuous delivery, and continuous deployment.
2. How would you design Jenkins pipelines for 30 independently deployable microservices?
3. Why should the same immutable image be promoted across environments?
4. Compare rolling, blue-green, canary, and recreate deployments.
5. How do you achieve zero-downtime deployment on OpenShift?
6. What are `maxSurge` and `maxUnavailable`?
7. How do readiness and liveness probes affect rollout safety?
8. How would you roll back an application when a database schema has changed?
9. Explain GitOps and how Argo CD differs from a push-based deployment pipeline.
10. Helm vs Kustomize: when would you choose each?
11. How do you manage Vault secrets and certificate rotation during deployments?
12. How do you design release gates for a regulated banking application?
13. What evidence should be retained for every production release?
14. How would you deploy a breaking API or Kafka event change without disrupting consumers?

## 18. Suggested repository structure

```text
17-microservices-deployment-strategies/
├── README.md
└── deployment-production-readiness-checklist.md
```

## Further reading

- Kubernetes Deployments: https://kubernetes.io/docs/concepts/workloads/controllers/deployment/
- OpenShift documentation: https://docs.openshift.com/
- Jenkins Pipeline: https://www.jenkins.io/doc/book/pipeline/
- Argo CD documentation: https://argo-cd.readthedocs.io/
- Helm documentation: https://helm.sh/docs/
- Kustomize: https://kubectl.docs.kubernetes.io/references/kustomize/
- Flyway: https://documentation.red-gate.com/flyway
- Liquibase: https://docs.liquibase.com/
