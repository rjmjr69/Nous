# Active NOUS Agent Handoff

**Status:** PENDING MAIN MERGE — this candidate pointer is not yet the central successor handoff. The branch/SHA is remotely reachable, but successors must use it only after PR #168 is merged.
**Updated:** 2026-12-12 23:50 UTC
**Authority:** Latest owner direction in this conversation, reconciled with live GitHub state.
**Dropbox mirror:** PENDING. After this pointer is merged to main, the Dropbox mirror may remain pending without blocking GitHub-based handoff.

## Current mainline

- Default branch: `main`
- Last observed main SHA: `d4e5adbcf14ac20e2be0045ac2134fd35b4acea0`
- Latest integrated Android build: Build376, versionName `1.10.322`, versionCode `335`
- No Build378 feature is merged yet.

## Active integration checkpoint

- PR: [#171](https://github.com/rjmjr69/Nous/pull/171)
- Branch: `integration/build377-appfunctions-mcp`
- Exact remote head: `e47ddea23d6b7c8ec7ef69bddb77751c6ed468b9`
- Base: `main` at `d4e5adbcf14ac20e2be0045ac2134fd35b4acea0`
- Compare: 116 ahead / 0 behind at last observation
- Exact-head Android CI #2970: IN PROGRESS
- Exact-head process-death #269: IN PROGRESS
- Exact-head continuity #61: PASS
- Exact-head Penpot #162: PASS
- Branch is mergeable, but required checks are not complete. No Build378 APK is validated.

## Owner direction

1. Continue toward merging the coherent Build378 candidate into `main`; do not merge overlapping PRs #166, #169, #170 or dependent GUI PR #172 separately.
2. Fix actual test, security, restore and question-routing defects; preserve full evidence and never weaken a gate to obtain a green run.
3. Keep GUI work in the same candidate: conversation-first layout, smooth destination transitions, restrained pulsing logo glow/glints, accessible reduced-motion behavior and visual polish without dashboard clutter.
4. After merge, verify the resulting main SHA and run mainline CI. Build Full/Lite from that exact merged main commit, verify package/versionCode/signing/SHA-256, and archive/share the actual artifacts.
5. Continue the separate OpenRouter OAuth atomic credential-pair transaction as a follow-up stream after Build378 integration; PR #163 is stale and its latest Android CI failed at a callback parameter mismatch, so do not merge it as-is.
6. Keep owner-device acceptance explicit: backup import must visibly change selected data and persist after restart; ordinary questions, Android 16+ AppFunctions, GUI motion/accessibility and Full/Lite parity require physical ARM64 validation.

## Next exact action

Refresh PR #171 and inspect the latest exact-head Android CI and process-death runs. If a check fails, inspect its first causal log and fix that defect on the same integration branch. If all checks pass, obtain the required independent review and merge PR #171; then verify the merge SHA and start the exact-main Build378 release workflow.

## Resume procedure for the next agent

1. Read this file from `main`, not from an arbitrary checked-out branch.
2. Verify the named branch exists remotely and that the exact SHA above is reachable using GitHub live refs (or `git ls-remote`).
3. Fetch/check out that remote branch and read its `docs/agent-state.json` and `docs/NOUS_HANDOFF_2026-12-12_BUILD378_COMBINED.md`.
4. Recheck PR #171 head, compare-to-main, workflow IDs and conclusions. If the remote head moved, reconcile it before continuing.
5. Never resume from an unpushed local commit or assume Dropbox is current. Dropbox is a mirror; its pending status is recorded separately.
