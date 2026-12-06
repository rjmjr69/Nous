# NOUS v1.10.95 — Build 141

## Adopted from Build 140 & Completed for Build 141
- Adopted Build 140 fail-closed Tink AEAD storage in `SecureKeyVault.kt` (removed embedded auto-vault passphrase and plaintext fallbacks).
- Adopted Build 140 AEAD-only connector token storage, HTTPS enforcement, read-only MCP `tools/list` restriction, and `executeApprovedConnectorAction()` in `NousSkillPackEngine.kt` + `MainActivity.kt`.
- Adopted Build 140 secrets-only GitHub Actions release signing workflows (`.github/workflows/build.yml` and `AetherAI/.github/workflows/build.yml`).
- Hardened `app/build.gradle.kts` so Release tasks fail closed when `AETHER_KEYSTORE_PATH` is unset instead of falling back to debug signing.
- Added safe error handling around `SecureKeyVault.saveProviderKeys()` and `saveLinkedAccountsJson()` in `MainActivity.kt` so Keystore failures surface user feedback cleanly without crashing.
- Flattened the archive root layout (`AetherAI/`, `.github/`, `setup_and_build.sh`) and incremented version to `versionCode = 141` / `versionName = "1.10.95"`.
