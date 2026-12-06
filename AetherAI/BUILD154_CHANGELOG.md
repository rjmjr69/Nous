# NOUS v1.10.108 — Build 154

## Summary of Changes
- **Skill Pack Presets & JSON Import/Export (`NousSkillPackEngine.kt`):**
  - Added built-in `presetPacks()` (`/research`, `/brief`, `/audit`) and `installPresetPacks(context)` so skill packs can be seeded without duplicating existing slash commands.
  - Added `exportSkillPacksJson(context)` and `importSkillPacksJson(context, jsonText, replaceExisting)` for portable backup and sharing of custom skill packs.
- **Trigger Rule Toggle, Pending Dismissal & Connector Approval Execution (`NousTriggerEngine.kt`):**
  - Added `toggleRuleEnabled(context, ruleId)` and `dismissPendingAction(context, pendingId)`.
  - Added `isConnectorWriteAction(action)` and `approveConnectorWriteAction(context, pendingId)` to execute approved `MCP_CALL:` connector actions and clear them from the pending queue on success.
- **Version Bump:** Incremented `versionCode = 154` and `versionName = "1.10.108"` while keeping `applicationId = "com.aetherai.app"`, `compileSdk = 35`, `targetSdk = 35`, `minSdk = 26`, and existing signing configuration intact.
