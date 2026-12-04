# Build231 — Portable Encrypted Research Workspace Backup

## Problem

Build228 encrypts Research Workspace snapshots with the Android Keystore. This protects local data at rest but makes the stored ciphertext device-bound. Copying that ciphertext into a System Backup would create a misleading backup that cannot be decrypted on another device.

## Design

1. Load the workspace through `ResearchWorkspaceStore`, using its normal corruption/migration checks.
2. Serialize the normalized project/task/evidence snapshot as bounded JSON.
3. Place that JSON inside the existing passphrase-encrypted System Backup payload. The outer backup uses PBKDF2-HMAC-SHA256 (310,000 iterations) and AES-256-GCM.
4. Never export the Android Keystore key or the local ciphertext.
5. Exclude `nous_research_workspace` from generic SharedPreferences export.
6. On restore, validate the snapshot schema, required arrays, maximum byte size and collection limits.
7. Re-encrypt using the destination device's Android Keystore-backed Tink AEAD, persist with commit, load back and compare normalized records.
8. Ignore any `nous_research_workspace` preference file found in an older backup; it may contain ciphertext tied to a different device.

## Fail-closed rules

- Backup export fails if the local encrypted record is corrupt, blank, oversized, undecryptable, or legacy migration failed.
- Restore fails if destination workspace storage is already corrupt or its migration failed. Existing ciphertext/legacy data is retained.
- Restore rejects missing required arrays, unsupported schema versions, oversized JSON and excessive project/task/evidence counts.
- Old backups without `researchWorkspaceSnapshot` remain importable, but do not restore the Research Workspace.
- No plaintext workspace data is written to SharedPreferences or logs. The plaintext exists only in memory inside the outer encrypted backup workflow.

## Owner experience

The existing Assistant data restore category now explicitly names Research Workspace. Restore summaries include the number of imported projects, tasks and evidence records. No additional permission or action approval is granted by restoring workspace records.

## Verification still required

- Full GitHub CI and regression tests.
- Physical-device backup creation and restore to a second installation/device.
- Confirm destination ciphertext is newly generated and readable after process restart.
- Confirm wrong passphrase and corrupt destination data preserve existing data.
