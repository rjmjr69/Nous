# PR #200 credential durability repair — 2026-12-14

Current code head before this note: `cba975fce7e71bc36f9b74e3115e9a0872c85ab4`.

- A credential write now snapshots the previous encrypted blob and its authoritative marker before attempting the new SharedPreferences commit.
- If the commit reports failure, the code immediately restores/removes both values in the SharedPreferences in-memory map and attempts a rollback commit.
- The exception records whether rollback reported durable success. MainActivity stops the remaining linked-account and ordinary settings writes in that same save transaction after a non-durable credential failure, preventing a later preference commit from flushing the rejected candidate.
- Tests cover restoration of previous provider and linked-account values/markers, a subsequent unrelated preference write, and a rollback operation whose durability result is uncertain.
- The earlier faulty test fixture was corrected to use a valid pass-through AEAD so the tests exercise publication/rollback policy rather than decryption failure.
- Fresh exact-head Full/Lite, process-death/no-replay, docs hygiene, continuity and CodeRabbit review are still required. Older runs do not validate this code head.

## Process-death harness follow-up

The prior process-death run `49379464152` did not reach the force-stop/no-replay assertion. The host probe timed out waiting for the foreground launcher result. Captured emulator logs show the NOUS process failed to complete startup while `system_server`, Launcher, SystemUI and the Phone process also experienced startup ANRs; CPU pressure was approximately 94–98% with heavy kernel time. This is inconclusive infrastructure/emulator overload evidence, not a passing process-death test and not an app assertion failure.

The harness now captures `dumpsys activity lastanr`, CPU pressure, `dumpsys cpuinfo`, and ActivityManager process summaries when the probe fails. A fresh exact-head run is required before the process-death gate can be marked successful.

## Malformed authority-marker recovery

- Credential authority markers are now read through a type-checked helper. Ordinary reads fail closed with `SecureVaultReadException` when the marker exists but is not Boolean.
- Authenticated replacement snapshots the raw SharedPreferences marker value instead of calling `getBoolean` before commit. A malformed marker can therefore be repaired by an owner-authenticated provider/linked-account replacement.
- If the replacement commit fails, rollback restores the original raw marker type/value as well as the previous encrypted blob. An unrelated subsequent preference write cannot flush the rejected marker.
- Regression tests cover successful authenticated repair and failed-commit raw-value restoration for both provider and linked-account markers, plus fail-closed ordinary reads. Shared vault test hooks reset after each test.


## Additional migration and restore-boundary regression coverage — 2026-12-15

- Ported the expanded `SecureKeyVaultMigrationValidationTest` cases from the superseded broad PR #194 onto this focused credential branch.
- Added fake-SharedPreferences tests proving a failed credential commit restores the previous in-memory encrypted blob and authority flag, and removes previously absent cache keys rather than exposing an unverified write.
- Added tests proving ordinary credential writes are rejected while a restore journal can still replay, while an authenticated owner restore may write inside its own transaction and ordinary writes resume after the journal reaches a terminal state.
- Retained migration checks for malformed legacy roots, mismatched provider identifiers, malformed residue, authenticated-record precedence and absent-vs-present-blank ciphertext distinction.
- These tests are now part of PR #200's exact source; fresh Full/Lite and process-death CI are required on the new head. No pass is claimed yet.


## Credential migration test compile correction — 2026-12-15 00:33 UTC

- The first PR #200 exact-head Full/Lite run compiled production sources but failed test compilation: `SecureKeyVaultMigrationValidationTest` passed `previousAuthoritative`, while the current helper signature is `previousAuthoritativeValue`.
- Corrected both call sites in commit `91e69a0d38a1959cb4e3beaad29d960f17ab07af`. This is a test fixture/API-name mismatch, not a production credential durability failure. Fresh exact-head Full/Lite CI is required; no pass is claimed.


## Concurrent preference-writer containment — 2026-12-14

A fresh architecture review found that Android Connected Assistants consent and encrypted credential state share the `aether_settings` SharedPreferences file. A failed credential commit can mutate the in-process preference cache before returning false; an independent consent write could otherwise persist that candidate before rollback completes.

Repair:
- Added one process-wide `AetherSettingsPreferenceWriteLock` for the shared preference file.
- Credential blob snapshot, primary commit, and compensating rollback now execute inside that lock as one critical section.
- Every Connected Assistants consent commit uses the same lock, including enable, disable, failure fallback, and retry paths.
- Added a concurrent-writer regression test that blocks the consent writer while a deliberately failed credential commit is rolled back, then verifies that the later consent write cannot persist the rejected credential candidate.

Security invariant: no cooperating writer to `aether_settings` may commit between the credential primary commit and its compensating rollback. Existing consent values, credential formats, and backup formats are unchanged.

Verification: exact-head Full/Lite CI, lint, and process-death/no-replay are pending for the new commits. Do not merge until those checks pass and the fresh review confirms the lock coverage.


The concurrent-writer regression now invokes the same production `AetherSettingsPreferenceWriteLock.commitBoolean` helper used by the Connected Assistants service. It no longer duplicates the synchronization in test code, so the test fails if the real consent writer stops honoring the shared lock.
