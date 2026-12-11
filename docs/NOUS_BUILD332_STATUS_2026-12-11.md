# NOUS Build332 — CycloneDX SBOM and build evidence

**Date:** December 11, 2026  
**Branch:** `security/build332-cyclonedx-sbom-provenance`  
**Pull request:** https://github.com/rjmjr69/Nous/pull/90  
**Base:** main / Build320, commit `5ad698af7092ecaab6fe261c3fffc1a58661d20f`  
**Latest branch head:** `49e9498767d801c354190ca643ecc2e179a66f2e`  
**Version:** 1.10.319 / versionCode 332  
**Disposition:** Draft; exact-head push and PR validation are in progress on the current code-bearing and documentation heads.

## Roadmap alignment

Implements the M8 release-engineering and software-supply-chain evidence items:
- Generate a dependency SBOM from Gradle's resolved Android dependency graph.
- Fail SBOM generation when a dependency cannot be resolved rather than silently omitting it.
- Record source commit, workflow run, toolchain versions, APK hashes and source-archive hash.
- Pin every GitHub Action used by this build workflow to an immutable commit SHA.

## Implemented

1. **CycloneDX Gradle plugin 3.6.1** applied at the AetherAI root. The plugin is build-time only and adds no Android runtime dependency.
2. Every `CyclonedxDirectTask` includes all app compile/runtime classpaths (including test variants) and uses `failOnUnresolvedDependencies = true`.
3. The normal Full/Lite CI build runs `cyclonedxBom` after unit tests, lint and APK assembly. Expected output: `AetherAI/build/reports/cyclonedx/bom.json`.
4. A standard-library Python evidence generator:
   - validates CycloneDX format, schema and non-empty component inventory;
   - requires exactly one Full and one Lite debug APK;
   - copies both APKs and the SBOM into one evidence package;
   - writes a JSON manifest with repository, branch, full source SHA, workflow event/run, app version, Android Gradle Plugin, Kotlin Compose plugin, Gradle and Java versions;
   - records SHA-256 and byte size for each APK, SBOM and source archive;
   - writes `SHA256SUMS`;
   - explicitly labels artifacts `DEBUG_TEST_ONLY`, `releaseSigned=false`, and `attestationPolicy.status=DEFERRED_UNTIL_RELEASE`.
5. **Five Python unit tests** cover build metadata parsing, non-empty CycloneDX validation, exact Full/Lite artifact selection, SHA-256 calculation and the release-only attestation policy.
6. CI uploads a 90-day `nous-supply-chain-evidence` artifact alongside existing source, APK and diagnostics artifacts.
7. All actions used by the build workflow are pinned to immutable commit SHAs: checkout v5, setup-java v5, Gradle setup-gradle v4.4.3 and upload-artifact v4.

## Security and release boundary

- Evidence contains no credentials, secrets, owner data or local paths.
- No debug/test APK attestation is generated.
- GitHub recommends against attesting frequent builds used only for automated testing. Signed artifact attestations are deferred until a production release workflow produces signed release APKs and their corresponding SBOM.
- The metadata manifest is build provenance evidence, not a cryptographically signed attestation, APK signature, vulnerability guarantee or device-acceptance result.
- Production signing configuration and keys are untouched. No release signing or distribution is enabled.

## Validation

- Exact-head push validation for the latest code-bearing commit is in progress.
- Exact-head PR validation is running on the current branch head; the final report must confirm this latest head.
- Both are validating Full/Lite unit tests, Android Lint, Full/Lite debug APK assembly, CycloneDX generation, evidence packaging, Python tests and artifact upload.
- Earlier runs were superseded/cancelled after subsequent source or workflow changes; they are not counted as passes.
- No Build332 APK or SBOM is claimed until the current exact-head runs complete and the evidence artifact is inspected.

## Research references

- CycloneDX Gradle plugin 3.6.1: https://plugins.gradle.org/plugin/org.cyclonedx.bom
- CycloneDX 3.6.1 release: https://github.com/CycloneDX/cyclonedx-gradle-plugin/releases/tag/cyclonedx-gradle-plugin-3.6.1
- GitHub artifact attestations: https://docs.github.com/en/actions/how-tos/secure-your-work/use-artifact-attestations/use-artifact-attestations
- GitHub attestation guidance on when to sign: https://docs.github.com/en/actions/concepts/security/artifact-attestations

## Next steps

1. Complete exact-head Full/Lite CI.
2. Inspect the generated CycloneDX BOM and confirm the component inventory is non-empty and contains the expected dependency graph.
3. Verify the evidence manifest and SHA256SUMS against the APKs, SBOM and source archive.
4. Design a separate production release pipeline before adding signed artifact attestations; debug/test builds remain unattested.
5. Merge PR #90 only after exact-head validation, artifact inspection and source review.
