# Build373 — credential snapshot integrity and owner-authorized recovery

**Branch:** security/build373-vault-recovery-integrity  
**Base:** Build370 exact head 0ad296480c549809bf7fabd6f30381140ac9ee0e  
**Scope:** fail-safe credential UI saves, authenticated backup snapshot validation, strict linked-account schema validation, and explicit owner-authorized credential recovery from a passphrase-authenticated backup. No permission, dependency, provider, signing or app-version change.

## Security findings addressed

- A failed startup vault read previously left an empty fallback map that could still be submitted by Settings Save & Exit, replacing healthy credentials. Each credential domain now retains an independent read-failure state; ordinary Settings saves skip only the unavailable domain.
- Full System Backup now re-reads both credential domains from the authenticated local vault and refuses to label a backup verified if either read fails or if the visible UI snapshot differs from the authenticated snapshot.
- Linked-account JSON now validates every record, requires a nonblank providerId matching its object key, and validates optional field types. Malformed records fail closed instead of being silently discarded by the UI parser.
- A user-selected portable backup is decrypted and authenticated before the dedicated recovery writer may replace an unreadable local credential domain. Ordinary Settings saves continue to reject unreadable existing ciphertext. Recovery remains scoped to the domains that failed their startup reads.

## Validation required

- Full/Lite unit tests, lint, R8, APK size budgets and process-death workflow.
- Regression tests for malformed/missing/mismatched linked-account provider IDs.
- Verify Settings Save & Exit cannot write fallback credential maps after a failed startup read.
- Verify Full System Backup refuses incomplete or stale credential snapshots.
- Verify authenticated owner restore recovers a damaged credential domain and leaves unaffected credential domains intact.
- Physical ARM64 testing for damaged ciphertext, owner backup restore, Keystore invalidation, reboot and restart.

## Review source

Build370 CodeRabbit review on PR #146 identified the failed-load Settings save, incomplete backup export, damaged-destination restore, and linked-account schema gaps. Build373 addresses the UI snapshot and backup-integrity findings and adds a narrowly scoped explicit restore path; further independent review is required before merge.
