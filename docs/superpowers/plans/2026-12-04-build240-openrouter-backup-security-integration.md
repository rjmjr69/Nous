# Build240 — OpenRouter + Backup/Security Integration

**Date:** December 4, 2026  
**Branch:** `feature/build240-integrated-openrouter-backup-security`  
**Base:** verified Build239 / 1.10.193 (OpenRouter universal provider + quota intelligence)  
**Target:** 1.10.194 / versionCode 240  
**State:** isolated integration branch; CI pending.

## Purpose

Build240 carries the verified Build239 OpenRouter endpoint and account-quota protections forward while porting Build236's authenticated portable backup v4 and crash-safe multi-category restore transaction. It also adds Build236's exact-scope capability grant model to the existing Build235 capability planner without replacing Build239's provider routing or quota controls.

## Preserved invariants

- Build237 endpoint allowlist, zero-price constraints, deterministic order and 15-minute BYOK attestation.
- Build239 API-key-bound daily quota cache, 20-RPM guard, account-vs-provider 429 classification and SSE error handling.
- Build227/229 provenance and immutable trusted intent.
- Build235 cost-aware capability catalog; UNKNOWN and PAID remain fail-closed under Free Only.
- Capability grants, exact-action approvals and paid-use authorization remain distinct.
- No arbitrary model-facing shell execution.
- Existing branches remain untouched; this is a new integration fork.

## New integration scope

1. Authenticated AES-256-GCM backup v4 envelope with authenticated header metadata.
2. PBKDF2-HMAC-SHA256 at 600,000 iterations for new exports; bounded legacy-compatible imports.
3. Exact-scope capability requirements and host-owned owner-grant checks.
4. Durable encrypted restore journal, fsync/atomic journal replacement, separate commit marker and startup recovery.
5. Restore rollback for interrupted or partially failed multi-category imports.
6. Tests for tampered headers, invalid KDF bounds, legacy v2/v3 import, missing/broad scopes, process interruption, commit-marker cleanup and exact rollback.

## Validation plan

- Apply and validate Build237, Build239, Build240 backup-v4 and Build240 security/transaction patchers in deterministic order.
- Run full Android compile and unit tests, CodeQL, Android Lint, APK metadata/hash checks and artifact uploads.
- Review test XML and APK diagnostics; do not infer device acceptance from CI.
- Compare Build240 behavior with the independently verified Build236, Build237, Build238 and Build239 candidates.
- Device gates remain: real restore/rollback, process-death interruption, Keystore invalidation, PBKDF2 timing, BYOK confirmation and quota behavior.

## Research basis

- Peer-reviewed ToolPrivBench (Findings of EMNLP 2026): https://aclanthology.org/2026.findings-emnlp.2059/
- AuthBench preprint: https://arxiv.org/abs/2605.14859
- MobiBound preprint: https://arxiv.org/abs/2611.35481
- NIST SP 800-38D: https://csrc.nist.gov/pubs/sp/800/38/d/final
- NIST SP 800-132: https://csrc.nist.gov/pubs/sp/800/132/final
- OWASP Password Storage Cheat Sheet: https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html

Build240 is not a merge or release. Existing verified branches are preserved.
