# NOUS Build333 — clean mainline port of Penpot and backup hardening

**Date:** December 11, 2026  
**Branch:** `integration/build333-penpot-backup-mainline-port`  
**Base:** Build332 candidate branch `security/build332-cyclonedx-sbom-provenance`  
**Version:** 1.10.320 / versionCode 333  
**Disposition:** Draft PR #91 stacked on PR #90; exact-head CI trigger reconciliation pending.

## Why this port exists

Build330 PR #83 and Build331 PR #84 both passed their original exact-head CI, but their histories diverged from current main by 134 commits and GitHub reports them unmergeable. Build333 ports only the reviewed feature changes onto the clean Build332 mainline candidate rather than merging stale histories.

## Included feature A — Build330 Penpot pin consistency

- `PenpotOAuthClientMetadata.PLUGIN_MANIFEST_URL` now aliases `PenpotBridgeManifestChecker.MANIFEST_URL`; there is one source of truth for the pinned plugin manifest.
- Regression test asserts exact equality and strict allowlist acceptance.
- Corrects the misleading UI statement that GitHub Pages is required.
- Setup guide distinguishes native NOUS OAuth from the optional standalone plugin that uses a manually supplied MCP key.
- No additional OAuth scope, permission, network capability or Penpot write action.

Original feature validation: Build330 push #2358 and PR #2359 passed on the original feature branch. This clean integration port needs fresh CI.

## Included feature B — Build331 authenticated backup manifest identity

- V4 import now requires an authenticated `backupManifest` object.
- Requires manifest schema version 4, product `NOUS`, and backup type `FULL_SYSTEM_BACKUP` to agree with the authenticated V4 envelope.
- V2/V3 legacy import remains unchanged.
- Adds independent AES-256-GCM fixtures with valid envelope authentication but mismatched product or backup type, proving the new checks reject authenticated contradictory metadata.
- No change to KDF, cipher, backup contents, restore transaction or secret-export policy.

Original feature validation: Build331 push #2375 and PR #2376 passed on the original stacked branch. This clean integration port needs fresh CI.

## Included Build332 supply-chain base

Build333 is stacked on Build332 PR #90, which adds the CycloneDX SBOM, metadata-only build evidence, checksum manifest, pinned workflow actions and optional manual artifact attestations. Build332's exact-head push and PR validation are in progress; see PR #90 for the current run IDs. Signed attestations are deferred until production release artifacts exist; debug/test APKs remain unattested. Signed attestations are deferred until a production release pipeline creates signed release artifacts; debug/test APKs remain unattested. Build333 PR #91: https://github.com/rjmjr69/Nous/pull/91. Its branch was synchronized with Build332 base commit c93de7a59323f2d71e04f3c6c3774dc30c64f0e5 using merge commit be61f4b9a76b31fdd63183ee7b3cffef588452da (19 commits ahead, 0 behind). The initial PR event has not yet appeared in the workflow query; a fresh event is being prompted. Build333 cannot be merged until PR #90 is integrated.

## Current validation

- Build330 original branch: #2358/#2359 passed.
- Build331 original branch: #2375/#2376 passed.
- Build332 base: exact-head push #2429 and PR #2430 in progress.
- Build333 clean port: fresh validation pending after PR creation.
- No new Build333 APK or clean-port pass is claimed.

## Merge plan

1. Complete Build332 exact-head CI and inspect the SBOM/evidence artifact; merge PR #90 to main if all checks pass.
2. Rebase/retarget Build333 to main after Build332 merges; rerun exact-head CI.
3. Merge Build333 only after fresh Full/Lite tests, Lint, APK assembly, authenticated manifest regression tests and Penpot pin tests pass.
4. Close PR #83 and #84 as superseded only after Build333 lands.
5. Preserve owner-device acceptance as separate: Penpot OAuth/browser/tab flow and backup/restore behavior on a physical device.

## Research

- Penpot MCP guide: https://help.penpot.app/mcp/
- Penpot OAuth MCP configuration: https://help.penpot.app/technical-guide/configuration/
- Penpot plugin permissions: https://help.penpot.app/plugins/create-a-plugin/
- Android Keystore and encrypted backup requirements are unchanged; authenticated encryption and associated-data verification remain enforced by the V4 import path.
- GitHub PR comparisons: #83 and #84 are 134 commits behind current main; their exact-head successes validate the original feature branches, not this clean port.
