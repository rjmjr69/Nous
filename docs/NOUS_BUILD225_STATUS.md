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

## Current CI checkpoint

- **Run #601 / ID:** [47258026844](https://github.com/rjmjr69/Nous/actions/runs/47258026844).
- Build225 patcher: passed.
- Build225 validator: passed.
- APK compilation and unit tests: passed; 268 tests completed with zero failures.
- CodeQL: passed.
- Android Lint: in progress at the last update.
- APK, patched-source archive, diagnostics, SHA-256 and final warning totals are not yet recorded here. This build is not marked verified until the complete workflow and artifacts are inspected.

## Next steps

1. Verify the final run conclusion and Android Lint result.
2. Inspect the APK versionCode/versionName, size, SHA-256 and artifact provenance.
3. Record all 268 test results and quality-gate outcomes.
4. Archive artifacts only through a confirmed transfer path; keep CI debug signing separate from release signing.
5. Keep physical-device acceptance separate from CI.
6. Build226 is planned for endpoint-aware OpenRouter routing and strict provider-level Free Only enforcement, based on the research memo.
