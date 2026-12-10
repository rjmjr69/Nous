# NOUS Build318 status — December 10, 2026

## Candidate

- Branch: integration/build318-mainline-owner-outcome-review
- Base: main / Build305 commit 3a0ebf814a9b633072a39132e47e5adbdfaa4eda. Cumulative clean-mainline port of Build306, Build307 and Build308.
- Version: 1.10.305 / versionCode 318.
- Draft PR #69 will target main as a cumulative integration candidate.

## Implemented

- Added a metadata-only AgentActionOutcomeReviewItem projection.
- Extended the journal contract with listUnresolvedForOwnerReview().
- Encrypted DataStore adapter returns DISPATCH_STARTED and OUTCOME_UNKNOWN records newest first.
- In-memory test journal implements the same query.
- AgentToolRegistry exposes unresolved entries to the runtime.
- NousAgentToolRuntime gates the query behind an active owner session and rejects guest mode.
- MainActivity loads the projection only for owner-visible Tasks / Work Center and clears it on owner lock or guest activation.
- AgentTasksScreen shows a bounded review panel with tool, short task reference, status and update time; raw step identifiers are not rendered.
- Signal Loom Work Center shows an owner-control warning and opens Tasks when unresolved action outcomes exist.
- Tasks screen is vertically scrollable to keep expanded review content reachable on phones.

## Safety boundary

- The UI receives no idempotency key, fingerprint, arguments, approval grant, credential, destination, target or output.
- There is no retry, replay, resume, dismissal or action-state mutation in this UI.
- Unresolved journal entries remain blocked until an authoritative future resolution path exists.
- No new tool, permission, paid provider, background execution or external-write scope is introduced.

## Tests added

- DataStore query filters to DISPATCH_STARTED / OUTCOME_UNKNOWN and sorts newest first.
- Confirmed success, confirmed non-application and PREPARED are excluded.
- Agent executor test confirms failed independent verification is visible in the owner review projection.

## Validation

- Build306 PR #55 latest head c7bc40647733e9de470c22ec7932cd15a2dde793 passed exact-head push #1958 and PR #1959.
- Documentation PR #56 exact-head PR CI #1960 passed.
- Build307 PR #57 latest head 75b62eff9c5c1d73bf74ceac0e7d9e245523ec8e passed exact-head push #1961 and PR #1962.
- Original Build306 PR #55 passed #1958/#1959, Build307 PR #57 passed #1961/#1962, and Build308 PR #58 passed #1978/#1979. The cumulative clean-mainline Build318 stack requires its own exact-head PR CI. Build316 #66 and Build317 #68 individually passed #2075 and #2106.
- Physical-device owner/guest transition acceptance remains outstanding.
- No merge, release signing or distribution authorized by this work.
