# Build382 — permission-safe messaging and diagnostic integrity

**Date:** 2026-12-17  
**Base:** Build381 Adaptive Flow candidate  
**Branch:** `integration/android-permission-safety-build381-20261217`  
**Version:** `1.10.328` / versionCode `382`  
**Status:** implementation and targeted review remediation committed; exact-head validation in progress.

## Included work

- Retains the Build381 Adaptive Flow conversation/composer and original NOUS visual direction.
- Adds owner-session-bound, permission-safe SMS read/reply and Bluetooth handling.
- Binds notification reply approvals to the exact notification instance; a repost using the same notification key cannot silently replace the reviewed reply action.
- Keeps SMS fallback recipient bound to the sender shown in the reviewed notification. A separate inbox match cannot substitute a different recipient.
- Carries the exact message text reviewed by the owner to the notification action or Messages composer.
- Preserves editable empty SMS drafts and keeps correctable validation failures visible in the confirmation dialog.
- Resumes a first-time READ_SMS permission request only for the original filter and still-valid owner session.
- Never sends SMS through SmsManager; composer handoff remains an unsent draft requiring the owner to tap Send.
- Strengthens diagnostic redaction for Basic authorization, complete cookie headers, quoted JSON credential keys and device-derived location fields.
- Keeps conversation transcripts savable when optional source/tool diagnostics would exceed the per-conversation storage budget; optional traces are omitted rather than dropping the transcript.
- Includes attached-document and web/source context in the owner-initiated Copy Chat trace, with redaction and a bounded export.
- Reports fallback state as unrecorded when route evidence is absent.
- Preserves verified source provenance through the task execution result into the chat trace.
- Discloses diagnostic truncation and records denied/failed private-note tool outcomes without exposing note contents.
- Keeps deterministic capability-inventory retries local and gives explicit `/imagine` commands precedence over inventory intent.

## Validation gates

- Exact-head Full/Lite tests, lint, R8/minification, APK assembly and strict size budgets.
- Process-death/no-replay, docs hygiene and continuity.
- Review remediation for all current CodeRabbit findings; no merge while major security/data-integrity findings remain unresolved.
- Verify Full/Lite APK package IDs, versionName/versionCode, byte sizes, SHA-256 and source provenance.
- Physical Galaxy S23 acceptance remains separate from CI and is not claimed by this changelog.
