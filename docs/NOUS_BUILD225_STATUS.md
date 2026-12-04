# NOUS Build225 — Durable Agent Job Store Integrity

**Target:** NOUS 1.10.179 / versionCode 225  
**Branch:** `feature/build225-agent-job-store-integrity`  
**Base:** Build224 verified source line; Build224 run #597 is recorded in [NOUS_BUILD224_STATUS.md](NOUS_BUILD224_STATUS.md).

## Problem and intended behavior

Build224 bounded the durable job store to 20 records by sorting all records by update time and retaining only the newest 20. That could silently discard a queued or active job when the store filled. This violates durable-job expectations.

Build225 changes the policy:
- Expired records are excluded as before.
- If the retained store is already at capacity, enqueue throws before writing.
- Existing queued, active and terminal records are not silently evicted.
- Terminal cleanup remains explicit through the existing terminal-only deletion path.
- The regression test verifies that a 21st enqueue is rejected and that all 20 original IDs remain present.

No worker execution authority, owner approval or tool execution behavior is added.

## Test-first evidence

- **Run #598 / ID:** [47257129697](https://github.com/rjmjr69/Nous/actions/runs/47257129697) — intentional red phase. The new `capacityLimitRejectsOverflowWithoutEvictingExistingJobs` test failed against the old behavior; 268 tests completed, one failed.
- **Runs #599 and #600:** cancelled by subsequent branch commits before complete verification; these are not failed product builds.
- **Patch commit:** `4334ad6b2c9683db11a10370e9bffd8bae81ce0b`.
- Build225 patcher and validator both passed in the current CI run.

## Verification — CI verified

- **Workflow:** [Run #601](https://github.com/rjmjr69/Nous/actions/runs/47258026844) — SUCCESS.
- **Tested source/workflow head:** `2af1f9f393d1d52be3c74f43257466f8c444c250`.
- **Build:** NOUS 1.10.179 / versionCode 225; debug APK built.
- **Tests:** 268 passed, 0 failures, 0 errors, 0 skipped.
- **CodeQL:** completed successfully. Do not infer zero alerts solely from workflow success.
- **Android Lint:** completed successfully with 159 advisory warnings.
- **APK:** 46,077,938 bytes (43.94 MiB); SHA-256 `07057e2fc198cc874404ca07919d8b133bdc8177207ae785aaa35d5426df64e3`.
- **GitHub artifacts:** APK [15804793788](https://github.com/rjmjr69/Nous/actions/runs/47258026844/artifacts/15804793788) · diagnostics [15804898877](https://github.com/rjmjr69/Nous/actions/runs/47258026844/artifacts/15804898877) · patched source [15805734519](https://github.com/rjmjr69/Nous/actions/runs/47258026844/artifacts/15805734519).
- **Dropbox archive:** `/NOUS/Builds/APK/Build225-debug-APK-run601.zip`; `/NOUS/Builds/Source-Archives/Build225-patched-source-run601.zip`; `/NOUS/Builds/Diagnostics/Build225-diagnostics-run601.zip`. All three uploads completed.
- **Phone acceptance:** pending. This is a CI debug APK. Verify install/upgrade behavior on the Android device; if Android reports a signature conflict, do not uninstall the existing app.

The test-first red run #598 is preserved as regression evidence. Runs #599 and #600 were cancelled by later commits and are not failed builds.

## Next steps

1. Complete owner-controlled phone acceptance for Build225.
2. Start Build226 from this verified line: endpoint-aware OpenRouter catalog and strict provider-level Free Only enforcement.
3. Preserve Research Workspace encryption and capability-aware task-intake work as separate tracks.
4. Keep WorkManager as a wake-up mechanism only; no worker can approve or execute consequential model-generated actions.
