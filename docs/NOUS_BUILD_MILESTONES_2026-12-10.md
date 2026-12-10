# NOUS build milestones — December 10, 2026

## Mainline
Main remains Build305 / 1.10.292 / code 305. PRs #46, #47, #49, #50, #52 and #54 are merged. No Build306–313 candidate is merged.

## Build306 / PR #55 — passed
Encrypted DataStore action journal integrated at AgentToolRegistry dispatch. Persists DISPATCH_STARTED before handler entry, rechecks owner/guest/capability/paid-use gates and records OUTCOME_UNKNOWN for ambiguous outcomes. Exact-head push #1958 and PR #1959 passed.

## Build307 / PR #57 — passed
Adds the Work Center shortcut from Tasks. Exact-head push #1961 and PR #1962 passed.

## Build308 / PR #58 — passed
Adds a metadata-only, owner-session-gated review queue for DISPATCH_STARTED and OUTCOME_UNKNOWN. No retry/replay/dismissal controls. Exact-head push #1978 and PR #1979 passed.

## Build309 / PR #59 — passed
Preserves multiple provenance descriptors per value hash, prevents sensitivity downgrade, propagates strictest summary sensitivity/visibility and adds bounded transitive lineage. Exact-head push #1993 and PR #1994 passed.

## Build310 / PR #60 — passed
Adds cancellation tests at consequential handler and independent verification boundaries plus a DataStore-backed restart simulation. Exact-head push #2014 and PR #2015 passed. The restart test creates a new DataStore and registry against the same file; it is not an instrumented Android process kill.

## Build311 / PR #61 — passed
Adds a task-lifetime provenance overflow latch for >128 value hashes or >256 descriptors. Later observations remain UNKNOWN until cleanup. Exact-head PR #2011 passed.

## Build312 / PR #62 — validation running
Replaces AgentObservationLedger's silent oldest-entry eviction at 256 with a task-lifetime overflow latch. Observation 257 clears the map and blocks later capture, summary derivation, lookup and lineage resolution until cleanup. Exact-head PR CI #2019 is running.

## Build313 / PR #63 — validation running
Makes AgentTasksScreen scrollable on compact phone displays, bounds nested LazyColumn lists and adds Compose UI scroll tests. Exact-head PR CI #2023 is running.

## Integration topology
Build310 and Build311 are siblings on Build309. Build312 and Build313 are siblings on Build311. Integrate deliberately; do not merge siblings independently. No feature merge, release signing, distribution or device acceptance is claimed.
