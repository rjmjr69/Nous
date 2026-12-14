# NOUS mainline-to-installable delivery recovery

**Updated:** 2026-12-13 UTC  
**Owner:** repository maintainer  
**Active implementation:** Build378 integration PR #171  
**Current main at audit:** `d4e5adbcf14ac20e2be0045ac2134fd35b4acea0`  
**Latest integrated app build at audit:** Build376 / 1.10.322 / versionCode 335

## Verified diagnosis

The previous mainline Android CI produced Full/Lite debug APKs and source/supply-chain artifacts as workflow artifacts, but did not create a durable versioned GitHub Release. Workflow artifacts are not a release and may expire. Dropbox was last verified at Build376; no Build378 archive is claimed.

The required distinction is:

- CI artifact: build evidence tied to an exact workflow run and source SHA.
- GitHub Release: a separately authorized publication containing Full/Lite APKs, manifest, checksums, source archive and supply-chain evidence.
- Dropbox archive: complete only after upload and independent verification of file metadata and hashes.
- Device accepted: only after the owner installs and tests the exact artifact.

## Current candidate release policy

PR #171 contains `.github/workflows/release.yml` and `.github/workflows/release-validation.yml`.

- A successful Android CI run on main does **not** publish a release automatically. The workflow-run event is non-publishing; the publish job is gated to a manual dispatch on `main`.
- Manual dispatch requires the explicit `confirm_release=true` input and the exact deterministic release tag for the validated source commit.
- The tag must already exist as an annotated tag, its GitHub signature verification must report `verified=true`, and it must point to the exact source SHA. The workflow refuses to create an unsigned tag.
- The workflow selects only the successful `push` Android CI run for the current main SHA. It verifies Full/Lite package IDs, version names/codes, APK signatures and SHA-256.
- APK selection excludes the supply-chain evidence copy so signing cannot mutate files covered by the evidence bundle's original checksums.
- The resulting assets are debug-variant preview APKs unless a separately configured signing identity is used. They are not represented as Play production releases.

## Required post-merge proof

1. Record the merge commit SHA and verify it is reachable from `main`.
2. Require Android CI to pass with `head_sha` equal to that exact merge SHA.
3. If the shared main concurrency group replaces the original push run, do not substitute a different source SHA. Create the deterministic temporary branch `ci/recover-main-<first-8-of-merge-sha>` at the exact merge commit, then dispatch **NOUS Android CI — committed source** with `workflow_dispatch` against that branch. Verify the completed run has `head_sha` equal to the merge SHA and successful Full/Lite tests, lint, R8, APK assembly, size and provenance checks. The release workflow accepts this narrowly named recovery run only when its SHA equals the current main SHA and the release itself is manually dispatched on main with explicit confirmation and a pre-existing verified signed tag. Keep run/artifact IDs in the ledger; delete the temporary branch only after evidence is recorded.
4. Inspect the exact run's Full/Lite APK artifact, source archive, diagnostics and supply-chain evidence.
5. For an owner-authorized publication, manually dispatch the release workflow on `main`, explicitly confirm, and provide the existing verified signed tag.
6. Verify the GitHub Release assets, package IDs, versionCode, signing certificate, manifest and SHA-256.
7. Upload only those verified exact-main artifacts to Dropbox. Re-download or independently hash each upload and compare it with the manifest.
8. Mark device acceptance separately; CI and release publication do not prove physical-device behavior.

## Governance and unresolved owner gates

The connected GitHub integration confirms repository admin permission but cannot read the full branch-protection rule. The exposed branch metadata previously showed enforcement for non-admins and an empty required-check list. Required checks, required approving reviews, conversation resolution and admin bypass policy remain unverified. Do not claim CI is a merge barrier until the owner verifies those settings in GitHub.

Physical Android 16+ acceptance and Dropbox Build378 archival remain pending. No Build378 release or Dropbox backup is claimed until the above evidence exists.

## Superseded design

PR #173 proposed a second `mainline-release.yml` that would automatically publish a preview on main pushes. That duplicates the release path and conflicts with the explicit owner-publication gate. It is not the active design and must not be merged. Its useful concerns—non-cancelling main evidence, exact SHA provenance and artifact inspection—are covered by the existing CI and the acceptance policy.
