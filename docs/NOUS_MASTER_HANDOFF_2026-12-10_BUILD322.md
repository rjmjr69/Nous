# NOUS continuation handoff — December 10, 2026 (Build322)

## Current source-of-truth boundaries

- Repository: https://github.com/rjmjr69/Nous
- Main remains Build305 / 1.10.292 / versionCode 305. Feature branches and draft PRs are not releases.
- Build318 clean-mainline integration candidate is PR #69, branch `integration/build318-mainline-owner-outcome-review`, code head `c1209607d2300983ea8e61a3caefe0301086ca76`, exact-head PR CI #2116 passed.
- Build319 PR #70 adds owner acknowledgement for external/derived provenance and passed #2171.
- Build320 PR #72 applies the owner-enabled strict privacy settings to actual OpenRouter requests; code-bearing head passed #2173. Its later docs-only PR run #2175 was cancelled.
- Build321 PR #74 adds a debug-only host-controlled Android process-death test using the real encrypted DataStore journal. Latest code head `6f50a468b6ac6e512662668db947bbfeb12c5032` adds PID-before/after force-stop assertions; exact-head PR CI #2220 and emulator workflow #30 are in progress. Earlier runs #2215/#2216 and #28/#29 are superseded.
- Build322 draft PR #75, branch `ui/build322-task-history-compact-scroll`, is based on PR #69's validated Build318 code head `c1209607d2300983ea8e61a3caefe0301086ca76`. It bounds the nested recent-activity LazyColumn to 420dp and adds Compose/Robolectric compact-screen tests for 15 task items and outer scrolling. Version 1.10.309 / code322. Initial push #2218 found one test-query failure (targeting a lazy item before it was composed). The test now scrolls the list by index using `performScrollToIndex(14)`. Fresh exact-head push #2226 is in progress. PR #2227 was initially cancelled after documentation-only branch updates, then restarted by rerunning the cancelled job; it is now in progress.

## User constraints

- Continue independent workstreams; do not stall on one issue.
- Keep the Android app free-first/local-first and lightweight. No paid provider use without explicit owner approval.
- Preserve owner-only security, guest isolation and exact-action approvals.
- Do not merge PRs, sign releases, distribute APKs or claim device acceptance without explicit owner authorization.
- The user primarily works from an Android phone; keep instructions and acceptance tasks phone-friendly.
- Update README, Project Map, Universal Assistant Roadmap, Agent Execution Design, dated handoffs and Dropbox Paper documents at meaningful milestones.

## Next steps

1. Verify Build321 PR #74 regular and emulator workflow results. Inspect the host log artifact, not only the workflow conclusion. Check whether the debug-only service starts from adb shell, whether force-stop actually kills the isolated process, whether the same encrypted journal reopens, and whether the side-effect counter remains one.
2. Finish Build322 PR/CI exact-head validation. If Compose/Robolectric nested scroll test fails, inspect actual semantics and scroll containers; do not weaken assertions or remove the fifteenth-item check.
3. Continue GUI work independently: review the full Tasks/Work Center experience on compact and expanded widths; prioritize actual phone usability, touch targets, TalkBack labels and truthful provider/status data.
4. Keep Build319/320/321 stack and PR63 sibling topology explicit; do not bulk-merge stale/sibling branches.
5. Refresh Dropbox Paper Master Handoff, Universal Assistant Roadmap, Build/Integration History and Project Control Center after exact CI outcomes are verified.
6. Keep all PRs draft/unmerged; physical phone acceptance, merge, signing and distribution remain separate owner-controlled gates.

## Latest research anchors

- Compose lazy lists and bounded nested scrolling: https://developer.android.com/develop/ui/compose/lists
- Compose nested scroll modifiers: https://developer.android.com/develop/ui/compose/touch-input/scroll/nested-scroll-modifiers
- Android process lifecycle: https://developer.android.com/guide/components/activities/process-lifecycle
- DataStore atomic updates: https://developer.android.com/reference/androidx/datastore/core/DataStore
- IETF Idempotency-Key Internet-Draft -09: https://datatracker.ietf.org/doc/html/draft-ietf-httpapi-idempotency-key-header-09

The IETF document remains an active Internet-Draft, not a published RFC. Client-generated idempotency keys do not force a remote service to enforce deduplication; remote side effects can still have ambiguous outcomes.
