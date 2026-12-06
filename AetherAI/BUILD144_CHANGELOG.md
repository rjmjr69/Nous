# NOUS v1.10.98 — Build 144

## Summary of Changes
- **Centralized Deep-Control Authorization & Redacted Audit Logging (`NousDeepControlGuard.kt`):** Added `sanitizeAuditTarget()` to redact bearer/API tokens and secrets before persisting audit entries, and added `authorizeAndRecord()` to centralize session-arm checks, package policy enforcement, and audit recording.
- **Structured Approved Connector Payloads (`NousSkillPackEngine.kt` & `MainActivity.kt`):** Validated non-empty approved action text, structured approved `POST` and MCP `tools/call` arguments cleanly, and recorded an audit trail entry when executing approved non-read-only connector actions.
- **Version Bump:** Incremented `versionCode = 144` and `versionName = "1.10.98"` while preserving `applicationId = "com.aetherai.app"` and all Build 140–143 security and edge-to-edge/keyboard fixes.
