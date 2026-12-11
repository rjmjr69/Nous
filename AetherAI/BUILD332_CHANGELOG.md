# Build332 — Supply-chain evidence and dependency SBOM

Version 1.10.319 / versionCode 332.

- Add CycloneDX Gradle plugin 3.6.1 at the AetherAI root.
- Generate an aggregate CycloneDX dependency SBOM from the resolved Gradle graph.
- Fail SBOM generation when any resolved configuration contains an unresolved dependency.
- Add a metadata-only supply-chain evidence package with Full/Lite debug APKs, SBOM, source archive identity, toolchain identity, artifact sizes and SHA-256 checksums.
- Add standard-library Python tests for SBOM validation, artifact selection, build metadata and hashing.
- Pin every GitHub Action in the committed-source build workflow to an immutable commit SHA.
- Defer signed artifact attestations until the production release pipeline has signed release artifacts; GitHub recommends not attesting frequent automated test builds.
- Keep all CI debug APKs unsigned and unattested; no release signing or distribution changes.
- Increase evidence artifact retention to 90 days.

This build is a development/test candidate. CI and artifact verification remain pending; no signed release is claimed.
