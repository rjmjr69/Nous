# NOUS Build332 status — December 11, 2026

## Candidate

- Branch: `security/build332-backup-payload-preflight`
- Base: `security/build331-authenticated-backup-manifest-consistency` (Build331 PR #84, stacked on Build330 PR #83)
- Version: 1.10.319 / versionCode 332
- Status: implementation committed; exact-head CI not yet confirmed.
- No APK or successful validation is claimed yet.

## Roadmap feature

Harden backup/restore so an authenticated backup's decrypted contents are structurally validated and summarized before the app begins applying imported owner data.

## Implemented

- Adds `BackupPreflightReport`, a metadata-only summary of credentials, linked accounts, settings, conversations, trigger rules, pending actions, connectors, preference files/values and Research Workspace record counts.
- Does not include credential values, connector tokens, preference values, conversation text or workspace content in the report.
- V4 import now validates required top-level types for keys, settings, linked-account JSON, conversation JSON and workspace data.
- Preflight validates nested trigger-rule and pending-action arrays, connector-token object shape, preference-file object shape and Research Workspace snapshot structure.
- Rejects malformed top-level JSON and invalid nested structures before `RestoredVaultData` is returned to the restore UI.
- Caps V4 backup conversations at 500, matching `recordRestoreConversationIntent`'s existing maximum rollback-journal tracking count.
- Counts structurally malformed individual conversation records as warnings, preserving the existing behavior of skipping those records instead of exposing their contents.
- Legacy V2/V3 import path remains unchanged.

## Tests added

- Metadata-only summary counts across backup categories.
- Verifies report output does not contain fixture credential/token values.
- Rejects malformed conversations JSON.
- Rejects workspace data with the wrong top-level type.
- Rejects malformed nested connector category type.
- Rejects more than 500 conversations.
- Existing V2/V3 compatibility and V4 authenticated-manifest tests remain in the suite.

## Validation

Pending exact-head Full/Lite tests, Android Lint and Full/Lite debug APK assembly. Do not claim green CI until the exact latest commit passes.

## Safety boundaries

- Preflight is read-only and occurs during decrypt/import before any restore transaction begins.
- It does not write preferences, credentials, conversations, trigger rules, connectors or Research Workspace data.
- Existing owner-confirmed restore selections and transactional rollback remain in place.
- No automatic restore, background restore, new permission or credential export is added.
- Build332 does not claim physical-device restore acceptance.

## Research

- OWASP Input Validation Cheat Sheet: https://cheatsheetseries.owasp.org/cheatsheets/Input_Validation_Cheat_Sheet.html
- Android Security Tips — input validation: https://developer.android.com/privacy-and-security/security-tips
- JSON RFC 8259 implementation limits: https://www.rfc-editor.org/rfc/rfc8259#section-9

## Next steps

1. Run exact-head CI and diagnose any test failures.
2. Add restore-preview UI only after the preflight contract is green, keeping all summary fields metadata-only.
3. Add end-to-end tests proving malformed authenticated payloads fail before the rollback journal or owner data is mutated.
4. Integrate Build332 after Build331's Penpot base is integrated in order; do not merge a stacked child independently.
