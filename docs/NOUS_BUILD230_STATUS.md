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


## Supersession note — 2026-12-04
This experimental branch duplicates the active Build231 encrypted workspace portability work on `feature/build231-encrypted-workspace-backup-portability` and the deeper Build233 research track. Do not merge this branch or treat its Build230 version code as authoritative. The Build231 implementation has stronger fail-closed export checks, destination-key verification and owner-visible restore reporting. This branch is retained only as an isolated experiment; its CI run #664 may finish, but any artifact is not the preferred integration candidate.


## Experimental CI result
- Workflow run #664 / ID 47271609688 completed successfully, including compile, unit tests, CodeQL, Android Lint and artifact upload.
- This confirms the experimental codec and initial restore integration compile and pass its branch test suite.
- It does not make this branch authoritative: Build231's separate portability implementation has stronger fail-closed export status checks, destination-key verification and restore reporting. Do not merge this branch or replace Build231 with it.
- Cross-device device acceptance was not performed.
