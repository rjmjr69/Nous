# Build228 Changelog

**NOUS 1.10.182 / versionCode 228**  
**Branch:** feature/build228-encrypted-research-workspace

## Added

- Device-bound encrypted Research Workspace persistence using existing Android Keystore-backed Tink AEAD.
- Purpose-specific associated data for the workspace encryption domain.
- Versioned encrypted storage key and migration from the prior plaintext Build207/208 key.
- Atomic ciphertext write plus legacy-key removal.
- Explicit load states for encrypted, migrated, migration failure, save failure and corrupt data.
- Fail-closed handling for blank, corrupt, oversized or undecryptable ciphertext.
- Save protection against overwriting unreadable stored data.
- UI disclosure of encryption and recovery warnings.

## Changed

- MainActivity now creates the secure store through ResearchWorkspaceStore.create(context).
- ResearchWorkspaceScreen reports storage status and only claims a save succeeded after encrypted commit.
- SecureKeyVault adds a workspace-specific bounded payload limit; existing smaller limits for other purposes remain unchanged.

## Recovery limitations

- Workspace encryption is tied to the device's Android Keystore key.
- Android Auto Backup is already disabled.
- Portable encrypted export/import is not part of Build228 and must be completed through the existing backup/restore workstream before release.
- If a Keystore key is lost or invalidated, ciphertext is preserved but cannot be decrypted by this feature.

## Verification

Patch SHA-256, zero-fuzz application, idempotency and static validator passed locally. Full Android CI passed in run #623 (ID 47265440759). APK SHA-256: d837f77e652f09815be980cbe911d790346e0f0545531dfed69b7752b751933b; size 46,077,938 bytes.
