# NOUS current status — December 10, 2026

## Mainline

- Main: Build305 / version 1.10.292 / versionCode 305.
- Merged: PR #46 Build303 mainline + Work Center; #47 OpenRouter Fastest routing; #49 actual provider attribution; #50 credential-safe Pollinations HTTP; #52 Build304 owner-session privacy and verified-step checkpoints; #54 Build305 encrypted idempotency contract/journal.
- No Build306–309 feature PR has been merged.

## Active feature branches

| Build | PR | Version / code | Latest validation |
|---|---|---|---|
| Build306 — durable agent dispatch enforcement | [#55](https://github.com/rjmjr69/Nous/pull/55) | 1.10.293 / 306 | Push #1958 and PR #1959 passed |
| Build307 — Tasks → Work Center shortcut | [#57](https://github.com/rjmjr69/Nous/pull/57) | 1.10.294 / 307 | Push #1961 and PR #1962 passed |
| Build308 — owner action-outcome review | [#58](https://github.com/rjmjr69/Nous/pull/58) | 1.10.295 / 308 | Push #1978 passed; PR #1979 running |
| Build309 — provenance integrity and summary lineage | [#59](https://github.com/rjmjr69/Nous/pull/59) | 1.10.296 / 309 | Push #1982 and PR #1983 running |
| Documentation sync | [#56](https://github.com/rjmjr69/Nous/pull/56) | docs-only | PR #1960 passed; this refresh requires revalidation |

All feature PRs remain draft/open. PR #59 is a full-stack validation candidate and includes the Build306–308 base changes plus Build309.

## Build306

- Encrypted DataStore journal is integrated at AgentToolRegistry dispatch.
- Persists DISPATCH_STARTED before consequential handler entry.
- Rechecks owner session, guest mode, capability and paid-use authorization immediately before dispatch.
- CONFIRMED_SUCCEEDED only after independent host-side verification.
- Cancellation, failed verification and uncertain remote outcomes remain OUTCOME_UNKNOWN; no automatic replay.
- Exact-head Full/Lite tests, Lint and debug APK CI passed.

## Build308

- Owner-only review queue surfaces DISPATCH_STARTED / OUTCOME_UNKNOWN in Tasks and Signal Loom Work Center.
- The UI exposes only tool, short task reference, state and timestamp.
- No retry, dismiss, replay, resume or state-clearing control.
- Locked/guest sessions do not see the private count.
- Push #1978 passed Full/Lite tests, Lint, debug APK assembly and artifact upload. PR #1979 is still running.

## Build309

- Fixes last-write-wins provenance downgrade for identical content hashes.
- Preserves every distinct source descriptor in the ledger and authorization envelope.
- Bounded per-task provenance: 128 value hashes / 256 descriptors; overflow clears provenance so future resolution becomes UNKNOWN.
- Captures verified provenance across user, app-private, connected-service, external, tool-output, model-generated and unknown origins.
- Model summaries inherit strictest parent sensitivity and visibility; model summaries remain MODEL_GENERATED, unknown ancestry remains UNKNOWN.
- Adds parent-first transitive lineage resolution, maximum depth 32; missing parents fail closed.
- Exact-head push #1982 and PR #1983 are running.

## Research and next milestones

1. Complete Build308 and Build309 exact-head CI; review test and Lint reports.
2. Extend process-death/cancellation tests across every dispatch boundary.
3. Verify provenance survives multi-step handoffs without persisting raw source content.
4. Owner phone acceptance: locked/guest transitions, review queue visibility, TalkBack, 320–600dp layouts.
5. Pollinations Quest-only image generation physical-device acceptance.
6. Research cache-aware OpenRouter Fastest routing: explicit provider.sort bypasses the default adaptive router; default routing pins follow-up requests to the original provider while prompt cache is warm. Evaluate preferred_max_latency without relaxing Free Only allowlists, zero-price caps, strict privacy or no-fallback.
7. Keep all PRs draft; no merge, release signing or distribution until owner authorization.

## Non-negotiable boundaries

- Free-first; paid services never auto-enabled.
- Owner-only approval for consequential operations.
- No model self-authorization, arbitrary shell or broad permissions.
- No automatic retry or resume after uncertain side effects.
- Debug APKs are not signed release APKs.
