# NOUS current status — December 10, 2026

## Mainline truth
- Main remains Build305 / version 1.10.292 / versionCode 305.
- Merged: PR #46 Build303 integration and Work Center; #47 OpenRouter Free Only Fastest routing; #49 actual OpenRouter serving-provider attribution; #50 credential-safe Pollinations HTTP; #52 Build304 owner-session privacy and verified-step checkpoints; #54 Build305 encrypted DataStore idempotency journal.
- No Build306–313 feature PR has been merged.
- No release signing, distribution or physical-device acceptance is claimed.

## Active feature candidates

| Build | PR | Version / code | Latest validation |
|---|---|---|---|
| Build306 — dispatch idempotency enforcement | [#55](https://github.com/rjmjr69/Nous/pull/55) | 1.10.293 / 306 | Push #1958 and PR #1959 passed |
| Build307 — Tasks Work Center shortcut | [#57](https://github.com/rjmjr69/Nous/pull/57) | 1.10.294 / 307 | Push #1961 and PR #1962 passed |
| Build308 — owner action-outcome review | [#58](https://github.com/rjmjr69/Nous/pull/58) | 1.10.295 / 308 | Push #1978 and PR #1979 passed |
| Build309 — provenance and summary lineage | [#59](https://github.com/rjmjr69/Nous/pull/59) | 1.10.296 / 309 | Push #1993 and PR #1994 passed |
| Build310 — cancellation/restart crash tests | [#60](https://github.com/rjmjr69/Nous/pull/60) | 1.10.297 / 310 | Push #2014 and PR #2015 passed |
| Build311 — provenance overflow latch | [#61](https://github.com/rjmjr69/Nous/pull/61) | 1.10.298 / 311 | PR #2011 passed |
| Build312 — observation-lineage overflow latch | [#62](https://github.com/rjmjr69/Nous/pull/62) | 1.10.299 / 312 | PR #2019 in progress |
| Build313 — Tasks screen compact-display scrolling | [#63](https://github.com/rjmjr69/Nous/pull/63) | 1.10.300 / 313 | PR #2023 in progress |
| Documentation synchronization | [#56](https://github.com/rjmjr69/Nous/pull/56) | docs-only | Prior #1960 passed; current refresh requires fresh review/validation |

All listed PRs are draft/open. Exact-head CI success means source tests, lint, debug packaging and artifact stages passed; it does not mean physical-device acceptance or release readiness.

## Build309–Build311 security work
- Build309 preserves all distinct source/sensitivity descriptors for the same value, includes all descriptors in the authorization envelope, propagates strictest sensitivity/visibility to summaries, and adds bounded transitive lineage.
- Build310 tests cancellation while a consequential handler is suspended, cancellation during independent verification, and restart through a new DataStore/registry against the same journal file. This is a restart simulation, not an instrumented OS process-kill test.
- Build311 latches provenance overflow task-wide for either >128 distinct value hashes or >256 descriptors. Later values remain UNKNOWN until task cleanup.

## Build312 security work
- AgentObservationLedger previously evicted its oldest entry when a task exceeded 256 observations.
- Build312 clears the task's lineage map and latches overflow on observation 257.
- Later capture, summary derivation, lookup and lineage resolution remain blocked until clear(taskId).
- This metadata lineage layer does not grant authorization. The separate AgentProvenanceLedger remains independently bounded.

## Build313 GUI work
- AgentTasksScreen's outer Column was not scrollable, so approvals, notes, inbox and recent activity could become unreachable on small phone screens.
- Build313 adds an outer vertical scroll container and bounds nested recent-activity and queued-request LazyColumn lists at 420dp and 220dp.
- Compose UI regression tests verify recent activity can be scrolled into view and the Work Center shortcut remains available.

## Branch topology — integration warning
- Build310 and Build311 are siblings based on Build309.
- Build312 and Build313 are siblings based on Build311.
- Do not merge sibling PRs independently. Select an integration order, rebase/stack the second candidate, reconcile version metadata, and rerun exact-head CI.
- Main is not modified by these feature branches.

## Immediate next work
1. Inspect PR #2019 and #2023 exact-head CI results and logs.
2. Correct any failures without stalling the other workstream.
3. Reconcile Build310/311 and Build312/313 deliberately; preserve all tests and source changes.
4. Continue OpenRouter privacy/routing and provider-attribution research.
5. Continue GUI refinement and plan physical-phone owner/guest/lock, TalkBack, scrolling and Pollinations image acceptance.
6. Keep all PRs draft until reviewed; no merge, signing, distribution, automatic retry or replay without explicit authorization.
