# Build228 Status — Encrypted Research Workspace

**Version:** 1.10.182  
**Version code:** 228  
**Branch:** feature/build228-encrypted-research-workspace  
**Baseline:** verified Build225 / 1.10.179 / code 225  
**Feature:** Encrypt Research Workspace records at rest and safely migrate existing plaintext data.

## Implemented

- SecureResearchWorkspaceCipher uses existing Android Keystore-backed Tink AEAD through SecureKeyVault.
- Purpose-specific associated data uses `research_workspace_v2`.
- New encrypted SharedPreferences key; legacy plaintext key is read only for one-time migration.
- Atomic migration encrypts first, then commits ciphertext and removes legacy plaintext in the same commit.
- Corrupt, blank or oversized encrypted records fail closed; no fallback to stale plaintext.
- Failed migration preserves the legacy record; failed saves do not claim success or overwrite unreadable data.
- UI explains encryption and surfaces migration/corruption/save status.
- SecureKeyVault allows a bounded 1.5 MB workspace payload while retaining existing limits for other purposes.

## Local verification

- Patch SHA-256: 7c4b2456b8572815b0c9e432700461350095fb44b0f4e24cbf3136081786bf27
- Base64/gzip decode and hash check passed.
- Zero-fuzz dry-run and patch application passed.
- Patched files matched the working tree; idempotency passed.
- Static Build228 validator passed.
- Regression tests added for legacy migration, corrupt and blank ciphertext, migration failure retention, save protection and encrypted reload.
- Full Gradle/JUnit test execution has not yet been completed locally.

## CI status

<badge>CI verified</badge> GitHub Actions run #623 (ID 47265440759) passed patch integrity, Build228 validator, Kotlin/Android compilation, the complete unit-test task, APK generation, CodeQL and Android Lint. APK size: 46,077,938 bytes. APK SHA-256: d837f77e652f09815be980cbe911d790346e0f0545531dfed69b7752b751933b. Physical-device migration/key-invalidation tests and Dropbox archival remain pending.

## Important recovery caveat

The encryption key is device-bound. Android Auto Backup is disabled in the existing manifest. The current Build228 feature does not yet provide portable encrypted export/import. The existing backup/restore workstream must be extended before users treat this workspace as their sole copy. Never silently erase unreadable ciphertext or overwrite it with an empty workspace.

## Next

1. Complete CI and archive verified APK/source/diagnostics.
2. Integrate encrypted workspace export/import into the backup/restore branch.
3. Perform a real Build207/208 plaintext migration test on Android hardware.
4. Add Keystore key-invalidation and process-restart instrumentation tests.
