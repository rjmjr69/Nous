# NOUS Build332 — CycloneDX SBOM and build evidence

**Date:** December 11, 2026  
**Branch:** `security/build332-cyclonedx-sbom-provenance`  
**Base:** main / Build320, commit `5ad698af7092ecaab6fe261c3fffc1a58661d20f`  
**Version:** 1.10.319 / versionCode 332  
**Disposition:** Draft PR #90 open; exact-head CI pending.

## Roadmap alignment

Implements the M8 release-engineering and software-supply-chain evidence items in the Universal Assistant Roadmap:
- Generate a dependency SBOM from Gradle's resolved Android dependency graph.
- Fail SBOM generation when a dependency cannot be resolved rather than silently omitting it.
- Record source commit, workflow run, toolchain versions, APK hashes and source-archive hash.
- Pin every GitHub Action used by this build workflow to an immutable commit SHA.
- Add opt-in GitHub artifact attestations without changing Android APK signing or release behavior.

## Implemented

1. **CycloneDX Gradle plugin 3.6.1** applied at the AetherAI root build. The plugin is build-time only and does not add an Android runtime dependency.
2. Every `CyclonedxDirectTask` is configured with `failOnUnresolvedDependencies = true`; the aggregate `cyclonedxBom` task produces `AetherAI/build/reports/cyclonedx/bom.json`.
3. The normal Full/Lite CI build now runs `cyclonedxBom` after unit tests, lint and APK assembly.
4. New standard-library Python evidence generator:
   - validates CycloneDX format, schema and non-empty component inventory;
   - requires exactly one Full and one Lite debug APK;
   - copies both APKs and the SBOM into a single evidence package;
   - writes a JSON manifest with repository, branch, full source SHA, workflow event/run, app version, Android Gradle Plugin, Kotlin Compose plugin, Gradle and Java versions;
   - records SHA-256 and byte size for each APK, SBOM and source archive;
   - writes a separate `SHA256SUMS` file;
   - explicitly labels artifacts `DEBUG_TEST_ONLY` and records that release signing is false.
5. Four Python unit tests cover build metadata parsing, non-empty CycloneDX validation, exact Full/Lite artifact selection and SHA-256 calculation.
6. CI uploads a 90-day `nous-supply-chain-evidence` artifact alongside existing source, APK and diagnostics artifacts.
7. All actions in the workflow are pinned to immutable commit SHAs: checkout v5, setup-java v5, Gradle setup-gradle v4.4.3, upload-artifact v4, download-artifact v4 and attest v4.
8. A separate attestation job is disabled by default. It runs only when the workflow is manually dispatched with `attest_debug_artifacts=true`, and its permissions are limited to that job. It creates provenance + CycloneDX SBOM attestations for the Full and Lite debug APKs.

## Security and scope

- No secrets, credentials, local paths, owner data or signing-key material are included in the evidence manifest.
- SBOM generation is fail-closed for unresolved dependencies.
- Debug APK attestations are opt-in and manual; ordinary push/PR builds do not attest every test artifact.
- The optional GitHub attestation is provenance evidence, not an APK signature, release authorization, vulnerability guarantee or device-acceptance result.
- Production signing keys, release signing and distribution are unchanged and remain owner-controlled.
- GitHub documents artifact attestations as available to Free-plan public repositories; this repository is public. Private/internal repositories on Free/Pro/Team require a different plan.

## Validation

Pending exact-head GitHub Actions run after branch completion:
- Full and Lite unit tests
- Android Lint (debug and release variants)
- Full and Lite debug APK assembly
- CycloneDX aggregate BOM generation with unresolved-dependency failure enabled
- Python evidence-generator tests
- Artifact packaging and checksum manifest validation

Current PR: https://github.com/rjmjr69/Nous/pull/90. Latest branch head: c93de7a59323f2d71e04f3c6c3774dc30c64f0e5. Exact-head push #2435 and PR #2436 are pending; earlier #2429/#2430 ran on the preceding code/documentation head. No Build332 APK, SBOM or attestation is claimed until CI artifacts are produced and inspected.

## Research references

- CycloneDX Gradle plugin 3.6.1: https://plugins.gradle.org/plugin/org.cyclonedx.bom
- CycloneDX Gradle plugin 3.6.1 release: https://github.com/CycloneDX/cyclonedx-gradle-plugin/releases/tag/cyclonedx-gradle-plugin-3.6.1
- CycloneDX plugin README: https://github.com/CycloneDX/cyclonedx-gradle-plugin/tree/cyclonedx-gradle-plugin-3.6.1
- GitHub artifact attestations: https://docs.github.com/en/actions/how-tos/secure-your-work/use-artifact-attestations/use-artifact-attestations
- GitHub attestation concepts and limits: https://docs.github.com/en/actions/concepts/security/artifact-attestations
- GitHub Actions security hardening: https://docs.github.com/en/actions/security-for-github-actions/security-guides/security-hardening-for-github-actions

## Next steps

1. Validate the new root Gradle plugin configuration and fail-closed dependency resolution on the actual NOUS Android project.
2. Inspect the generated CycloneDX BOM and verify it contains the Full/Lite app dependency graph without unresolved components.
3. Verify the evidence manifest and SHA256SUMS against the uploaded APKs and source archive.
4. Run the optional manual attestation only after a successful build and inspect the GitHub attestation record.
5. Review PR #90 candidate and merge only after exact-head CI passes and source review is complete.
