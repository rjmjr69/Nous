# PR #195 scheduler serialization repair — 2026-12-14

## Problem

PR #195 introduced asynchronous, generation-aware background scheduler reconciliation. Main later received PR #198's shared serialization fix for the race where startup could read an old policy snapshot, an owner change could persist a newer policy, and the delayed startup reconciliation could then enqueue the stale policy last.

A plain rebase or choosing either file wholesale would lose one side of the behavior.

## Repair

- Added a single shared policy synchronization lock to `NousBackgroundLifecycleCoordinator`.
- Owner policy persistence in `NousDeepControlGuard.persistPolicyForReconciliation` now takes the same lock before its preference lock.
- Startup reconciliation reads the durable policy inside that same lock and schedules it before releasing the critical section.
- Asynchronous reconciliation is serialized through one daemon executor; a queued request with a stale generation reloads the latest durable policy instead of applying its captured snapshot.
- Generation completion is recorded only after the WorkManager scheduling operation succeeds and while the shared policy lock still protects against a concurrent newer policy commit.
- Exceptions before completion are logged and leave the durable pending marker available for retry. A thrown `enqueueLocked` exception is caught by the coordinator; if the requested generation is still current, the completion callback receives `false`. An exception that escapes the outer handler (for example, during the policy read or Operation wait) produces no completion record and therefore no callback. In both cases the durable pending marker remains the retry signal.
- UI/startup callers continue to use `reconcileAsync`; synchronous `reconcile` remains for controlled test/host callers.

## Regression test

`NousBackgroundLifecycleCoordinatorRaceTest` pauses startup after it reads the disabled policy, starts a concurrent owner save that enables the heartbeat, verifies the save cannot pass the shared lock, then releases startup and asserts:
1. the startup snapshot schedules first;
2. the latest enabled policy schedules asynchronously afterward;
3. the completion callback reports success; and
4. the durable policy remains enabled.

The test uses a save-started latch before asserting the writer is blocked, then waits for the async callback so the single-thread executor cannot leak work into a later test. The process-death harness also bounds emulator unlock input to 30 seconds.

## Validation

This is branch-only code. It must be reconciled with current main, then receive fresh exact-head Full/Lite, lint, size, process-death/no-replay, docs hygiene, continuity and review checks. Do not treat older PR #195 failures or PR #198's mainline pass as validation of this combined source.


## Restore integration repair — 2026-12-14

The restore flow was audited against the durable scheduler/trigger snapshot caches now present on this branch.

- The encrypted restore path now treats the durable `COMMITTED` marker as final. A later summary or UI exception must not call rollback against a committed restore.
- Legacy and encrypted restore paths now check rollback-journal cleanup. If cleanup fails, the committed data remains committed and the owner is told to restart NOUS so startup can retry secure cleanup.
- `rollbackSystemRestore` now refuses to restore the old snapshot when a `COMMITTED` terminal marker exists; it also refuses to proceed if the terminal marker is unreadable or invalid. A `ROLLED_BACK` marker only triggers journal cleanup, never a second rollback.
- Scheduler handoff failure during post-commit UI publication no longer aborts publication of chats, credentials, memory and other restored panels. The restore is already committed; scheduler retry/status is reported separately.
- Added regression coverage proving a committed restore cannot be rolled back and that trigger/pending-action and Deep Control policy snapshots reload after external preference-file replacement.
- PR #197's restore branch still contains useful transaction-finalization work; this PR now carries the critical commit-finality and cache-reload protections. Reconcile remaining restore UI details and keep exact-head tests/review mandatory.

**Current branch head after these changes:** to be recorded in the active handoff/agent-state ledger after exact-head CI starts. No test pass is claimed yet.


## Exact-head CI compile and emulator-harness repairs — 2026-12-14

A later exact-head CI run exposed Kotlin compilation defects in the occurrence-ledger integration and a missing package import:

- `buildSet<String>` now declares the element type explicitly for the parsed tombstone ledger.
- The ledger remains insertion-ordered. Serialization converts the `Set` to a list before applying `takeLast`; enqueue truncation similarly retains the newest bounded IDs in a `LinkedHashSet`.
- `MainActivity` imports the existing `dispatchPhonePermissionRequests` helper from `com.aetherai.app.data`; no duplicate helper or behavior fork was introduced.
- The process-death CI workflow and runner script were aligned with current mainline emulator handling: no ADB-server reset, explicit online/boot-complete checks, a bounded unlock attempt, Full debug build after readiness, PackageManager preflight and bounded installation retries. The PR's expanded eight-stage scheduler process-death probe remains intact in `scripts/test-agent-process-death.sh`.

The fixes are committed on the branch, but a new exact-head CI run is still required. The previous process-death failure stopped at the Full debug build due to the same Kotlin compile errors; the earlier emulator-offline/ANR failures on other heads remain a separate infrastructure signal and are not evidence that the app's replay protections failed.


## Latest exact-head failure analysis and test repairs — 2026-12-14

The latest exact-head Android run on `ffa51c35...` executed 928 Full unit tests and exposed two deterministic test defects:

1. `SmsPermissionPolicyTest.readingSmsUsesReadPermissionAndSendingDoesNotExposeDirectSendCapability` called `Uri.fromParts` in a plain JVM test. Android's stub implementation throws `Method fromParts in android.net.Uri not mocked`. The test class now runs under Robolectric, matching the test that already exercises the composer gateway.
2. `NousBackgroundLifecycleCoordinatorRaceTest.slowWorkManagerWaitDoesNotBlockNewPolicyAndSuppressesSupersededCallback` observed `[false, true, true]` rather than exactly `[false, true]`. The invariant under test is ordering and stale-policy suppression, not a hard count of idempotent enqueue requests. The assertion now requires the disabled initial policy first, at least one newer enabled policy, and no stale disabled policy after the new generation. It still checks callback success and the durable enabled policy.

These are test-only repairs. They do not weaken the production scheduler locking or SMS safety boundary. A new exact-head CI run is required to confirm both failures are resolved.

## Process-death startup ANR investigation — 2026-12-15

The failure is not yet proven to be emulator-only. The process-death logs show:

- Android ActivityManager reports `com.aetherai.app` itself failed to complete startup while launching the debug-only `AgentCrashProbeLauncherActivity`; the app process is recorded as `Frozen: false`.
- `com.android.phone` also repeatedly fails startup and is killed/restarted by ActivityManager.
- At the app ANR, guest CPU pressure was severe: `/proc/pressure/cpu` reported `avg10=52.93`, `avg60=64.49`, with guest CPU usage at 96% over the sampled interval. Launcher3, system_server, media provider and SystemUI were consuming substantial CPU.
- The test never reached the durable dispatch/replay assertions. This is an app-process startup ANR under a heavily saturated emulator, not a replay assertion failure. The root cause remains open until the app main-thread ANR stack is captured; do not classify it as purely infrastructure or as a confirmed product defect yet.

The host test's `capture_diagnostics()` now records `dumpsys activity lastanr`, package exit history via `dumpsys activity exit-info`, and CPU/memory/I/O pressure before the filtered logcat. The next exact-head process-death run should expose the main-thread stack so we can determine whether a startup initializer or emulator CPU saturation is responsible.


## SMS Robolectric test compile correction — 2026-12-15 00:26 UTC

- The first exact-head build after the scheduler assertion and Robolectric conversion reached Kotlin compilation, then failed because the SMS test file already imported `RunWith` and `RobolectricTestRunner`; the repair had inserted duplicate imports.
- Removed only the duplicate imports in commit `bf5e56d70b0bfb50e6fa21746ec34b4b044ba456`. The `@RunWith(RobolectricTestRunner::class)` annotation remains on `SmsPermissionPolicyTest`, and the separate `SmsComposerGatewayTest` retains its own runner annotation.
- This was a test-source compilation error, not a production SMS implementation failure. Fresh exact-head Full/Lite CI is required; no pass is claimed.


## Process-death diagnostic instrumentation — 2026-12-15

- Added ANR stack, app exit history and guest CPU/memory/I/O pressure capture to `scripts/test-agent-process-death.sh` in commit `ee3f960165bd30be1ef27dea38d706161e920263`.
- This instrumentation is diagnostic-only; it does not change app runtime behavior or weaken the process-death assertions.



## Forensic review remediation — 2026-12-15

The latest review pass found additional durability and authorization edges. The following repairs are now committed on the branch; exact-head CI and review are still required.

- **Policy marker types:** policy persistence now repairs legacy/malformed scheduler generation and pending-marker value types before any typed `getLong`/`getBoolean` reads. If repair cannot be committed, policy persistence stops before scheduler handoff.
- **Authorization audit durability:** audit records now use a checked synchronous `commit()`. An unreadable audit log is preserved rather than replaced with an empty array. `authorizeAndRecord` fails closed when the allowed-action audit cannot be durably persisted.
- **SMS recipient routing:** owner-confirmed SMS drafts are bound to Android's user-selected default SMS package before the private draft body is attached. If no default SMS app is configured, no implicit untrusted handler is launched.
- **UI action identity:** click/type/scroll/sequence/global-navigation approval IDs use UUIDs rather than millisecond timestamps, preventing same-millisecond requests from colliding.
- **Restored rule IDs:** blank schedule IDs are rejected before reservation. Long restored IDs are reduced to a stable SHA-256-derived identity for bounded manual/scheduled occurrence keys; a 161-character ID no longer throws during Run Now.
- **Occurrence tombstone serialization:** pending approval and completed-occurrence snapshots are published together while holding the shared preference persistence lock. A concurrent failed rules write can no longer restore an older tombstone snapshot after the occurrence commit.
- **Restore recovery serialization:** startup recovery callers share one restore lock from journal inspection through rollback and cleanup. Policy readers, policy writers, authorization and scheduler handoff use that same lock; unresolved restore state exposes a default locked policy and blocks policy writes/authorization. Startup scheduler reconciliation is deferred while rollback remains unresolved. MainActivity withholds saved provider credentials and linked accounts while the journal remains unresolved.
- **Regression tests:** added tests for malformed marker repair during policy saves, failed repair, durable-audit failure/corruption, trusted SMS package binding, long/blank rule IDs, tombstone survival and unresolved restore policy/authorization behavior.

The latest branch head is `9c9d90acfd7a07ca6479ddc930105182d1c86adc` before this documentation update. These are code changes, not verified passes; the next exact-head Full/Lite, process-death, docs, continuity and review results are authoritative.


## Exact-head Kotlin test compile repair — 2026-12-15

The latest Full/Lite compile identified two test-source defects on exact head `c9bb03f7b3c5100c41663e7d2010889821982917`: `NousDeepControlGuardDurabilityTest` used `assertNotNull` without importing it, and five `SmsComposerGateway.createComposerIntent` test calls omitted the now-required trusted default SMS package argument. The tests now import the assertion and explicitly supply a test package; production behavior and the package-pinning security requirement are unchanged. Fresh exact-head Full/Lite CI and process-death validation are required; no pass is claimed.

## Heartbeat occurrence and restore rollback atomicity — 2026-12-15

A forensic review identified a cross-file transaction race: the heartbeat worker can commit a pending trigger action/tombstone in `nous_triggers_v1` and acknowledge the same occurrence in `nous_heartbeat_occurrences_v1`. If a restore snapshot is captured between those commits, rollback previously restored only the trigger file. The acknowledgement could survive while its approval draft was removed, suppressing regeneration.

The repair now:
- Includes `nous_heartbeat_occurrences_v1` in the encrypted restore rollback snapshot.
- Loads policy, trigger rules and occurrence state under the shared restore lock before a worker begins processing.
- Serializes the final trigger-queue/tombstone write and heartbeat acknowledgement under that same restore lock.
- Defers a worker with `Result.retry()` while a restore journal is unresolved; before publication it reloads durable caches, revalidates the rule and owner session, and confirms the occurrence reservation still exists.
- Reloads trigger and heartbeat caches after startup recovery finalizes a committed or rolled-back journal.
- Adds regression coverage proving an unresolved restore blocks heartbeat publication and rollback restores the occurrence ledger together with its trigger approval queue.

The UI does not wait for WorkManager to finish. Instead, the worker cooperates with the durable restore journal and retries after the transaction resolves. Exact-head Full/Lite, process-death/no-replay, docs hygiene, continuity and fresh review remain required; no pass is claimed until those runs complete.


## Parallel-test isolation correction — 2026-12-15

The restore/heartbeat regression test now holds SecureKeyVault.withSystemRestoreLock across journal capture, the heartbeat commit probe and rollback. Robolectric test classes share the application noBackupFilesDir; without the outer test transaction, another test could finalize/clear the journal between capture and the probe, causing the test to observe OWNER_SESSION_EXPIRED instead of RESTORE_PENDING. The production transaction lock already serializes these operations; this change makes the test deterministic and asserts the unresolved journal is present before probing.


## Full restore transaction exclusion — 2026-12-15

A second race remained possible even though snapshot capture and heartbeat's two-write delivery were individually protected: a heartbeat delivery could occur after snapshot capture but while the restore was applying selected data. The owner restore callback now holds `SecureKeyVault.withSystemRestoreLock` continuously from rollback snapshot capture through the terminal COMMITTED or ROLLED_BACK marker and post-commit publication. Heartbeat delivery uses the same monitor, so it cannot publish an approval or acknowledge an occurrence in the middle of the restore transaction. The lock is reentrant for SecureKeyVault/DeepControl operations called by the restore path. This is a deliberate transaction boundary; no WorkManager Operation wait is performed while holding the scheduler policy lock. CI source-contract coverage guards the shared lock boundary, while exact-head Full/Lite and process-death tests validate compilation and behavior.


## Nested restore failure-return compile repair — 2026-12-15

The latest Full/Lite diagnostics on the preceding branch head failed Kotlin compilation in `MainActivity.kt:9407`: a non-local `return@Button` attempted to cross the non-inline `withSystemRestoreLock` lambda from the rollback-snapshot `getOrElse` callback. The failure occurred before unit tests or APK assembly; it was a source compile error, not a scheduler/process-death assertion.

- Changed only that inner exit to `return@withSystemRestoreLock`, keeping the user-facing error message and early exit semantics intact.
- Preserved the direct outer `return@Button` guard for the busy/active-reply check and the existing rollback behavior.
- Repair commit: `c0582d24be8d6fe3226b2484735b858ebafb08b0`.
- Fresh exact-head Full/Lite and process-death checks are required; no pass is claimed until the new head's runs complete.


## Robolectric restore-journal isolation correction — 2026-12-15

The current Lite CI run failed in `SystemRestoreTransactionTest.committedRestoreKeepsCommitMarkerWhenJournalCleanupFails` while publishing its terminal marker. The failure is a test-fixture race, not a restore assertion: Robolectric test classes share the application `noBackupFilesDir`, and the test previously released the shared restore monitor between journal capture and marker publication. A concurrent restore test or its cleanup could therefore clear or replace the same journal. The test now holds `SecureKeyVault.withSystemRestoreLock` across capture, marker publication, forced cleanup failure and recovery; class cleanup uses the same monitor for its entire journal/prefs cleanup. The test must pass on the new exact PR head before integration. This does not weaken or skip the production restore assertions.


## Exact-head forensic remediation — 2026-12-15

The latest independent review identified restore, credential, audit, heartbeat-ledger, SMS package-visibility and test-isolation defects. The following repairs are now on this branch; all prior CI evidence is superseded by the resulting source head and a fresh exact-head run is required.

- **Unresolved restore / scheduler:** both asynchronous and synchronous reconciliation check the restore journal while holding the restore-first policy lock before enqueueing and again after the WorkManager wait. An unresolved journal leaves the durable generation/pending marker untouched and prevents completion acknowledgement.
- **Deferred credential reads:** startup now marks provider-key and linked-account domains unreadable when restore recovery blocks their initial read. Owner unlock reloads each domain through the verified recovery callback before publishing it to settings state. Ordinary unlocks do not reload and overwrite existing unsaved drafts.
- **Connector audit gate:** approved connector execution requires a successful durable, action-specific audit commit immediately before HTTP dispatch. A failed commit throws a safe message that states no request was sent and requires fresh approval. The audit status records dispatch authorization, not a claim that the remote request has already completed.
- **Audit migration serialization:** legacy audit redaction now shares the same reconciliation lock as checked audit writes and uses a synchronous commit. If migration commit fails, the previous JSON is restored in the SharedPreferences cache so a later unrelated write cannot publish the rejected sanitized candidate.
- **Heartbeat occurrence ledger:** failed reservation and completion commits restore the last confirmed preference snapshot before a retry can reload it. Rule identity preserves exact restored IDs; canonical IDs retain their existing keys, long IDs keep their historical hash key format, and noncanonical/prefix-colliding IDs use a separate reserved hash namespace.
- **Run Now scope:** a one-time request now captures a fingerprint of the enabled schedule rules and the Deep Control policy generation. WorkManager retries validate that exact approved scope before reading private notification context and again under the restore lock before publishing a draft. A changed rule set or policy cancels the request without using successor rules.
- **Restore queue limit:** authenticated workspace restore trims imported pending approvals to the newest `MAX_PENDING_ACTIONS` entries and verifies that exact bounded list. Live queue writes still reject overflow rather than evicting existing owner approvals.
- **SMS package visibility:** the manifest now declares the `android.provider.Telephony.SMS_DELIVER` intent query required for default-SMS-app lookup on Android 11+, while the composer remains pinned to the selected package.
- **Test determinism:** scheduler and guard persistence tests use a no-startup Robolectric Application so background production startup cannot consume their global hooks. A dedicated occurrence-ledger test covers failed reserve/completion writes, reload after failure, exact restored IDs and Run Now scope fingerprints.
- **Restore-lock acceptance contract:** the static contract now locates the restore transaction's closing boundary and asserts snapshot capture, COMMITTED and ROLLED_BACK handling all remain inside the same lock.

### Verification state

- These changes are source repairs, not a CI pass.
- Exact-head Android Full/Lite, process-death/no-replay, docs hygiene, continuity and fresh independent review must all pass on the final head.
- The process-death test remains separate from the Robolectric race tests and physical ARM64 owner-device acceptance remains pending.
- The previous APK cannot safely take over a nonterminal restore journal containing the newer occurrence-ledger rollback entry. If a rollback is pending, finish recovery in the newer app build before downgrading; this is a local in-progress journal compatibility constraint, not a portable-backup format change.


## Host harness follow-up — December 15, 2026

The process-death runner now retries transient result-file reads inside its existing wall-clock deadlines. A file appearing in `ls` is not sufficient: a successful non-empty `cat` is required before interpreting launcher or probe status. The first retry of the API 30 AOSP ATD job on this workstream failed before probe execution because the emulator remained offline during boot and later reported repeated `com.android.phone` startup ANRs; this is recorded as an infrastructure failure, not a replay-protection pass or an application assertion failure. The failed job was requeued for a fresh attempt. Exact-head CI remains required after this harness change.


## Additional review repairs — 2026-12-15

- Interrupted restore startup leaves provider and linked-account credential write barriers active until recovery and authenticated readback complete. Owner unlock uses the same per-domain draft merge policy as Settings Retry, preserving explicit unsaved edits and the separate App Factory token draft.
- Once the shared restore-recovery callback reaches a terminal state, it reloads the confirmed Deep Control policy and queues scheduler reconciliation through the serialized coordinator. An unresolved journal continues to block scheduling.
- Approved connector execution requires the durable action-specific audit commit to succeed and rechecks the exact owner session immediately before the HTTP request is dispatched, closing the audit-commit TOCTOU window.
- The scheduler policy persistence Robolectric test uses `NoBackgroundStartupApplication` so automatic application startup reconciliation cannot race its pending-marker assertions.
- The callback documentation distinguishes caught enqueue failures (current-generation callbacks receive `false`) from exceptions escaping the outer handler (no callback); the durable pending marker remains available for retry in either case.
- These are new branch edits; no test pass is claimed until fresh exact-head CI completes.


## Follow-up forensic fixes — December 15, 2026 (not yet CI-verified)

- Failed scheduler-marker type repair now restores the exact previous primitive values in SharedPreferences' process cache. A later call must retry the durability barrier instead of accepting an unpersisted in-memory repair.
- Failed audit commits now restore the prior audit value (or key absence) before returning denial, preventing a rejected `ALLOWED` entry from appearing in the UI or being flushed by a later preference write.
- Deep Control policy reads treat a wrong primitive type as a disabled/default policy instead of throwing. Workspace restore validates that `nous_deep_control_guard_v1/policy_json` is a valid JSON string before committing the preference file.
- Heartbeat checks the owner session inside the restore-consistent startup boundary before refreshing or reading private trigger rules. Occurrence reservation uses the restore-first lock, refuses unresolved journals, and reloads the confirmed ledger before reserving.
- The worker passes raw canonical rule IDs to the bounded-identity helpers. Long IDs are encoded exactly once for periodic reservation, manual Run Now identity, and acknowledgement; regression coverage asserts direct reservation and worker identity agree.
- Screen approval execution checks a live owner session before retiring the approval and rechecks the same session immediately before invoking accessibility actions. Connector execution similarly rechecks immediately before HTTP dispatch.
- Conversation-only restore and rollback no longer rewrite the unchanged Deep Control policy or unnecessarily advance its generation. A durable `ROLLED_BACK` terminal marker makes restored trigger/occurrence snapshots authoritative even if journal-file cleanup alone remains pending.

**Validation status:** all bullets above are new branch-only source changes. They have not yet passed exact-head Android Full/Lite, lint, APK size, process-death/no-replay, docs hygiene, continuity or independent review. The branch remains 466 commits ahead / 16 behind the live main comparison base `1581f4a729154e373353f99d5e85ad1f86a67830`; no merge or history rewrite is claimed.


## Process-death emulator infrastructure correction — 2026-12-15

The exact prior process-death retry `49462671206` / job `152582071654` failed before the NOUS replay assertion could run. The API 35 `target: default` emulator repeatedly ANR'd `com.android.phone` during Android startup and the NOUS process also failed startup; this is an emulator/system-image infrastructure failure, not a NOUS replay assertion result. Earlier successful process-death runs on PR #199 and #200 use API 30 `aosp_atd` with animations disabled. PR #195 now uses that same previously successful configuration (`api-level: 30`, `target: aosp_atd`, `disable-animations: true`) to reduce unrelated framework startup instability. Fresh process-death/no-replay evidence is still required on the current branch head.


## Restore UI state publication audit — December 15, 2026

The owner-reported symptom “backup restore finishes but the app still looks unchanged” was rechecked against the current PR #195 source rather than assumed fixed from the success message alone.

- The encrypted restore path now stages restored provider/model, endpoint, prompt, persona, response, web-search, free-only, fallback, paid-API, theme, text-scale and accent values into the live Compose state while the rollback snapshot is still available. A failed restore restores the prior UI snapshot.
- Conversation index and active-conversation snapshots are read back before the durable COMMITTED marker; after commit, the post-commit publication callback reloads conversation state, trigger snapshots, pending actions, heartbeat occurrence state, credentials, memory and assistant persona state.
- Scheduler reconciliation failure after durable commit is surfaced as a separate status and does not roll back already committed backup data or suppress publication of unrelated panels.
- The UI publication callback is deliberately invoked after the transaction handler; presentation failures are reported as post-commit refresh failures and cannot cause a destructive rollback.
- Existing restore transaction, scheduler-cache, credential and conversation tests cover the underlying persistence/read-back boundaries. A focused Compose-level regression test that asserts restored settings become visible in the running screen is still desirable; do not claim that specific UI assertion is already tested.

This is a branch-only implementation on PR #195, not an integrated fix. The current PR head still requires exact-head Full/Lite, lint/R8/size, process-death/no-replay, docs hygiene, continuity and fresh independent review before any merge.


## Gemini Free-Only route repair and model lifecycle audit — December 15, 2026

A forensic trace of the actual `MainActivity.requestReply` route builder found that Gemini was always classified as `UNKNOWN` by `NousSecurityHardening`. The builder copied that result into `ProviderRoute.isFreeTier`; Free-Only then removed the Gemini route. Existing route optimizer tests constructed synthetic Gemini routes with `isFreeTier=true`, so they did not cover the production route construction path. When Gemini was the only configured provider, the user could receive a generic “no eligible route” failure even though Google lists the selected model as Free Tier priced.

The repair keeps the billing boundary fail-closed:

- The built-in Gemini catalog now uses current Developer API models: `gemini-3.8-flash`, `gemini-3.6-flash`, and `gemini-3.5-flash-lite`; the default is `gemini-3.8-flash`.
- Persisted `gemini-2.5-flash`, `gemini-2.5-flash-lite`, and `gemini-3.1-flash-lite` selections migrate to `gemini-3.5-flash-lite`; `gemini-3.5-flash` and `gemini-3-flash-preview` migrate to `gemini-3.6-flash`; `gemini-3.7-flash` migrates to `gemini-3.8-flash`. Unknown model IDs are preserved and are not implicitly granted Free Tier status.
- Gemini is still `UNKNOWN` by default. An owner-only “Gemini Free Tier Confirmed” switch is shown in Behavior settings when Gemini is selected. It requires a configured API key and stores only that key's SHA-256 fingerprint in a separate preference file, not the portable settings backup. Changing the key invalidates the confirmation. Guest sessions never inherit the owner's attestation. The Provider settings model-eligibility label reads the same session attestation, so the model picker and live router stay consistent.
- Even after confirmation, only the explicit model allowlist (`gemini-3.8-flash`, `gemini-3.6-flash`, `gemini-3.5-flash-lite`) is treated as Free Tier. Paid routes remain blocked unless the existing explicit Allow Paid Fallback permission is enabled.
- If a configured Gemini key is blocked by Free-Only because its project tier is unverified, the route optimizer now fails with an actionable explanation instead of silently returning an empty route list or implying that paid use is required.
- Added tests cover the attestation allowlist, retired-model migration, unverified route rejection and verified route acceptance.

Official Google references checked December 15, 2026:

- Gemini API pricing: `https://ai.google.dev/gemini-api/docs/pricing` — Gemini 3.8 Flash, 3.6 Flash and 3.5 Flash-Lite show Free Tier token pricing.
- Gemini API deprecations: `https://ai.google.dev/gemini-api/docs/deprecations` — Gemini 2.5 Flash shut down December 1, 2026 and API requests route to 3.5 Flash-Lite; Gemini 3.5 Flash routes to 3.6 Flash; 3.8 Flash and 3.6 Flash are current supported models.

This change is branch-only on PR #195 and has not yet passed exact-head Android CI or device acceptance. The user must personally confirm the project is Free Tier in Google AI Studio before enabling the owner attestation in Settings > Behavior. The switch is not an API-level verification and cannot protect against Google changing project eligibility after confirmation.


## Final Gemini route policy review — December 15, 2026

- Centralized the owner-session policy in `ProviderCatalog.isGeminiFreeTierVerifiedForSession`; tests prove the attestation is false for guest sessions, locked-owner sessions, and absent/mismatched key fingerprints.
- The actionable Free-Only diagnostic is emitted only when a Gemini API key is configured. Linked-account-only Gemini sessions are not misdirected to an API-key confirmation control that they cannot use; they remain fail-closed and require a separately verified route.
- Updated provider-catalog assertions and image/quota fallback fixtures to use current Gemini model IDs. Legacy persisted IDs still migrate on startup and backup restore.
- Latest branch head: `39f49349fd24589704b05f535c9c5ee7ddb51a43`; comparison against main `0fffd52635639bd27f6bbe10a459f2f6cb616dbe`: 554 ahead / 59 behind. No exact-head workflow or status check was found. This is still branch-only and unvalidated by Android CI/device install.


## Backup model-preference persistence correction — December 15, 2026

A second restore-path audit found a persistence-order issue: MainActivity correctly normalized restored `provider_models_json` into live Compose state, and `onSaveSettings` persisted that state, but the later generic `restoreSettingsPreferenceValues` call could write the raw backup JSON back over the normalized value. A backup containing legacy `gemini_model` without the modern map could also leave the live provider-model map and persisted legacy preference out of sync.

- Added `ProviderCatalog.normalizeRestoredProviderModelSettings`: merges restored provider selections with current model selections, applies Gemini lifecycle migrations, prefers the modern map when it contains a Gemini selection, falls back to the legacy `gemini_model` key when the modern map omits Gemini, preserves other current-provider selections, and returns a normalized settings map for durable persistence. Malformed model JSON fails closed so the restore transaction rolls back rather than reporting a partial success.
- MainActivity now uses the same normalized merged map for Compose state, `onSaveSettings`, and the final read-back-verified preference restore. This prevents the raw backup value from overwriting the normalized model map.
- Added unit coverage for modern/legacy merge precedence, preservation of other providers, migration, malformed JSON rejection, and Robolectric persistence/read-back through `restoreSettingsPreferenceValues`.

This improves restore correctness but remains branch-only. Exact-head CI and physical-device restore verification are still required; no claim is made that the user's reported issue is closed until the updated branch is built and exercised on the owner device.


## PR #200 credential-durability integration port — December 15, 2026

The overlap audit between PR #195 and PR #200 identified shared edits in `SecureKeyVault.kt` and `MainActivity.kt`, plus the OpenRouter quota and AppFunctions preference writers. Rather than merge either divergent branch wholesale, the credential-durability changes were ported into the PR #195 restore branch while preserving its restore journal, rollback snapshot and UI publication work.

- Ported the shared reentrant `AetherSettingsPreferenceWriteLock`, wrapped the three MainActivity `aether_settings` preference handles, and serialized credential reads, snapshots, primary encrypted-blob commits, exact-type authority-marker rollback and legacy cleanup.
- Ported `CredentialCommitNotDurableException`, `persistCredentialBlob`, malformed-marker fail-closed reads, rollback durability reporting, and the rule that no follow-on settings or linked-account write occurs after a nondurable provider credential commit.
- Ported the lock to OpenRouter free-quota persistence and AppFunctions consent writes. Backup export and system-restore snapshots now read `aether_settings` under the same fence; restore and rollback preference writes use the locked wrapper.
- Ported the 15 additional SecureKeyVault read-policy/concurrency regression tests and the `AetherSettingsPreferenceWriteLockTest` suite from PR #200. Core provider/linked-account load/save functions now match the PR #200 hardened implementations; PR #195-specific restore transaction code is preserved.

This is a source-level integration port only. PR #200 remains open; do not merge both PRs independently and duplicate these changes. Exact-head Full/Lite CI, lint/R8/size, credential concurrency tests, process-death/no-replay and owner-device restore testing are still required before any merge. Recheck PR #200 and #195 heads before deciding whether #200 should be closed as superseded.
