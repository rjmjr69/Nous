# Build230 — Portable Encrypted Research Workspace Backup/Restore

**Target:** NOUS 1.10.184 / versionCode 230  
**Branch:** `feature/build230-workspace-export-import`  
**Baseline:** CI-verified Build228 (1.10.182 / 228)  
**Status:** First implementation staged; GitHub Actions run #664 is validating it.

## Problem

Build228 encrypts the Research Workspace at rest with the Android Keystore-backed Tink AEAD key. This is correct for local confidentiality but the ciphertext is device-bound. Copying that ciphertext to a new installation does not make it decryptable there. The workspace must be exported as part of the existing user-passphrase-encrypted System Backup and re-encrypted with the destination device's Keystore key during restore.

Build229 is a separate fork based on Build227 and does not contain Build228's workspace encryption. Build230 intentionally continues from verified Build228. Do not claim Build230 also includes Build229's trusted-intent changes; those remain separate until a reviewed integration build.

## Design

1. Read the already-decrypted ResearchWorkspaceSnapshot from the Build228 secure store in memory.
2. Serialize a bounded, versioned portable representation (`nous_research_workspace_portable_v1`) containing projects, tasks and evidence only.
3. Embed that JSON in the existing `workspaceData` object. The complete workspace payload is then encrypted by the existing user-chosen passphrase envelope (PBKDF2-HMAC-SHA256 + AES-256-GCM).
4. Do not include the source device's encrypted SharedPreferences ciphertext in newly generated portable backups.
5. During restore, authenticate/decrypt the outer backup first, preflight and validate the portable workspace schema and size before mutating restore targets.
6. If the portable workspace field exists and the owner selected assistant-data restore, decode/normalize the snapshot and call the Build228 secure store's `save()`. That operation encrypts it using the destination installation's own Keystore key and commits atomically.
7. For older backups that lack the portable field, preserve the existing legacy preference-file restore path. On another device, device-bound ciphertext may remain unreadable; it must fail closed and must never fall back to plaintext.

## Data and security boundaries

- Portable JSON exists only in memory inside the outer passphrase-encrypted backup process. It is not written as a standalone plaintext file.
- Provider API keys, linked-account tokens, passphrases and Android Keystore material are not part of the portable workspace object.
- The existing backup envelope remains compatible with supported v1/v2/v3 formats; the portable workspace object is an optional versioned extension inside the encrypted workspace payload.
- Maximum portable workspace plaintext is 1,500,000 UTF-8 bytes; projects/tasks/evidence are bounded by ResearchWorkspacePolicy.
- Import rejects unknown format/schema, oversized payloads, malformed JSON and excessive record counts.
- ResearchWorkspacePolicy normalization removes orphaned records and rejects invalid/non-HTTP(S) evidence URLs.
- Destination save uses the secure store's encrypted, atomic commit. The source device's ciphertext is never imported when a portable object is present.
- No automatic cloud upload, new service, paid API, permission or runtime dependency is introduced.

## Implementation

- `ResearchWorkspacePortableBackup` is a versioned codec for the existing snapshot data classes.
- `SecureKeyVault.serializeWorkspaceData` adds the portable snapshot and excludes the device-bound research preference from new portable backup files.
- `SecureKeyVault.restoreWorkspaceData` preflights the portable payload, skips source ciphertext when portable data exists, and re-encrypts via `ResearchWorkspaceStore.create(context).save(snapshot)`.
- The manifest identifies the portable Research Workspace inclusion.
- Tests cover round-trip of all three record types, unsupported schema, malformed/oversized input, and normalization of orphaned tasks/invalid evidence URLs.

## Verification and acceptance

CI must validate patch application and version, compile the Android project, run the complete unit-test suite, CodeQL, Android Lint and upload artifacts. Inspect the exact JUnit report and APK hash.

Physical-device acceptance is separate:
1. Create a project, task and source record on device A.
2. Export a passphrase-protected System Backup.
3. Install the same or later compatible NOUS version on device B with a different Keystore.
4. Restore using the passphrase and select assistant data.
5. Confirm projects, tasks, notes, retrieval metadata and evidence review states are present after process restart.
6. Confirm the workspace at rest is encrypted with device B's Keystore, not copied from A.
7. Try a wrong passphrase, corrupted portable JSON and oversized payload; each must fail closed without replacing existing workspace data.
8. Restore an older backup without the portable field to confirm backward compatibility and explicit handling of legacy device-bound ciphertext.

## Known limits

- This feature does not export Android Keystore keys or restore Android runtime permission grants.
- A backup still depends on the owner's passphrase and the existing System Backup file; keep a second safe copy.
- Build230 is not a full transactional restore of every System Backup category; the workspace itself is committed atomically after preflight.
- Real cross-device verification requires two physical Android installations and remains an owner/device acceptance step.
