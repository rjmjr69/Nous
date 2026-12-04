# Build233 Research Report — Portable Encrypted Workspace Backup

**Date:** December 4, 2026  
**Branch:** `feature/build233-portable-research-workspace-backup`  
**Scope:** Extend the existing NOUS encrypted System Backup to include the Build228 encrypted Research Workspace.

## Executive conclusion

NOUS already has the right broad architecture: local workspace records are protected by Android Keystore-backed Tink AEAD, while portable System Backup uses an owner-entered passphrase and standard AES-GCM. The gap is integration: Build228's Research Workspace snapshot is stored separately under a device-bound key and is not included in the existing portable backup payload. The safe solution is to export the valid workspace snapshot in memory, include it inside the already-encrypted portable payload, and re-encrypt it with the destination device's own Keystore key on restore.

Do not export Android Keystore material or attempt to copy device-bound ciphertext between devices.

## 1. Existing code and architecture inspected

### Build212 portable backup
The baseline source archive and patch scripts were inspected. Existing `SecureKeyVault.exportEncryptedVaultBackup` and `importEncryptedVaultBackup` use:
- PBKDF2-HMAC-SHA256;
- 16-byte random salt;
- 310,000 iterations;
- 256-bit derived AES key;
- 12-byte random GCM IV;
- AES-GCM with a 128-bit tag.

Build197 adds a system backup manifest and `workspaceDataJson` for other workspace/preferences data. Build212 adds round-trip credential verification and linked-account persistence verification.

### Build228 local workspace
The Build228 design/status documents were read. The local Research Workspace uses:
- `SecureResearchWorkspaceCipher`;
- existing `SecureKeyVault.encryptLocalData/decryptLocalData`;
- Android Keystore-backed Tink AEAD;
- purpose-specific associated data `research_workspace_v2`;
- a new encrypted preference key and one-time migration from the old plaintext snapshot;
- fail-closed handling for blank, corrupt, oversized or undecryptable ciphertext.

The Build228 documentation explicitly states that portable export/import is still missing. The existing generic system backup's preferences payload does not by itself prove that this dedicated encrypted snapshot is included.

## 2. Primary standards and platform documentation

### Android Keystore
Official Android documentation: https://developer.android.com/privacy-and-security/keystore  
AOSP architecture: https://source.android.com/docs/security/features/keystore

Keystore protects key material from extraction. A portable backup cannot rely on copying the source device's Keystore key. Restore must derive a portable decryption key from the owner passphrase, decrypt in memory and encrypt again using the destination device's Keystore.

### Google Tink Android integration
Tink AndroidKeysetManager source: https://github.com/tink-crypto/tink/blob/1f4cd38874ec0be85f5aa55ba86d95d18c3fd965/java_src/src/main/java/com/google/crypto/tink/integration/android/AndroidKeysetManager.java  
Tink keysets: https://developers.google.com/tink/design/keysets

The source includes an important recovery rule: if a Keystore master key already exists but is unusable, do not silently generate a replacement because existing encrypted data may depend on it. Build228's fail-closed policy is consistent with this.

### NIST SP 800-132
**Recommendation for Password-Based Key Derivation: Part 1: Storage Applications**, DOI https://doi.org/10.6028/NIST.SP.800-132

Scite returned full text, which was read in two 8,000-character pages. It specifies PBKDFs for deriving data-protection keys from passwords/passphrases, requires a random salt of at least 128 bits, and recommends selecting the iteration count as large as possible while remaining acceptable for users. It recommends a minimum of 1,000 iterations in the 2010 publication. It defines a passphrase as typically more than 20 characters.

The existing 16-byte salt meets the 128-bit requirement. Inspection of the actual Build228 patched source confirms v3 uses 310,000 PBKDF2-HMAC-SHA256 iterations and AES-256-GCM. Build233 v4 keeps 310,000 for new exports, bounds accepted metadata to 310,000–600,000, authenticates header metadata as GCM AAD and requires a 20-character passphrase. Existing v2/v3 derivation remains unchanged for legacy files.

NIST announced in 2023 that SP 800-132 would be revised: https://www.nist.gov/news-events/news/2023/05/nist-revise-sp-800-132-recommendation-password-based-key-derivation-part-1. The search did not surface a final revision; continue to check for current drafts before production.

### SafetyPin: Encrypted Backups with Human-Memorable Secrets
Dauterman, Corrigan-Gibbs & Mazières (2020), arXiv:2010.06712: https://arxiv.org/abs/2010.06712

Scite full text was read. SafetyPin protects backup recovery with distributed hardware security modules, threshold encryption and rate-limited recovery. It demonstrates why a short device PIN alone is insufficient for portable encryption, but requires a large HSM service and is not a drop-in local Android library. NOUS should not recreate this infrastructure.

### AndroidX DataStore Tink
Official `AeadSerializer`: https://developer.android.com/reference/androidx/datastore/tink/AeadSerializer  
Release notes: https://developer.android.com/jetpack/androidx/releases/datastore

The `datastore-tink` artifact provides a serializer wrapper around Tink AEAD. The current app already uses Tink AEAD through SecureKeyVault and SharedPreferences. Migrating storage to DataStore solely to use this wrapper would add migration risk without solving the portable backup gap.

### Real-world keyset restore failure
Firebase Android SDK issue #8392: https://github.com/firebase/firebase-android-sdk/issues/8392

This issue documents a failure scenario in which Android Auto Backup can restore encrypted Tink keyset material but not the original Android Keystore master key, leaving the restored keyset unusable. It is a useful counterexample to treating device backup as a portable crypto-key backup.

## 3. Security observations

1. The existing portable envelope is standard PBKDF2-HMAC-SHA256 + AES-GCM; reuse it rather than creating a new encryption system.
2. The existing minimum passphrase length of four characters is too weak for a new portable-backup format. New exports should require a high-entropy multi-word passphrase; legacy v2 backups must remain readable.
3. The existing v2 format does not authenticate a structured header as GCM associated data. A v3 envelope should bind the format identifier, version, KDF parameters and purpose to the ciphertext using AAD.
4. Bound KDF iteration parameters before performing key derivation; otherwise a malicious backup can force excessive CPU use.
5. Fully authenticate/decrypt and validate the whole backup before mutating local state.
6. After restore, the destination workspace must be encrypted under a newly created or existing valid destination Keystore key. Never import the source device's local ciphertext as if it were portable.
7. If the destination workspace is corrupt or the destination key is unusable, preserve the original state and fail closed.
8. The owner must explicitly select the backup file destination and confirm restore. No hidden cloud transfer or auto-export.

## 4. Implementation recommendations

- Add a dedicated `researchWorkspaceSnapshot` payload field; do not assume it is already inside `workspaceDataJson`.
- Expose a safe in-memory export/import method on the Build228 ResearchWorkspaceStore.
- Upgrade new exports to authenticated System Backup v4 while preserving legacy v2/v3 readers.
- Store the KDF identifier and iteration count in the authenticated v4 header and reject out-of-range values before derivation.
- Keep local workspace AEAD purpose AAD `research_workspace_v2`.
- Restore into a staged snapshot, validate schema/size, then atomically encrypt/commit and read back.
- Add a preview/selection UI; never silently overwrite an existing workspace.
- Preserve credentials, approvals and owner session boundaries. Restoring an encrypted backup does not restore approval tokens or owner authorization state.

## 5. Evidence limitations

- NIST SP 800-132 is the 2010 publication; a revision was announced, and its current draft/final status must be checked before release.
- SafetyPin is a research system requiring infrastructure that NOUS does not have.
- The Firebase issue is a real-world failure report, not a universal statement about every Android backup configuration.
- The DataStore Tink serializer is an alternative abstraction, not a required migration.
- No cryptographic benchmark has yet been run on the owner's Android phone. Do not set new iteration counts from desktop measurements.

## 6. Next verification work

Inspect the exact Build228 store API and backup restore transaction, then implement the new field and destination-device re-encryption. Add cross-install tests, corruption/oversize/KDF-bound tests, partial-failure tests and read-back verification. Full CI and real-device testing are mandatory before release.


## Research tool accounting — December 4 refresh
- Firecrawl: 796/1,000 credits remaining. Historical endpoint split today: 250 scrape + 79 search credits used; per-job attribution is unavailable. Four honest feedback submissions were attempted, but individual refund events were not confirmed. Avoid additional heavy Firecrawl scraping until necessary.
- Scite: 143/250 used; 107 remaining; pay-as-you-go 0.
- MagicPath: 31/50 used; 19 remaining.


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

Inspection of the actual Build228 patched source archive corrected the baseline parameters: existing System Backup v3 uses PBKDF2-HMAC-SHA256 with 310,000 iterations, AES-256-GCM, 16-byte salt and 12-byte nonce; the existing v3 UI minimum is 12 characters. Build233 upgrades new exports to v4, binds header metadata as GCM AAD, bounds iterations to 310,000–600,000 and requires a 20-character passphrase. Legacy v2/v3 import remains available.

The implementation is now present in `ci/patch_build233.py` and `ci/validate_build233.py`. It exports the Research Workspace in memory inside the existing encrypted payload, excludes device-bound ciphertext, re-encrypts under the destination Keystore key, and requires explicit replacement confirmation when the destination already has records. The restore dialog has a separate workspace selection. No new encryption library is introduced.

## Research tool accounting — December 4 refresh
- Firecrawl: 796/1,000 credits remaining. Historical endpoint usage today: 250 scrape + 79 search credits; individual job attribution is unavailable. Four honest feedback submissions were attempted; individual refund events were not confirmed.
- Scite: 143/250 used; 107 remaining; pay-as-you-go 0.
- MagicPath: 31/50 used; 19 remaining.
- Avoid unnecessary Firecrawl scraping until the next billing period; verify balances before further intensive research.
