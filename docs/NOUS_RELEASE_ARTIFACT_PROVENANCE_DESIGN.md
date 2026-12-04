# NOUS Release Artifact Provenance and SBOM Design

**Track:** `feature/quality-engineering-roadmap`  
**Status:** Research complete; implementation deferred until a release-signed candidate exists.

## Decision

Do not generate an attestation for every routine debug/test APK. GitHub's own guidance says attestations should target software intended for users to run, not frequent automated test builds. NOUS should generate signed provenance for a release candidate or published release APK, then verify it before long-term archival or distribution.

Build223 debug APK SHA-256 is recorded in its run diagnostics, but it is not being represented as an attested release.

## Verified primary-source findings

### GitHub artifact attestations

The official GitHub documentation says artifact attestations bind the artifact digest to repository, workflow, commit, environment and triggering-event identity. Public repositories use Sigstore's public-good instance and the transparency log. The documented standalone attestation provides SLSA v1.0 Build Level 2, not Level 3. GitHub also explicitly warns that an attestation is provenance evidence, not proof that the artifact is secure; consumers must verify and assess it.

- Overview: https://docs.github.com/en/actions/concepts/security/artifact-attestations
- Generation and verification: https://docs.github.com/en/actions/how-tos/secure-your-work/use-artifact-attestations/use-artifact-attestations
- CLI verification: https://cli.github.com/manual/gh_attestation_verify

### Action release and immutable pin

The current `actions/attest` v4.2.2 release was checked against GitHub's API. The `v4` ref resolves to commit `1e69f48acb82d1966a394da916b4c1698aa569d6`. When implementation is authorized, pin the action to that full commit SHA rather than a mutable tag, and re-check upstream security/release status before adoption.

- Release: https://github.com/actions/attest/releases/tag/v4.2.2
- Resolved commit: https://github.com/actions/attest/commit/1e69f48acb82d1966a394da916b4c1698aa569d6

### Least-privilege workflow permissions

The action's official README requires:
- `id-token: write` to obtain a Sigstore OIDC signing certificate.
- `attestations: write` to publish the attestation.
- `artifact-metadata: write` when creating artifact metadata storage records.

NOUS must scope these to a dedicated post-build attestation job only. The Android build/test job must not inherit these permissions. The attestation job should download the exact APK artifact from the same successful workflow run, verify its digest, and attest that exact file.

- Action README: https://github.com/actions/attest

## Proposed release-only workflow

1. Trigger only on a release tag or explicit release-candidate dispatch, never every push/debug build.
2. Download the exact APK from the selected successful CI run; do not rebuild it in the attestation job.
3. Verify versionCode/versionName and SHA-256 against the build diagnostics.
4. Generate a CycloneDX or SPDX SBOM from the actual Gradle dependency graph and record dependency coordinates/versions. Do not infer dependencies from the APK alone.
5. Generate provenance for the APK using the pinned `actions/attest` commit.
6. Optionally generate an SBOM attestation with the same pinned action, only after the SBOM generator and input scope are validated.
7. Verify the provenance with GitHub CLI, pinning the expected repository and signer workflow:
   `gh attestation verify app-release.apk --repo rjmjr69/Nous --signer-workflow rjmjr69/Nous/.github/workflows/release.yml`
8. Archive the APK, SBOM, digest manifest, attestation bundle and verification output together in Dropbox.
9. Fail closed if the artifact digest, version metadata, signer identity or source commit does not match.

## Constraints

- No new paid services or subscriptions.
- No signing keys or credentials in the attestation job.
- No broad write permissions on the Android build job.
- Do not attest routine debug/test builds.
- Do not claim SLSA Build Level 3; a separate trusted reusable workflow and isolation analysis would be needed.
- An attestation does not replace CodeQL, Android Lint, tests, source review, dependency review or device acceptance.
- The release workflow must not run until release signing material is correctly configured and protected.

## Implementation gate

Build223 and Build224 are debug/test artifacts. Wait until a release-signed candidate exists and the release workflow is independently reviewed. Then implement the narrow attestation job on this quality-engineering branch, test it on a non-production candidate, and merge only after provenance verification succeeds.
