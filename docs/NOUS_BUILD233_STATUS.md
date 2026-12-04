# Build233 Status — Portable Encrypted Research Workspace Backup

**Target:** NOUS 1.10.187 / versionCode 233  
**Branch:** `feature/build233-portable-research-workspace-backup`  
**Baseline:** Build228 / 1.10.182 / code 228  
**Date:** 2026-12-04

## Current state
Research and design complete enough to define the integration boundary. No production source has been changed yet.

## Confirmed existing components
- Build212 portable backup: PBKDF2-HMAC-SHA256, 16-byte salt, 65,536 iterations, 256-bit AES key, 12-byte IV, AES-GCM.
- Build197/Build212 backup manifest, credential and linked-account round-trip checks.
- Build228 device-bound encrypted Research Workspace using existing Tink/Android Keystore AEAD and `research_workspace_v2` purpose AAD.
- The dedicated Build228 workspace snapshot is not yet proven to be included in portable backup.

## Required feature
Export the valid workspace snapshot in memory into the existing passphrase-encrypted portable payload; on restore, validate fully, then encrypt it with the destination device's Keystore key and verify the encrypted commit. Preserve v2 reader compatibility; use a versioned v3 envelope for authenticated header metadata and bounded KDF parameters.

## Research
See `docs/NOUS_BUILD233_PORTABLE_BACKUP_RESEARCH.md` and `docs/NOUS_BUILD233_PORTABLE_BACKUP_DESIGN.md`. Scite full text read for NIST SP 800-132 and SafetyPin; Firecrawl inspected official Android Keystore, Tink, AndroidX DataStore Tink and Android backup references.

## Next
1. Inspect exact Build228 ResearchWorkspaceStore export/import APIs and existing backup restore transaction.
2. Implement dedicated snapshot field and in-memory staging.
3. Add v3 envelope/AAD and bounded KDF metadata while preserving v2 restore.
4. Add cross-device, corruption, oversized, wrong-passphrase, atomicity and read-back tests.
5. Run static validation, unit tests, CodeQL, Android Lint and full APK CI.
6. Device-test export/restore on separate installs and verify key invalidation preserves ciphertext.

## Security gates
Never export Android Keystore or signing keys. Never store/log passphrases. Never restore source-device ciphertext directly. Never mutate local state before full authentication and validation. Never overwrite unreadable destination data. Restore never grants owner approval or restores active session authority.


## Research tool balance snapshot — December 4
Firecrawl 796/1,000 remaining; 250 scrape and 79 search credits used today by endpoint; individual job attribution unavailable. Scite 143/250 used (107 remaining; pay-as-you-go 0). MagicPath 31/50 used (19 remaining). Four Firecrawl feedback submissions were attempted; refunds were not individually confirmed. Use Firecrawl sparingly until the next billing period.


## Authenticated backup envelope v4

The Build233 implementation now also upgrades new system backups to `nous_system_backup_v4`. The existing v3 wrapper was inspected and found to use PBKDF2-HMAC-SHA256 (310,000 iterations) and AES-256-GCM without authenticating the wrapper header as AAD. Build233 v4 binds the format, schema, backup type, KDF name/iterations, cipher, purpose, salt and nonce as GCM associated data. New exports require a 20-character passphrase; v1/v2/v3 restore remains supported.

The v4 test suite includes tampered-header rejection, KDF-bound checks, short-export-passphrase rejection and v2/v3 compatibility. See the design and research docs for NIST SP 800-132, NIST SP 800-38D and OWASP sources. CI is still running; no verification claim until all jobs pass.
