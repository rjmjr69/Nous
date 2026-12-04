# Build241 — Secure OpenRouter Unified Integration

**Date:** December 4, 2026  
**Branch:** `feature/build241-secure-openrouter-unified`  
**Base:** verified Build236 / 1.10.190  
**Target:** NOUS 1.10.195 / versionCode 241

## Decision

Build241 uses Build236 as its base because it already contains encrypted Research Workspace persistence, portable workspace backup, authenticated backup v4, exact-scope capability grants, and crash-safe multi-category restore. Build237 and Build239 are then ported in sequence for universal OpenRouter routing and account-quota intelligence.

The attempted Build240 route based on Build239 was invalid because Build239's baseline lacked Build231/228 encrypted ResearchWorkspace persistence and the restore APIs expected by Build236's transactional patcher. Build240 remains an isolated failed experiment; it is not merged or treated as a candidate.

## Ordered patch chain

1. Existing verified base: Build231 + Build235 + Build236, including Build227/229 security.
2. Build237 endpoint-aware OpenRouter routing, adapted to accept Build236 (236 / 1.10.190) as its source baseline.
3. Build239 quota intelligence, unchanged (237 / 1.10.191 -> 239 / 1.10.193).
4. Build241 version stamp (239 / 1.10.193 -> 241 / 1.10.195).
5. Build241 integration validator.
6. Full Android tests, CodeQL, Lint, APK diagnostics and artifacts.

## Product invariants

- Free Only by default; paid providers/models/tools require explicit informed owner authorization.
- OpenRouter endpoints and zero-price eligibility are host-validated; no arbitrary endpoint URLs.
- Daily free quota and account-level 429 stop futile model rotation.
- Capability grant, exact action approval and paid-use authorization are separate decisions.
- Model-proposed tools remain untrusted; only registered host handlers execute.
- Research Workspace and system backups remain encrypted at rest and passphrase-protected in transit.
- Restore must be atomic/recoverable; do not claim device acceptance from CI.

## Acceptance gates

- 100% CI success, all tests passing, CodeQL and Android Lint recorded.
- Verify APK hash, artifact identity, versionCode/name and source ZIP.
- Confirm patchers are deterministic and validators assert key security invariants.
- Device tests: restore into a fresh install, wrong passphrase, tampered header, interrupted restore/process death, Keystore invalidation, quota exhaustion, provider-level 429, account-level 429, API-key change, BYOK expiry, free/paid model gating.
- No merge to main without separate owner review.
