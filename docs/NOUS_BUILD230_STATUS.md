# Build230 — Portable Encrypted Research Workspace Backup/Restore

**Target:** NOUS 1.10.184 / versionCode 230  
**Branch:** `feature/build230-workspace-export-import`  
**Baseline:** Build228 CI-verified source, 1.10.182 / code 228  
**Workflow:** [Run #664](https://github.com/rjmjr69/Nous/actions/runs/47271609688) — in progress at initial handoff.

## Implementation staged
- Added `ResearchWorkspacePortableBackup`, a bounded versioned codec for the existing ResearchWorkspaceSnapshot.
- New backups serialize projects, tasks and evidence in memory inside the existing passphrase-encrypted System Backup envelope.
- New portable backups omit the source device's Keystore-bound workspace ciphertext.
- Restore preflights portable data, validates format/schema/size/record limits and normalizes orphaned tasks/invalid evidence URLs.
- When portable data exists, restore skips the old device ciphertext and calls the secure workspace store's save operation so data is encrypted under the destination device's Keystore key.
- Legacy backups without the portable field retain the old preference-file restore path.
- No Keystore key export, plaintext standalone workspace file, new dependency or paid service.

## Regression tests staged
- All three workspace record types round-trip.
- Unknown format/schema rejected.
- Malformed and oversized payloads rejected.
- Orphaned task and invalid evidence URL normalization verified.

## CI gates
- Build228 encrypted workspace patch and validator.
- Build230 patcher and validator.
- Android compile and full unit tests.
- CodeQL and Android Lint.
- APK metadata/hash and artifact uploads.

## Device acceptance still required
Cross-device export on device A and restore on device B with a different Keystore; process-restart persistence; wrong passphrase/corrupt/oversized rejection; legacy backup compatibility. CI cannot prove Keystore portability.

## Boundaries
Build230 continues from Build228 and does not include Build229's trusted-intent changes. Those branches remain independent pending reviewed integration.
