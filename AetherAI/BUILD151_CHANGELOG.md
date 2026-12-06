# NOUS v1.10.105 — Build 151

## Summary of Changes
- **Service-Specific Connector `POST` Schemas & Exact Argument Preview (`NousSkillPackEngine.kt`, `MainActivity.kt`):**
  - Added `postSchema` (`JSON_ACTION`, `WEBHOOK_TEXT`, `SLACK_DISCORD_TEXT`) to `NousRemoteConnector` with method/schema selectors in *Tools → Skill Packs & Connectors* and blocked read-only `POST` configurations at creation time.
  - Added `buildApprovedPostPayload()` and `buildApprovedConnectorPreview()` so queued mutating connector approvals (`MCP_JSONRPC`, `POST`, `GET`) display the exact HTTP method, schema, endpoint URL, and serialized payload/arguments in the Chat approval banner before execution, and record redacted dispatch/outcome audit entries in `NousDeepControlGuard`.
- **Centralized Phone-Control Authorization & Audit Gate (`PhoneCommandExecutor.kt`):**
  - Routed `PhoneCommandExecutor.execute()` through `NousDeepControlGuard.authorizeAndRecord(...)` across all phone, media, location, SMS, settings, and UI automation commands so every command is policy-checked and recorded in the redacted audit log prior to execution.
- **Expanded Unit Tests (`NousSkillPackEngineTest.kt`):**
  - Added `postSchemaBuildsValidatedServicePayloadsAndPreview` testing `SLACK_DISCORD_TEXT`, `JSON_ACTION`, and exact preview rendering.
- **Signing Key Unchanged:** Left signing keystore configuration untouched as requested while bumping `versionCode = 151` and `versionName = "1.10.105"` (`applicationId = "com.aetherai.app"`, `compileSdk = 35`, `targetSdk = 35`, `minSdk = 26`).
