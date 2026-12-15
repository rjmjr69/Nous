# PR #200 credential durability repair — 2026-12-14

## Live branch checkpoint — 2026-12-15

**Current code checkpoint inspected:** `59715a08bf02eeda493632e59a2e3263b5865c92`.  
**Exact-head CI:** no workflow run found for this SHA. Earlier all-green Full/Lite, process-death, docs and continuity runs on `35cbcf88018ca7d9d1fb8f437e6a854bcf4f56b4` are historical, not current-head validation.  
**Review:** 19 current inline review threads remain unresolved. Source inspection confirms the malformed-marker authenticated replacement path, raw-type rollback, credential/consent/quota shared lock, valid pass-through AEAD fixtures, and verified-restore entry points are present in the current code/tests. The consent test's documented limitation remains: it exercises the shared production lock helper rather than every service call site; the current AppFunctions service call site routes through that helper.  
**Integration:** branch is behind main and not merge-ready. Review overlap with #195 before merge. See the main active handoff and forensic audit for authoritative live status.

Current code head before this note: `cba975fce7e71bc36f9b74e3115e9a0872c85ab4`.

- A credential write now snapshots the previous encrypted blob and its authoritative marker before attempting the new SharedPreferences commit.
- If the commit reports failure, the code immediately restores/removes both values in the SharedPreferences in-memory map and attempts a rollback commit.
- The exception records whether rollback reported durable success. MainActivity stops the remaining linked-account and ordinary settings writes in that same save transaction after a non-durable credential failure, preventing a later preference commit from flushing the rejected candidate.
- Tests cover restoration of previous provider and linked-account values/markers, a subsequent unrelated preference write, and a rollback operation whose durability result is uncertain.
- The earlier faulty test fixture was corrected to use a valid pass-through AEAD so the tests exercise publication/rollback policy rather than decryption failure.
- Fresh exact-head Full/Lite, process-death/no-replay, docs hygiene, continuity and CodeRabbit review are still required. Older runs do not validate this code head.

## Process-death harness follow-up

The prior process-death run `49379464152` did not reach the force-stop/no-replay assertion. The host probe timed out waiting for the foreground launcher result. Captured emulator logs show the NOUS process failed to complete startup while `system_server`, Launcher, SystemUI and the Phone process also experienced startup ANRs; CPU pressure was approximately 94–98% with heavy kernel time. This is inconclusive infrastructure/emulator overload evidence, not a passing process-death test and not an app assertion failure.

The current host probe captures service state, resumed activity and filtered logcat. It does **not** capture `dumpsys activity lastanr`, CPU pressure, `dumpsys cpuinfo` or ActivityManager process summaries; do not rely on those diagnostics until the harness is extended. A fresh exact-head run is required before the process-death gate can be marked successful.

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


The concurrent-writer regression directly invokes the production `AetherSettingsPreferenceWriteLock.commitBoolean` helper. **Coverage limitation:** it proves the helper serializes writes, but does not independently prove that every Connected Assistants service call site continues to use the helper. Current production call sites were inspected and route enable/disable/failure/retry commits through it; a future service-level test should exercise the service path through an injectable persistence seam rather than calling the helper directly.

## OpenRouter quota writer integration — 2026-12-15

- OpenRouter free-quota snapshots, attempt windows, block markers and clear/reset commits share the same `AetherSettingsPreferenceWriteLock` used by encrypted credential snapshot/commit/rollback and Connected Assistants consent.
- A quota refresh or 429 update can no longer commit to `aether_settings` while a credential candidate is exposed in the SharedPreferences process cache awaiting rollback.
- Added a latch-based regression test that holds the coordinator lock, starts a quota write on another thread, verifies no quota value is committed while the lock is held, and confirms the write resumes after release.
- The test establishes lock participation; it does not yet simulate a failed credential disk commit and quota writer in one end-to-end transaction. Exact-head CI and review remain required.


## Emulator CI research and profile adjustment — 2026-12-15

The process-death run `49435747215` failed before the replay assertion: emulator logs show repeated startup ANRs in `com.android.phone` and NOUS while the virtual device was under severe CPU/kernel pressure. This is not evidence that the durable replay guard failed, but it remains a failed acceptance gate.

The host-side process-death check does not need Google Play, telephony, SystemUI, Messages, or screenshot rendering. Android's official Automated Test Device (ATD) guidance says AOSP ATD images remove preinstalled apps and background services not needed for app logic tests, including Dialer, SystemUI, Settings and telephony-related services, and reduce CPU/memory consumption. The official guidance currently documents AOSP ATD at API 30. The app's declared minimum SDK is 26, so API 30 is a supported execution target for this specific persistence/idempotency probe.

Change:
- Use API 30 + `aosp_atd` for the isolated process-death CI probe.
- Disable animations.
- Keep the test's exact first-dispatch, full force-stop, fresh-process replay and side-effect-count assertions unchanged.

This is a CI reliability optimization only. It does not replace API 35+ compatibility tests or physical ARM64 owner-device acceptance. A successful ATD run proves the durable replay invariant on the tested API 30 environment only.

Research:
- Android ATD resource/removed-component guidance: https://developer.android.com/studio/test/managed-devices
- Emulator runner supported target options: https://github.com/ReactiveCircus/android-emulator-runner



## Shared settings-writer audit — 2026-12-15

A follow-up forensic pass found that MainActivity still had many direct SharedPreferences.Editor.apply()/commit() calls against the shared `aether_settings` file. Locking only credential and quota-specific methods was insufficient: a later unrelated editor write could persist the entire in-memory preference map after a failed credential commit.

The fix now wraps every MainActivity `aether_settings` SharedPreferences instance in `AetherSettingsPreferenceWriteLock`. Its SharedPreferences proxy returns an Editor proxy that serializes both chained `commit()` and `apply()` calls on the same monitor and returns itself from every mutator so chaining cannot escape the lock. SecureKeyVault backup/restore paths wrap the dynamic `aether_settings` file as well. NousAppFunctionService and OpenRouterFreeQuotaManager continue to use the same commit helper.

Regression coverage includes a Robolectric test proving chained commit/apply execute while the shared monitor is held, a raw-editor helper test, and a CI source-contract check that verifies the MainActivity, backup/restore, app-function and quota writer paths all use the shared boundary. This closes the unrelated-writer flush path that the first credential-only lock would have left open.


## Shared writer fence completion — 2026-12-15

- `OpenRouterFreeQuotaManager` routes quota snapshot/attempt/block/clear commits through `AetherSettingsPreferenceWriteLock.commit`, so background quota refreshes serialize with credential snapshot, commit and compensating rollback.
- `SecureKeyVault.restoreWorkspaceData` and `rollbackSystemRestore` now obtain the `aether_settings` editor through `backupPreferenceFile(context, fileName)`. This wraps only the credential-bearing preference file and leaves unrelated preference files unchanged.
- The Build378 acceptance contract now asserts both restore writer call sites use the shared helper, rather than merely checking that the helper exists. This closes a review gap where the helper had been introduced but the restore paths still bypassed it.
- Fresh exact-head Full/Lite, process-death/no-replay and independent review are required after these changes. The previous review's quota/restore writer findings are addressed in source; no validation pass is claimed until CI completes.


## Legacy cleanup writer audit — 2026-12-15

A follow-up audit found four remaining aether_settings cleanup commits in SecureKeyVault that used the supplied editor directly after authenticated read-back: provider and linked-account migration cleanup, plus their resume-after-interruption paths. They now call AetherSettingsPreferenceWriteLock.commit(...) even when the caller supplied a raw SharedPreferences instance. This prevents those paths from bypassing the shared writer monitor.

The source-contract test now asserts all four cleanup commits use the shared lock. The rollback-failure regression also performs a later unrelated preference write after the compensating commit reports uncertain disk durability, then verifies the rejected encrypted blob and authority marker are still absent from the in-memory preference map. This covers the later-flush scenario rather than stopping immediately after the rollback attempt.

Exact-head CI must revalidate the new source and test changes. A passing result on the previous PR head does not apply to this update.


## Read-side visibility fence — 2026-12-15

A final concurrency audit identified that serializing writers alone still allowed a concurrent reader to observe SharedPreferences' in-memory candidate between a failed primary commit and its compensating rollback. Both SecureKeyVault.loadProviderKeys and loadLinkedAccountsJson now read the blob, authority marker, and any migration cleanup under the same AetherSettingsPreferenceWriteLock monitor. The monitor is reentrant, so authenticated migration cleanup can safely use the same commit helper while the read transaction is held.

A deterministic concurrency test now commits an unverified candidate into the in-memory preference map, pauses before the simulated primary commit returns false, starts a concurrent vault read, verifies that read remains blocked, releases the failed commit, and proves the reader receives only the previously confirmed credential. This is the read-side complement to the later-unrelated-writer rollback regression.


## Contention-test determinism — 2026-12-15

The previous concurrency tests used a thread-start latch followed by a short negative wait. That did not prove the competing reader/writer had actually reached the contested monitor before the failed credential commit was released.

The shared `AetherSettingsPreferenceWriteLock.withLock` helper now exposes an internal, null-by-default test observation hook immediately before monitor acquisition. The reader and assistant-consent writer tests capture the actual competing thread and wait until its state is `Thread.State.BLOCKED` while the primary credential commit is paused inside the monitor. Only then do they release the failed primary commit and verify rollback/readback. The test hooks are cleared in teardown. This makes the contention assertion evidence of monitor acquisition, not merely thread scheduling.

The Build378 source-contract test now asserts that provider reads, linked-account reads and all wrapped/raw commit/apply paths use the same helper, and that the concurrency tests explicitly observe `BLOCKED` before release. The current source head must pass a fresh Full/Lite run and process-death/no-replay run; previous green runs do not validate this test strengthening.


## Review follow-up — December 15, 2026

- The process-death host harness now retries transient result-file `cat` failures inside its existing polling deadline. A visible file whose read times out is not treated as an empty result and cannot terminate polling through Bash `set -e`.
- The OpenRouter quota writer contention test now uses `AetherSettingsPreferenceWriteLock.beforeLockAttemptForTests` and confirms the worker reaches `Thread.State.BLOCKED` while the exact shared monitor is held. It no longer relies on a short timeout proving only that the worker did not finish.
- These are regression-test/harness hardening changes; they do not change credential formats, quota semantics, provider routing or production permissions. Re-run exact-head Full/Lite and process-death workflows before integration.

### Follow-up forensic repair — backup and restore snapshot fencing

The follow-up review found that credential blob commits were fenced, but two read paths still copied `aether_settings` directly from `SharedPreferences.all`: portable backup serialization and restore rollback snapshot capture. A failed `commit()` can leave a candidate visible in the process cache before rollback completes, so either snapshot could have captured a non-durable candidate. In addition, the credential save functions performed validation/read-back/legacy cleanup outside one encompassing writer lock.

The current code checkpoint now:
- Holds the shared writer fence across the complete provider-key and linked-account save/validate/read-back/legacy-cleanup operations (nested commits remain safe because the monitor is reentrant).
- Uses `snapshotBackupPreferenceFile` to copy `aether_settings` only while holding the same preference fence; both backup export and restore rollback snapshot capture use this helper.
- Holds the preference fence through restore rollback snapshot creation and durable journal publication, preventing a credential writer from slipping between snapshot capture and the unresolved-restore marker.
- Adds a concurrency regression test proving a backup preference snapshot blocks while the credential writer fence is held.

Commits: `e606e511def779d6b3b99d3ca41094b0166ddf0b`, `06b5a5e2f38b59864fd8c6b1843ec07c3cf24053`, `76cc0ae38421fa3696b8c1b4615939b1b2f7df47`, `974afe14de39ed9a6fbd7dddd53f51800f96a49f`, `53747d7275eb91503f5688edadff5892261a9086`, `047f57d8dce3681347d15321ace46e5c83fb364a`.

These are source/test changes only; no workflow run was found for the updated branch head. Run exact-head Full/Lite, process-death, docs hygiene and continuity before considering the repair validated.

The snapshot fence received a second, targeted crash-window regression test. A test-only hook pauses restore rollback snapshot publication while the shared writer monitor is held; a competing credential writer is proven BLOCKED until the journal is published, then rejected because restore is unresolved. The hook is reset after each test and has no production behavior when unset. Additional commits: `ee0c942ffccac6e0be806ea8caf3849b66a26d55` and `0832dbeea2d04ab24bc66a293f10c8f464a1b628`. This test still requires exact-head CI.

The snapshot-publication race test cleanup now always releases the pause, joins both worker threads, then resets hooks and clears the rollback journal, preventing test cleanup from racing a still-running capture/write thread. Commit: `59715a08bf02eeda493632e59a2e3263b5865c92`. Exact-head CI remains required.


## Unconfirmed rollback durability — 2026-12-15

A further failure-path review found that when the primary encrypted credential commit returned false and the compensating rollback commit also returned false, the process cache was restored but the disk state remained uncertain. The settings callback previously suppressed subsequent writes in the same transaction, but did not mark both credential domains as unverified for the remainder of the process.

Repair on the current branch:
- Added `SecureKeyVault.credentialCommitFailureRequiresRecovery`, true only when a credential commit failed and the compensating rollback was not confirmed.
- Both provider-key and linked-account save error handlers now mark provider credentials, linked accounts and the shared vault state unverified in that case.
- Ordinary credential writes are consequently blocked by the existing startup-read-failure guard; an authenticated owner-selected backup remains the only recovery override. The UI message directs the owner to restart NOUS before another save, allowing the next process to re-read whichever durable state survived.
- Added a regression test for both rollback outcomes and non-credential errors.

Code commits: `6dd997b3d40c3fa35586c2131fa09d7b88e85046`, `172a73de34bf148371d92ad0baad1a231321ba9c`, `16b4d2336350065b9d21c4c0bd8bfe7622f04c99`. Current branch head must be re-fetched after any later documentation update. Exact-head Full/Lite, process-death/no-replay, docs hygiene, continuity and fresh independent review remain required; no validation is claimed yet.
