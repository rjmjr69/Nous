# NOUS Build333 — clean-mainline Penpot and backup identity port

**Date:** December 11, 2026  
**Branch:** `integration/build333-clean-mainline-20261211`  
**Base:** main after Build332 PR #90 merge (`c69fdb28ff70451dd46c4e5a8ee036174e65dc05`)  
**Version:** 1.10.320 / versionCode 333  
**Status:** Source and test port committed; exact-head CI pending; no merge claimed.

## Scope

Build333 selectively ports two validated features from stale PRs #83/#84 onto current main. Their original branches are 134 commits behind and are not safe merge candidates.

### Build330 — Penpot pin consistency
- Native `PenpotOAuthClientMetadata.PLUGIN_MANIFEST_URL` now aliases `PenpotBridgeManifestChecker.MANIFEST_URL`.
- Regression test verifies exact URL parity and strict allowlist acceptance.
- Corrects UI setup guidance: GitHub Pages is not required for the pinned raw-GitHub manifest.
- Distinguishes native NOUS OAuth from the optional standalone read-only plugin/manual-key flow.
- No OAuth scope, permission or write-capability expansion.

### Build331 — authenticated V4 backup identity
- Require an authenticated `backupManifest` object.
- Require `formatVersion=4`, `product=NOUS` and `backupType=FULL_SYSTEM_BACKUP` to match the authenticated envelope.
- Keep V2/V3 legacy imports unchanged.
- Add independent AES-GCM-authenticated fixtures for valid identity and mismatched product/type.
- No KDF/cipher changes, credential-export expansion or restore side effects.

## Integration notes

- Current main includes Build332 supply-chain CI and evidence support from PR #90.
- The original PR #91 branch was 11 commits behind current main after PR #90 merged; it is not the merge candidate.
- This branch was created directly from current main and receives only the reviewed Build330/331 source/test changes plus refreshed docs and CI push filtering.
- PR #92 Build332 backup payload preflight passed exact-head CI #2463 but remains 134 commits behind main; selectively port after Build333 passes.

## Required validation

- Full and Lite unit tests, including authenticated V4 mismatch fixtures and Penpot pin parity.
- Android Lint and Full/Lite debug APK assembly.
- Exact-head push and PR CI against current main.
- Review APK/SBOM/evidence artifacts; debug builds remain unsigned and unattested.
- Physical-device Penpot OAuth/browser/tab and backup/restore acceptance remains separate.

## Research

- Penpot MCP: https://help.penpot.app/mcp/
- Penpot OAuth/configuration: https://help.penpot.app/technical-guide/configuration/
- Android Keystore: https://developer.android.com/privacy-and-security/keystore
- GitHub PR merge requirements: https://docs.github.com/en/rest/pulls/pulls#merge-a-pull-request
