# NOUS Build334 — authenticated backup payload preflight

**Date:** December 11, 2026  
**Branch:** `security/build334-backup-preflight-clean-port`  
**Base:** Build333 clean port `integration/build333-clean-mainline-20261211`  
**Version:** 1.10.321 / versionCode 334  
**Status:** Selectively ported; exact-head CI pending.

## Scope

Build334 ports the previously validated Build332 backup payload preflight from PR #92 onto the clean Build333 chain. PR #92 exact-head CI #2463 passed on `28a8042660f3e8166ee92503013f80b4d5e9eebe`, but that source branch was 134 commits behind main and is not a merge candidate.

## Included

- Metadata-only `BackupPreflightReport` counts for credentials, linked accounts, settings, conversations, trigger rules, pending actions, connectors, preference files/values and Research Workspace records.
- Strict typed V4 payload validation before `RestoredVaultData` is returned to the restore UI.
- Validate nested trigger/action arrays, connector-token objects, preference-file objects and Research Workspace snapshot structure.
- Reject malformed conversation JSON and more than 500 conversations; count malformed individual conversation records as warnings.
- Never expose secret values, connector tokens, preference values, conversation text or workspace content in the report.
- Preserve authenticated Build331 manifest identity checks and V2/V3 legacy compatibility.

## Required validation

- Full/Lite tests, Android Lint, Full/Lite debug APK assembly.
- Exact-head push and PR CI on this clean stacked branch.
- Review diagnostics/evidence for secret and path leakage.
- Preserve existing owner confirmation, category selection and transactional rollback. Preflight does not apply imported values or begin restore mutation.

## Research

- OWASP Input Validation Cheat Sheet: https://cheatsheetseries.owasp.org/cheatsheets/Input_Validation_Cheat_Sheet.html
- JSON RFC 8259 parser limits: https://www.rfc-editor.org/rfc/rfc8259#section-9
- Android Security Tips: https://developer.android.com/privacy-and-security/security-tips
