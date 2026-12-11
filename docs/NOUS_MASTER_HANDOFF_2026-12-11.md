# NOUS Master Handoff — December 11, 2026

## Read this first

Repository: https://github.com/rjmjr69/Nous  
Current mainline baseline: Build305 (version 1.10.292 / versionCode 305).  
This handoff reflects the latest branch and CI information checked during the Build328 continuation. Feature branches remain draft/unmerged unless explicitly noted.

## Mainline and merged work

The mainline includes the previously validated Build303/304 integrations and the Build305 metadata-only encrypted action-idempotency journal foundation. PR #54 (Build305) was merged in the latest repository history. Build305 alone does not enforce idempotency at the AgentToolRegistry dispatch boundary.

## Current development branches

### Build321 — actual Android process-death recovery

- PR #74: https://github.com/rjmjr69/Nous/pull/74
- Branch: security/build321-android-process-death-recovery-test
- Base: Build320 PR #72 / privacy/build320-openrouter-strict-request-policy-v3.
- Version 1.10.308 / versionCode 321.
- Adds a debug-only isolated-process crash probe and host-controlled emulator script that force-stops the entire app package between first side effect and replay.
- The host test must prove the restarted process has a different PID, the persisted journal remains DISPATCH_STARTED/owner-review-visible, and the durable side-effect counter remains exactly one.
- Prior host run #45 built and installed the Full APK but did not reach the test assertion: first the emulator action's newline-split pre-launch script failed, then Android rejected shell service start while the app was backgrounded.
- Corrections: commit 7e43a21b38df72d24a0c998044ff2a077431b6b5 removes the multi-line pre-launch block; c8a72a2c94331be96ad005ffc4b73e38b2047851 foregrounds MainActivity before service start; 9aa46739c033a31e60143fa33af74139f891f7b7 adds the host script to push/PR path filters.
- Host push #53 is the latest observed active run. Host PR #54 and regular Android PR CI #2317 were cancelled after subsequent branch updates; they are not passes. No actual OS process-death pass is claimed yet.

### Build328 — encrypted journal corruption fail-closed

- Draft PR #81 is open: https://github.com/rjmjr69/Nous/pull/81. Branch security/build328-agent-journal-corruption-fail-closed is stacked on Build321 PR #74. Exact-head push #2324 and PR #2325 passed; 668 Full and 668 Lite tests, Lint and Full/Lite debug APK assembly passed.
- Version 1.10.315 / versionCode 328.
- Serializer now reports tampered ciphertext, malformed decrypted content, unsupported schema, empty persisted bytes and oversized journal data as CorruptionException. Transient input stream read errors remain IOException.
- Keeps DataStore's default rethrow corruption behavior; no ReplaceFileCorruptionHandler or replacement with an empty journal.
- Regression tests cover tampered ciphertext through DataStore, preservation of original bytes after failed read, malformed payload, unsupported schema and empty input.
- Exact-head push #2324 and PR #2325 passed: 668 Full and 668 Lite tests, Android Lint and Full/Lite debug APK assembly passed. Full/Lite debug artifacts and SHA-256 metadata are recorded in docs/NOUS_BUILD328_STATUS_2026-12-11.md.

### Parallel branches already underway

- Build322 PR #75 — compact phone Tasks history scrolling.
- Build323 PR #76 — adaptive Work Center breakpoints.
- Build324 PR #77 — Work Center accessibility semantics.
- Build325 PR #78 — cache-aware OpenRouter Fastest routing.
- Build326 PR #79 — Pollinations sk_ credential redaction.
- Build327 PR #80 — Work Center width/font configuration regression coverage.

These are parallel/differently stacked branches. Inspect each PR base/head before integration; do not merge siblings blindly.

Other current agent work:
- Build306 PR #55 — registry dispatch idempotency enforcement.
- Build307–319 — Tasks/Work Center integration, owner outcome review, provenance and acknowledgement work.
- Build320 PR #72 — OpenRouter strict privacy in actual requests.
- Build321 PR #74 — actual Android process-death recovery proof.

## Build328 implementation details

Files changed:
- AetherAI/app/src/main/java/com/aetherai/app/agent/AgentActionIdempotencyStore.kt
- AetherAI/app/src/test/java/com/aetherai/app/agent/DataStoreAgentActionIdempotencyJournalTest.kt
- AetherAI/app/build.gradle.kts
- .github/workflows/build.yml
- AetherAI/BUILD328_CHANGELOG.md
- docs/NOUS_BUILD328_STATUS_2026-12-11.md
- README, Project Map, Universal Assistant Roadmap and Agent Execution Design.

Security rationale: an unreadable journal can contain DISPATCH_STARTED or OUTCOME_UNKNOWN records. Replacing it with an empty default could make an already-attempted external action appear never attempted. DataStore's default corruption handler rethrows; do not add ReplaceFileCorruptionHandler for this journal.

## Research

- DataStore corruption behavior and recovery handlers: https://developer.android.com/topic/libraries/architecture/datastore
- CorruptionHandler API/default rethrow: https://developer.android.com/reference/kotlin/androidx/datastore/core/CorruptionHandler
- CorruptionException: https://developer.android.com/reference/androidx/datastore/core/CorruptionException
- Android process lifecycle: https://developer.android.com/guide/components/activities/process-lifecycle
- Android background service restrictions: https://developer.android.com/develop/background-work/services
- Emulator runner script parser: https://github.com/ReactiveCircus/android-emulator-runner/blob/main/src/main.ts

## Security and release boundaries

- No automatic retry, replay or auto-resume for unknown outcomes.
- Owner review is not authorization to repeat an action.
- Paid providers remain explicit-approval-only.
- Do not expose credentials or raw private action arguments in diagnostics.
- Physical-device owner/guest, lock-transition and release acceptance remain separate.
- Keep PRs draft until exact-head CI and code review are complete.
- No merge, signing, distribution or production release without explicit owner authorization.

## Immediate next steps

1. Confirm Build328 serializer and tests compile, then run exact-head Full/Lite tests and Android Lint.
2. Complete Full/Lite debug APK assembly and inspect artifact metadata.
3. Re-run Build321 host force-stop/restart test after the foreground-activity fix.
4. Keep Build328 stacked on Build321 until both are reviewed; reconcile with Build322–327 deliberately.
5. Update this handoff, README, Project Map, Roadmap and Dropbox Paper after each verified milestone.
