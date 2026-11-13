# Git Labels and Configuration Releases

Spring Cloud Config identifies configuration using application, profile, and label. With Git, a label can identify a branch, tag, or commit, depending on backend/version behavior.

Recommended:
- Feature branches for review.
- Protected `main` as integration baseline.
- Immutable release tags for approved configuration snapshots.
- Commit SHA for exact reproducibility and incident investigation.

Promotion flow: pull request → CI validation → service/platform review → merge → release tag → dev/staging validation → production promotion → record label/commit in deployment metadata.

Avoid pointing production at a moving branch when deterministic rollback is required. The local lab initializes a `main` branch.
