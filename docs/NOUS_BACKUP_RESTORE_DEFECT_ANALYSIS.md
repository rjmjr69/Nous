# NOUS Backup & Restore Defect Analysis — 2026-12-02

## Owner-reported symptoms
- A restore operation displayed a completion/success message, but no expected data appeared in the app.
- Retrying from the Settings restore flow produced another denial/error, similar to the previous attempt.
- Project-name persistence was separately confirmed by the owner after closing and reopening NOUS.

## Source audit (Build209 patched source, based on Build208)
Files inspected:
- `AetherAI/app/src/main/java/com/aetherai/app/SecureKeyVault.kt`
- `AetherAI/app/src/main/java/com/aetherai/app/MainActivity.kt`

### Confirmed defects / risk points
1. **False-positive restore success:** the encrypted restore UI always assigns the success string `NOUS System Backup restored...` after the restore calls, even if `restoreAllConversations()` returns 0 and workspace restore imports zero records. The UI does not report category-level counts or distinguish empty sections from failed imports.
2. **Silent conversation import failure:** `restoreAllConversations()` wraps the entire import in `runCatching { ... }.getOrDefault(0)`. A malformed JSON/message record, store exception, or parsing error is collapsed into a zero count with no error detail. Individual invalid entries are skipped.
3. **Existing-ID collision behavior:** conversation restore skips an imported conversation if the same ID already exists. This is reasonable for duplicate protection but is not reported as skipped/duplicate in the UI.
4. **SAF permission mismatch:** the document picker uses `ActivityResultContracts.OpenDocument()` for reading, but `saveVaultDocumentUri()` attempts to persist both READ and WRITE permissions. The call is swallowed by `runCatching`, and the URI is saved regardless. The importer should persist only the granted read flag for an opened backup, and should not treat persistence failure as proof that a later read will work.
5. **No restore preflight summary:** the UI decrypts a backup but does not first show detected counts (keys, settings, conversations, assistant preference files, trigger rules, pending actions) or clearly state which selected categories contain data.
6. **Restore result is under-specified:** workspace restore returns only trigger/pending counts and ignores preference-file counts; it does not provide a structured report of restored, skipped, rejected and failed records.

### Important distinction about the reported “denied” retry
The code has at least two separate failure surfaces: (a) a passphrase/authentication failure during AES-GCM decryption, and (b) a Storage Access Framework URI permission/read failure. They must be reported separately. Do not weaken encryption, bypass the passphrase, silently fall back to a different key, or claim a successful import when decryption/read fails.

## Required implementation plan
- **Build210:** fix the compile defect in Build209 tool-calling patch and validate CI first; then add a structured restore report and honest completion state.
- Make conversation import return per-item results: imported, duplicate, invalid ID (regenerated), malformed/skipped, and failed. Preserve the original store and continue safely only for independently valid entries.
- Remove broad silent exception swallowing from the restore path. Surface a concise actionable error and retain diagnostic detail without logging secrets, passphrases, API keys, or backup plaintext.
- Preflight decrypted payload and show category counts before the user confirms import.
- Persist only URI permission flags actually granted by the picker. For OpenDocument import, request READ only; for CreateDocument export, use the exact returned write/read grant flags where available. Preserve a usable URI only after confirming access.
- Report “restored X, skipped Y, failed Z” per category; if zero records were imported, say so explicitly and do not show a generic success toast.
- Add tests for valid backup round-trip, wrong passphrase, corrupted ciphertext, empty sections, duplicate IDs, malformed conversation records, legacy v1/v2/v3 compatibility, and URI permission grant handling where testable.
- Verify the restored project/workspace names and other records after process restart.

## Security and compatibility constraints
- Never export or log passphrases, provider keys, OAuth tokens, plaintext backup payloads, or credential-bearing settings.
- Preserve AES-256-GCM and PBKDF2-HMAC-SHA256 format compatibility; do not alter existing backup format unless versioned and migration-tested.
- Do not overwrite existing conversations silently. Duplicate handling must be explicit and predictable.
- A successful decrypt is not the same as a successful restore; these are separate phases and separate statuses.
- CI tests do not replace owner-side Android document-picker and real-device restore acceptance.


## Confirmed Build210 phone retest — 2026-12-02

The owner confirms the Build210 app upgrade works, but provider API keys still are not imported by backup restore. The symptom is now specifically credential restoration; do not treat a successful decrypt, conversation/settings import, or generic restore completion as proof that provider credentials were restored.

Build211 correction:
- Persist the encrypted provider-key blob with synchronous `commit()` rather than fire-and-forget `apply()`.
- Immediately decrypt the persisted blob and compare every nonblank expected provider key against the saved values without logging or displaying key material.
- After the restore callback completes, reload provider keys from the encrypted vault and independently verify the restored key set before the restore UI can report credential success.
- If secure storage or read-back verification fails, surface a specific restore failure instead of silently continuing with a success count.
- Add regression tests for exact key-map persistence comparison, missing keys, changed values and blank entries.

This correction deliberately does not weaken encryption, export plaintext credentials, or overwrite unrelated provider keys. The restored credentials are merged with existing credentials; verification requires the restored nonblank entries to be present after reload.

## PIN auto-unlock retest — 2026-12-02

The owner confirms the PIN behavior is acceptable: a legacy installation may require manual submission on the first successful unlock, after which subsequent correct PIN entries auto-unlock. This is accepted; no further PIN change is required. Do not probe partial PINs or weaken failed-attempt lockout.

## Build211 CI verification — 2026-12-03

Build211 CI run #448 passed for NOUS 1.10.165 / versionCode 211: 45 suites, 185 tests, zero failures/errors/skips. The debug APK is 45,979,722 bytes with SHA-256 `12091aaae17a6b502c57f93d93dcb6d0e1607c9d1f424d527b33b4cc839946c5` (artifact 15673432828). This proves the patch compiles and automated tests pass; real-device credential restore remains unverified until the owner retests.

## Build212 follow-up hardening — in progress

Source review found linked-account credential writes still used asynchronous `apply()`, and restore only independently checked the provider API-key map. Build212 changes linked-account vault writes to synchronous commit plus decrypt/read-back comparison, and independently checks that restored linked-account IDs are present after the restore callback. It also adds Robolectric-backed encrypted backup round-trip tests using dummy credentials and a wrong-passphrase rejection test. No real credential values are included in tests, logs or diagnostics. CI run #451: https://github.com/rjmjr69/Nous/actions/runs/47011134722.


Build212 test-harness adjustment: Robolectric 4.14.1 has an API 35 ceiling while NOUS targets SDK 37. The backup export/import path now uses standard JVM `java.util.Base64` (same unwrapped Base64 representation) so cryptographic round-trip tests can run on the JVM without Robolectric. The test suite uses synthetic values only. Run #449/#450 were superseded/cancelled by concurrency after this correction; run #451 is the authoritative validation attempt.

## Build212 verified CI result — 2026-12-03

Build212 run #451 passed for NOUS 1.10.166 / versionCode 212. JUnit XML independently totals 46 suites / 187 tests, zero failures/errors/skips. Both new encrypted backup tests passed: credential export/import preserves synthetic provider credentials and blank-value filtering; incorrect passphrase is rejected. APK: 45,979,722 bytes; SHA-256 `821c832d18d4526df8f23b5fa002089b7c57c4a3bb51da7125a72127bedff51a`; artifact 15674259019. Diagnostics artifact 15674986310; source artifact 15674139199.

Build212 also commits encrypted linked-account storage synchronously, decrypts/read-backs the persisted JSON, and checks restored linked-account IDs before reporting credential success. This is automated verification only. Owner-side test of an actual backup containing API keys and linked accounts is still required before the defect can be marked device-accepted.
