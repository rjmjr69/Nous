# Build228 — Encrypted Research Workspace and Safe Migration

**Target:** NOUS 1.10.182 / versionCode 228  
**Baseline:** verified Build225, NOUS 1.10.179 / versionCode 225  
**Branch:** feature/build228-encrypted-research-workspace  
**Status:** Source patch and static validator passed locally; full Android CI passed in run #623 (ID 47265440759).

## Problem

Build207/208 Research Workspace stored project notes, task descriptions, source URLs and retrieved excerpts as plaintext JSON in app-private SharedPreferences. App-private storage is isolated from other ordinary apps, but it is not encryption at rest. A device backup, rooted device, forensic image or other access to app-private storage could expose the workspace. The existing secure vault already has Android Keystore-backed Tink AEAD encryption, so this build reuses that vetted primitive instead of introducing a second cryptographic implementation.

## Implementation

### Device-bound encryption

- Added SecureResearchWorkspaceCipher using SecureKeyVault.encryptLocalData/decryptLocalData.
- Uses purpose string `research_workspace_v2`, which is included in AEAD associated data to prevent ciphertext from being substituted across storage purposes.
- Uses the existing Android Keystore-backed Tink AES-256-GCM AEAD.
- Purpose-specific limits allow up to 1.5 MB plaintext and 2.5 MB base64 ciphertext for this workspace; existing SecureKeyVault data types retain their smaller limits.
- MainActivity now constructs the store through ResearchWorkspaceStore.create(context).

### Versioned storage and migration

- Legacy key: `research_workspace_snapshot_v1` (plaintext).
- New key: `research_workspace_snapshot_encrypted_v2` (ciphertext only).
- On first read, valid legacy JSON is normalized, encrypted, then committed with the legacy key removed in one SharedPreferences commit.
- If encryption or commit fails, the legacy record is retained and the UI reports migration failure.
- If an encrypted key exists but is blank, oversized, corrupt or undecryptable, the store fails closed. It does not fall back to any legacy plaintext record.
- Save operations are encrypted only. If an unreadable encrypted/legacy record is detected, saves are blocked so a new empty snapshot cannot silently overwrite potentially recoverable data.
- UI success messages are shown only after the encrypted commit succeeds.

### Owner-visible storage state

The workspace reports encrypted, migrated, migration-failed, save-failed and corrupt states. It explains that the workspace is encrypted using this device's Android Keystore key and warns the owner not to clear app storage if decryption fails.

## Verification

- Source patch generated against verified Build225 source.
- Patch SHA-256: `7c4b2456b8572815b0c9e432700461350095fb44b0f4e24cbf3136081786bf27`.
- Deterministic gzip/base64 asset decoded and hash-checked locally.
- GNU patch dry-run and application passed with `--fuzz=0`.
- Patched files matched the local working tree; patcher idempotency passed.
- Static Build228 validator passed.
- Regression tests added for legacy migration, corrupt encrypted data, blank encrypted data, failed migration retention, save protection and encrypted persistence.
- GitHub Actions run #623 passed Kotlin/Android compilation, the complete unit-test task, APK generation, CodeQL and Android Lint.
- APK size: 46,077,938 bytes; SHA-256: d837f77e652f09815be980cbe911d790346e0f0545531dfed69b7752b751933b.

## Data recovery and backup limitations

- Android Auto Backup is already disabled in the app manifest. The new workspace data is device-bound and is not automatically portable to another phone.
- The separate NOUS backup/restore workstream must add an explicit owner-authorized encrypted export/import path before users rely on this workspace as their only copy.
- If the Android Keystore key is invalidated or lost, the encrypted snapshot cannot be decrypted by this feature. The UI preserves the ciphertext and does not silently erase it.
- No key export, passphrase recovery or cloud sync is introduced in this build.

## Next steps

1. Pass full Android CI and inspect the APK.
2. Add a secure encrypted export/import path to the existing backup/restore workstream.
3. Add instrumentation tests for actual Android Keystore behavior, key invalidation and process restart.
4. Test migration on a device containing a real Build207/208 plaintext workspace before release.
