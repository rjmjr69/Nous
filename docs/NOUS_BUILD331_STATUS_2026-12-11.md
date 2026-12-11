# NOUS Build331 status — December 11, 2026

## Candidate
- PR: https://github.com/rjmjr69/Nous/pull/84
- Branch: `security/build331-authenticated-backup-manifest-consistency`
- Base: Build330 PR #83 / `feature/build330-penpot-pin-consistency`
- Version: 1.10.318 / versionCode 331
- Latest branch head at this status: `5bdd45dc8154e57f3160fc28c7e9e5ab6e37fa2b`
- Source changes: SecureKeyVault V4 manifest validation; independent authenticated backup fixture tests; version bump; changelog. CI routing supports push on Build331 and PR validation against Build330.

## Research finding
V4 export writes an encrypted payload manifest containing product, backup type and format version. The AES-256-GCM envelope authenticates its header metadata, and import already validates the manifest schema version, but it did not check that the inner manifest product and backup type agreed with the outer authenticated envelope.

Android's official Auto Backup documentation states that `noBackupFilesDir` is excluded from automatic backup. The restore transaction journal remains intentionally device-local and must not be treated as portable backup content. User-exported system backups use the explicit encrypted V4 envelope and user-selected document location.

## Implemented
- V4 import now requires the encrypted payload's `backupManifest` object.
- Requires `formatVersion=4`.
- Requires `product=NOUS`.
- Requires `backupType=FULL_SYSTEM_BACKUP`, matching the authenticated envelope.
- Legacy V2/V3 import paths are unchanged.
- Existing AES-256-GCM, PBKDF2-HMAC-SHA256 work factor bounds, AAD and payload-size limits are unchanged.
- Adds independently constructed, correctly authenticated AES-GCM fixtures for a valid manifest, mismatched product and mismatched backup type. Negative tests reach the manifest checks after successful decryption.
- No new dependency, permission, backup category, credential export or restore side effect.

## Validation
- Exact-head push CI #2375 and PR CI #2376 both passed Full/Lite tests, Android Lint, Full/Lite debug APK assembly, source archive, diagnostics and report uploads. Build330 base refresh #2378 passed. Debug APK artifacts: [PR CI #2376](https://github.com/rjmjr69/Nous/actions/runs/48752519314). Full ~48 MB SHA-256 `21de884123eb8663665f44f123bf744619b77896d96131cebf8e52e4b75ab96c`; Lite ~26 MB SHA-256 `47d4b0cd65bb22818a3e6c10c431938a9afa7008127dc42d233379e543617a9e`. Unsigned debug packages only; no device acceptance.
- Exact-head PR CI #2376 passed.
- Build330 parent workflow #2378 passed after adding Build330 as an allowed stacked PR base.
- No Build331 green CI, APK or device acceptance is claimed.

## Next
1. Inspect #2375 Full/Lite test output, especially all V4 and V2/V3 compatibility tests.
2. Confirm #2376 runs on the same source head and completes Full/Lite tests, Lint and debug APK assembly.
3. Inspect any compatibility failures before modifying the V4 validation contract.
4. Keep PR #84 draft and stacked on #83; no merge, signing or distribution authorization.
