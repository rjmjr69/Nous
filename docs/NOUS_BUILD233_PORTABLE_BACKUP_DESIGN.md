# Build233 — Portable Encrypted Research Workspace Backup

**Target:** NOUS 1.10.187 / versionCode 233  
**Branch:** `feature/build233-portable-research-workspace-backup`  
**Baseline:** Build228 / 1.10.182 / code 228  
**Status:** Build233 patcher, validator and regression tests are committed; generated Kotlin source is not yet CI-verified.

## 1. Objective

Extend the existing encrypted System Backup & Restore workflow so it can safely carry the Build228 Research Workspace across devices. The current workspace snapshot is encrypted with the source device's Android Keystore key. That is appropriate for local at-rest protection, but the key is device-bound and cannot be exported. A backup must therefore transport the workspace inside the existing user-passphrase-encrypted backup envelope, then re-encrypt it under the destination device's own Keystore key after restore.

This is not a second backup system. Reuse the existing NOUS encrypted backup, its owner-selected passphrase, the existing JSON manifest and the Build228 workspace store/cipher.

## 2. Existing implementation discovered

The Build228 branch contains the existing backup/restore pipeline and the Build228 encrypted workspace:
- Build197/Build212 code adds `SecureKeyVault.exportEncryptedVaultBackup` and `importEncryptedVaultBackup`, credential round-trip tests, backup manifest and `workspaceDataJson` support.
- Existing portable backup uses PBKDF2-HMAC-SHA256, 16-byte random salt, 310,000 iterations, a 256-bit AES key, a 12-byte random IV and AES-GCM with a 128-bit authentication tag. Existing v3 exports require a 12-character passphrase.
- Build228's local Research Workspace uses the existing Android Keystore-backed Tink AEAD through `SecureKeyVault.encryptLocalData/decryptLocalData`, purpose AAD `research_workspace_v2`, an encrypted storage key and one-time migration from a plaintext legacy key.
- Existing System Backup serializes several workspace/preferences domains, but Build228's separate encrypted Research Workspace snapshot is not yet part of portable export/import.

Do not export the Android Keystore key, Tink keyset master key, Android app-signing key or any other device-bound/production key. The existing source-device ciphertext cannot be decrypted on a new device.

## 3. Backup flow

1. Owner explicitly starts System Backup and enters the owner-selected backup passphrase.
2. The app loads the Research Workspace through its existing store. It must receive a valid, fully decrypted in-memory snapshot; corrupt/blank/oversized/unreadable local state blocks export and is never replaced with an empty snapshot.
3. Normalize the snapshot to a versioned JSON schema and validate its size and record counts.
4. Add it as a dedicated `researchWorkspaceSnapshot` field in the portable backup payload, separate from generic preferences and connector tokens.
5. Encrypt the entire payload using the existing portable backup envelope (with a new format version for stronger header binding).
6. Decrypt the completed backup in memory and verify the manifest, selected data sections and snapshot round-trip before writing the destination file.
7. Write only to the owner-selected Storage Access Framework destination. Require a successful output stream and read-back verification before reporting success.

No plaintext workspace snapshot may be written to a temporary file, Downloads folder, log, diagnostic artifact or cloud destination.

## 4. Restore flow

1. Read a bounded encrypted backup file and validate its outer structure before deriving any key.
2. Support the existing Build212/Build228 backup format for backward compatibility.
3. Decrypt and authenticate the entire backup before any app state mutation.
4. Validate the manifest, workspace schema version, record counts, data types and size limits.
5. Present a restore preview and selection. Do not silently replace existing workspace data.
6. If the owner confirms restore, stage the workspace snapshot in memory.
7. Pass the validated snapshot to the Build228 workspace store's import path. That path must encrypt it with the destination device's current Android Keystore/Tink AEAD and the same purpose AAD `research_workspace_v2`.
8. Commit the encrypted workspace and verify it by reading it back through the store.
9. Only after successful commit may the UI report success. If any step fails, preserve existing encrypted data and report which sections were not restored.

The destination device receives new device-bound ciphertext. The portable passphrase is never stored in preferences or logs.

## 5. Backup format evolution — implemented v4

Existing System Backup v3 uses PBKDF2-HMAC-SHA256 with 310,000 iterations, a random 16-byte salt, AES-256-GCM and a random 12-byte nonce. Its header is not authenticated as GCM associated data. Existing v3 export UI requires a 12-character passphrase.

Build233 upgrades new exports to `nous_system_backup_v4` rather than changing legacy interpretation. It binds the format, schema, backup type, KDF name and iteration count, cipher, purpose, salt and nonce as AES-GCM associated data. New exports use 310,000 PBKDF2 iterations, bounded by the reader to 310,000–600,000, and require a 20-character passphrase. The v1/v2/v3 readers remain available for legacy restore.

V4 metadata is parsed and bounded before expensive derivation. Tampered authenticated header fields must fail GCM authentication. The passphrase is never stored in preferences or logs; PBEKeySpec password material and derived key byte arrays are cleared after use.

No new cryptographic library is added. PBKDF2-HMAC-SHA256 and AES-256-GCM are reused; Android Keystore/Tink continues to protect local Research Workspace data. The portable envelope is a separate passphrase-protected transport layer, not a replacement for local device-bound encryption.

## 6. Security and data-integrity rules

- Reuse the existing vetted Android Keystore/Tink local encryption; do not implement a second local encryption engine.
- Portable encryption is a separate layer protected by an owner-entered high-entropy passphrase.
- The backup envelope must authenticate all security-relevant header metadata using AEAD associated data.
- Use cryptographically random salt and nonce; never reuse a nonce with the same derived key.
- Clear `PBEKeySpec` password material after derivation and never log passphrases, keys, tokens, workspace text or ciphertext contents.
- Reject unsupported format/KDF identifiers, malformed base64, invalid salt/nonce lengths, out-of-range iteration counts, truncated ciphertext, invalid authentication tags, oversized files and malformed workspace JSON.
- Never replace an existing Android Keystore key if it is present but unusable. Tink's AndroidKeysetManager explicitly treats this as a hard error because encrypted data may depend on that key.
- Never fall back from corrupt encrypted workspace data to stale plaintext legacy data.
- Do not mutate preferences, credentials, conversations or workspace until the full backup has been decrypted and validated.
- Preserve current data on any failure. Use an atomic encrypted commit for the workspace and verify read-back.
- Do not export app signing keys, Android Keystore private material, owner session state, approval tokens, transient job approvals or device permissions.
- Keep paid provider keys inside the encrypted portable backup only if the owner explicitly selects the credentials section; never include them in research-only export by default.

## 7. Research findings and reuse decisions

- **Android Keystore:** official Android guidance states Keystore key material is non-exportable and protected from extraction. This is a platform property, not an obstacle to work around. Re-encrypt restored data under a newly generated destination key.
- **Google Tink AndroidKeysetManager:** source code refuses to silently generate a replacement master key when an existing key is unusable, because existing ciphertext may rely on it. Preserve this fail-closed behavior.
- **NIST SP 800-132:** read full text through Scite. It specifies PBKDF2 for deriving data-protection keys from passphrases, requires at least a 128-bit random salt, recommends selecting the largest iteration count users can tolerate, and defines a passphrase as typically more than 20 characters.
- **SafetyPin (Dauterman, Corrigan-Gibbs & Mazières, 2020):** full text read through Scite. Its recovery protocol relies on a distributed HSM cluster and threshold cryptography; it is not a drop-in or appropriate dependency for a standalone, free-first NOUS app. It illustrates the security/usability tradeoff when users have only memorable secrets.
- **AndroidX DataStore Tink `AeadSerializer`:** official API exists in `androidx.datastore:datastore-tink` 1.3.0, but NOUS already uses Tink AEAD through SecureKeyVault. Do not migrate storage to DataStore merely to adopt a wrapper abstraction.
- **Firebase Android SDK issue #8392:** a documented failure case where Android Auto Backup restored an encrypted Tink keyset without the original Keystore master key. This reinforces the need to exclude device-bound key material and re-encrypt after portable restore.

## 8. Required regression and security tests

- Existing v2 encrypted backup imports unchanged.
- New v3 backup round-trips credentials, linked accounts, settings, conversations and a Build228 Research Workspace snapshot.
- Cross-device simulation: decrypt on device A, re-encrypt with distinct device-B Keystore key, and successfully reload on B.
- Wrong passphrase, tampered header, modified ciphertext, invalid tag, truncated file and malformed JSON all fail before mutation.
- Unknown format/KDF, too-low/too-high iteration count, invalid salt/nonce and oversized backup are rejected.
- Workspace snapshot version mismatch and oversized snapshot fail closed.
- Existing corrupt/blank encrypted workspace is never overwritten.
- Import commit failure preserves prior encrypted workspace and reports failure.
- Backup export refuses unreadable workspace and never writes a partial file.
- Passphrase/key material is not persisted or logged.
- Backup manifest accurately identifies included/excluded domains.
- All tests include owner/guest boundaries and confirm backup restore does not recreate owner approval or session state.

## 9. Implementation plan

1. Inspect exact Build228 `ResearchWorkspaceStore` APIs and existing Build212 backup/import transaction before writing code.
2. Add explicit workspace snapshot export/import methods to the existing store; keep plaintext in memory only.
3. Extend `RestoredVaultData` and portable backup payload with a dedicated workspace field.
4. Add a new backup format version with authenticated header metadata and bounded KDF parameters; preserve v2 reader.
5. Add restore preview, selection and atomic destination-device re-encryption.
6. Add validator and unit tests for all cases above.
7. Run source validator, patch idempotency, full Gradle tests, CodeQL, Android Lint and APK build.
8. Add real-device tests for export on one install and restore on a clean install/device, including Keystore invalidation and failed-restore preservation.

**No release or merge is authorized by this design.**

## December 4 implementation correction — authenticated v4 envelope

The current Build228/Build230 code was inspected directly before implementing this branch. Its existing backup wrapper is **v3**, using PBKDF2-HMAC-SHA256 at 310,000 iterations and AES-256-GCM, but it does **not** pass wrapper metadata to GCM as associated authenticated data. Therefore Build233 introduces **v4**, rather than incorrectly describing the current v3 wrapper as already having authenticated metadata.

### New v4 envelope
- Format: `nous_system_backup_v4`; schemaVersion 4; backupType `FULL_SYSTEM_BACKUP`.
- KDF: PBKDF2-HMAC-SHA256, 310,000 iterations for new exports; accepted v4 import range 310,000–600,000.
- Cipher: AES-256-GCM, 128-bit authentication tag, 16-byte random salt and 12-byte random nonce.
- GCM AAD canonically binds product, format, schema version, backup type, KDF name, iteration count, cipher, purpose, salt and nonce. Header alteration therefore causes authentication failure.
- New exports require a passphrase of at least 20 characters. Legacy v1/v2/v3 imports remain supported and retain their old non-AAD decryption path.
- Input and encrypted payload sizes are bounded. KDF values are validated before expensive derivation.
- PBEKeySpec and temporary password character arrays are cleared after key derivation.
- The portable Research Workspace snapshot remains inside the outer encrypted backup. It is never written as a separate plaintext file.

### Standards review
- NIST SP 800-132 specifies password-based key derivation techniques for protecting stored data and data-protection keys: https://doi.org/10.6028/NIST.SP.800-132
- NIST SP 800-38D defines GCM as authenticated encryption with associated data: https://doi.org/10.6028/NIST.SP.800-38D
- OWASP Cryptographic Storage Cheat Sheet recommends authenticated encryption and careful key management: https://cheatsheetseries.owasp.org/cheatsheets/Cryptographic_Storage_Cheat_Sheet.html

The current 310,000-iteration cost is retained for compatibility and mobile performance; benchmark on real low-end Android hardware before increasing it. The 600,000 upper bound is a parser limit, not a claim that every device should use that work factor.


## Implementation update — December 4

The Build233 patcher now adds a portable Research Workspace package inside the existing encrypted `workspaceDataJson` envelope, exports only normalized data in memory, and re-encrypts the snapshot under the destination phone's Android Keystore key. It excludes source-device workspace ciphertext and never exports Keystore keys.

The restore dialog now has an independent Research Workspace checkbox. If the destination already contains projects, tasks or evidence, the owner must separately check **Replace existing Research Workspace**. Without that confirmation, restore fails before other restore categories are changed. Corrupt or migration-failed destination data is preserved. The local encrypted commit is read back and verified.

The same patcher upgrades new outer backup exports to `nous_system_backup_v4` with authenticated header metadata while preserving legacy v2/v3 readers. No new crypto library is introduced.

**Verification:** CI run #718 was cancelled during rapid branch updates. No successful Build233 compile/test/CodeQL/Lint/APK result is claimed. Physical-device testing remains required.


## Restore selection and replacement safety

The restore dialog exposes Research Workspace as its own category, separate from assistant persona, memory, skills and safety preferences. If the destination already contains any project, task or evidence records, a second explicit owner checkbox is required to replace it. With no confirmation, restore returns before changing other restore categories. Corrupt, migration-failed or unreadable local workspace data is preserved. The destination store re-encrypts the imported snapshot under its own Keystore key and verifies the encrypted read-back.
