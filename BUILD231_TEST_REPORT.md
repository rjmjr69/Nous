# Build231 Test Report — Portable Encrypted Research Workspace Backup

**Target:** NOUS 1.10.185 / code 231  
**Branch:** feature/build231-encrypted-workspace-backup-portability  
**CI:** pending

## Local checks passed

- Build231 patch asset decodes from Base64/gzip and matches pinned SHA-256 `9383005477e3fd668b667e0cbadc419b8410e468bb4e3e03819207000c9167c5`.
- Patch applies to the verified Build229 patched source with GNU patch `--fuzz=0`.
- Static validator passes against the resulting source.
- Patcher idempotency check passes on already-patched Build231 source.
- Python syntax checks pass for patcher and validator.
- Source review confirms portable JSON is placed inside the existing passphrase-encrypted backup payload; per-device encrypted workspace ciphertext is excluded from generic preference export and restore.

## Added regression tests

1. Portable export contains workspace JSON but not the fake device-ciphertext prefix.
2. Portable restore re-encrypts with a different destination cipher prefix and reloads projects, tasks and evidence.
3. Restore does not overwrite corrupt device workspace ciphertext.
4. Restore rejects incomplete or oversized portable snapshots.
5. Export fails closed when the local encrypted workspace is unreadable.

## Not yet verified

- Full Gradle/JUnit execution: local wrapper could not download Gradle because network DNS for services.gradle.org was unavailable.
- GitHub Actions result: pending.
- Android Keystore instrumentation / real two-device restore: pending.
- No physical-device or release-signing claim is made.
