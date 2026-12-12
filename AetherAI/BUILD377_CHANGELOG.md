
- Further Build377 GUI refinement on current head 0996ee544d233b1597d80741b334d498ee2df6a6 replaces four always-visible routing chips with one compact dropdown and defaults chat tips off while retaining the existing setting to enable them. Android package identity remains versionCode 377 / versionName 1.10.323. Exact-head CI #2763 (49011991763) is pending; no APK from an earlier/superseded head is valid for delivery.
# CANONICAL DIAGNOSIS & PREVENTION — December 12, 2026

Carry this diagnosis forward; do not repeat the investigation without new contrary evidence.

- Build376 CI passed, but owner acceptance failed: its visible GUI changes were limited to idle welcome/navigation; the active chat header remained unchanged and the owner reported the installed app looked identical.
- Build376 was mislabeled at the Android package level: Gradle still declared versionCode 335 / versionName 1.10.322. Every APK must be checked against its build label, versionName, versionCode, source SHA, CI run, artifact ID, size, SHA-256 and signing type.
- PR-only features are not in the app until merged to main and included in a new exact-main build. A branch's build number or green CI does not ship it.
- Security PRs #146, #149 and #150 are a dependent credential-vault/recovery series with overlapping SecureKeyVault and restore logic. #150 is 89 commits ahead / 2 behind main; unresolved recovery/persistence review findings remain. Do not merge the layers independently or by PR-number order.
- PR #151 is a separate lifecycle/process-death stream (16 ahead / 1 behind); it needs exact-head Android CI, process-death validation and review.
- Build377 PR #155 fixes the active chat header/navigation and package identity, and its More-selection review finding was corrected in follow-up code/tests. Its latest exact-head CI must pass before APK delivery.
- CI does not prove physical ARM64 handset GUI acceptance or hardware-backed Keystore recovery. Record owner/device acceptance separately.
- Merge gate: exact current-main ancestry, resolved review findings, exact-head Full/Lite tests, lint, R8, APK budgets, relevant process-death/security tests, final diff review, then mainline CI. Keep main unchanged until all applicable gates pass.
- APK gate: prove the active chat path changed, verify Android package metadata, download the artifact from the exact passing head, checksum it, and explicitly mark device acceptance pending until owner confirmation. Never call the app hack-proof; state verified controls and residual risks.

Build376 source: 8e55ac3ed4d22be073891e35b7aa8b18297fa292; CI #2742 passed; package metadata 1.10.322 / code 335. Build377 PR #155 base: 8e55ac3ed4d22be073891e35b7aa8b18297fa292. Original CI #2757 was cancelled by same-branch concurrency after follow-up commits; it was not a test failure. Follow-up commits: 2d117aa90a6ad522716d4dcfc9f7449540231967 and 0996ee544d233b1597d80741b334d498ee2df6a6. Fresh exact-head CI run #2758 (49011651614) is running on the corrected head.

---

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
