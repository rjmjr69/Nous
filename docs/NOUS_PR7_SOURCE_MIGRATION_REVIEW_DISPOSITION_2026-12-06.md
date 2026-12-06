# PR #7 Source Migration — Review Disposition — December 6, 2026

**PR:** https://github.com/rjmjr69/Nous/pull/7  
**Branch:** `migration/build280-source-tree-ci`  
**Current head reviewed:** `de31c677a63b65e6affede07db4719a59d842b37`  
**Current base:** `main`  
**Current comparison:** 202 commits ahead / 34 behind; diverged; 325 changed files; GitHub reports mergeable=false.  
**Historical exact-head CI:** push #1531 and PR #1532 passed.  
**Disposition:** Do not merge, force-push, or mass-rebase this PR as-is.

## Why the PR is not ready to merge

PR #7 was created to restore committed Android source under `AetherAI/` and replace the stale root ZIP/patcher build path. The current main branch already has an independently established `AetherAI/` source tree and later feature work. The two histories have diverged substantially. The compare is not a simple 34-commit update; it represents a large duplicate/add-add source history and 325-file diff. Merging wholesale risks replacing newer mainline source, version metadata, CI policy and security fixes with an older Build280 baseline.

A successful run on the PR's own head does not resolve ancestry conflicts or prove that a merge result will build.

## Review-comment freshness

CodeRabbit comments were attached to older commits in the PR history (including `5563f998...` and `6ac6bcd5...`). They must be treated as review leads, not automatically as findings against current head `de31c677...`. The current head was sampled directly for several high-impact findings:

| Historical review finding | Current-head inspection | Disposition |
|---|---|---|
| Missing `HIERARCHY_TREE` branch could fail compilation | `parseResponse` now dispatches `HIERARCHY_TREE` before the exhaustive `when`, with an explicit defensive branch | Appears fixed; current PR exact-head CI passed |
| Release tests/lint blocked without keystore | Required signing values are checked in `doFirst` for `packageFullRelease` / `packageLiteRelease`, not at Gradle configuration time | Appears fixed |
| Windows wrapper relied on global Gradle | `gradlew.bat` reads `gradle-wrapper.properties` and bootstraps the pinned distribution | Appears fixed |
| Custom loopback endpoint rejected by cleartext policy | Manifest references a network security config; cleartext is false by default and permitted only for localhost/loopback names | Appears fixed; external cleartext remains blocked |
| Source verifier did not reject root ZIPs / legacy patcher workflow | Verifier checks root `NOUS-*.zip` files and legacy ZIP/patcher workflow patterns | Appears fixed |
| Launch backup discovery missed v4 / unbounded reads | Shared format check recognizes v1–v4; launch discovery uses bounded candidate reads with a 50 MB ceiling | Appears fixed |
| Restore journal could accept out-of-scope preference file names | Journal decoding restricts preference names to `RESTORE_ROLLBACK_PREFERENCE_FILES` | Appears fixed |
| Conversation inventory treated read failures as empty | Capture/rollback check `ConversationStore.lastReadError` after list/load operations | Appears fixed |
| Rollback lacked durable terminal marker | Restore writes a durable `ROLLED_BACK` terminal marker before journal cleanup | Appears fixed |

This is a targeted sample, not a complete closure of every historical review comment. Some review items may have been addressed by later commits; others require fresh review against the current head and current mainline context.

## Selective reconciliation plan

1. Preserve PR #7 and its historical CI artifacts; do not close or rewrite the branch while the current source tree remains the audit reference.
2. Use the merge base `c66d236ac68924981f679d6ba1600b21e93ba74b` to understand the divergence, but do not use the merge-base tree as the desired output.
3. Compare current main and PR #7 file-by-file for source files that are truly absent or materially improved on the PR branch.
4. Prefer small cherry-picks or patch ports into a fresh branch based on current main; do not merge the 325-file diff wholesale.
5. Prioritize build reproducibility and security fixes only after confirming they are not already present on main.
6. Preserve mainline Build285 metadata until the Build295 metadata PR #40 is reviewed/merged. Do not overwrite it with Build280 metadata.
7. Re-run the direct-source verifier, Full/Lite tests, Lint, debug APK assembly and artifacts on each selective port's exact head.
8. Compare source and runtime behavior, not just filenames or historical changelog claims.
9. Only after a clean selective branch is green should its draft PR be presented for owner review.

## Current parallel integration alternative

PR #31 (`feature/build296-work-center-and-welcome-mainline`) is a newer selective Build296 integration branch. Exact-head PR #47711370504 and push #47711364709 passed. It remains draft/open and has its own integration-base decision to resolve; it is not an automatic replacement for PR #7.

## Safety constraints

- Never restore the stale Build178 root ZIP as a build source.
- Never overwrite newer source-tree files with Build280 snapshots without a verified diff.
- Never force-push or mass-rebase PR #7 without explicit, reviewed recovery plan.
- Keep paid API use, new permissions, external writes, signing and release publication owner-controlled.

## Resume

Start from [Build301 live status](NOUS_STATUS_2026-12-06_BUILD301.md), then inspect this disposition and current PR #7 head before any migration action.
