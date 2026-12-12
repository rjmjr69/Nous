# Build377 — current-mainline documentation and cleanup checkpoint

**Date:** 2026-12-12 UTC
**Branch:** `docs/build377-build376-current-mainline-sync`
**Base/main:** `8e55ac3ed4d22be073891e35b7aa8b18297fa292`
**Scope:** Documentation-only; no Android source, app version, dependencies, permissions, credentials, routing, workflow policy or signing changes.

## Verified state
- Build376 PR #153 is merged to main as `8e55ac3ed4d22be073891e35b7aa8b18297fa292`.
- Mainline Android CI #2742 / run ID `49006859064` passed Full/Lite tests, Android Lint, APK assembly, source archive, CycloneDX/SBOM evidence, diagnostics and artifact uploads.
- Build376 did not bump app version: Build365 / Android 1.10.322 / versionCode 335 remains the current app version.
- Full/Lite debug APK artifact #16630853316 was retrieved and extracted. Full SHA-256: `bbeae144af8a96945055de65abd2e0293d5540b5725347a5c2f0af30d08932e4`; Lite SHA-256: `9c3dd071f3d11661d61fe43e4f90bb37747808d5bfce301cf2fc3365ea2d9979`.
- The Dropbox backup is verified through Build376 exact-head run #2724, not the newer mainline run #2742.
- Open PRs: #128, #129, #146, #148, #149, #150, #151 and #152. PR #145 was closed as superseded by #151, retaining its branch.

## Cleanup and security disposition
- Live branch inventory: 262 refs. No branch refs deleted.
- Four merged/unprotected zero-ahead branches remain candidates pending release-tag, device-evidence and external-reference checks.
- PR #150 has successful exact-head CI #2743 but CodeRabbit changes requested on credential recovery/persistence. Do not merge.
- PR #151 has successful Android CI #2741 and process-death run #187, but review changes remain and CodeRabbit automatic review is paused. Do not merge until fresh review and exact-head reconciliation.
- Physical ARM64 GUI acceptance remains pending.

## Documentation and rollback
Updated current status/checkpoint information in README, universal roadmap, project map, master handoff, build history, GitHub cleanup report and branch inventory. Historical content is retained below the new current checkpoint.
Rollback is a revert of this documentation-only branch/PR; no application data or runtime behavior is affected.
