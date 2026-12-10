# NOUS continuation handoff — December 10, 2026

## Read first
1. This handoff.
2. `NOUS_CURRENT_STATUS_2026-12-10.md`.
3. `NOUS_PROJECT_MAP.md`.
4. `NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md`.
5. `NOUS_AGENT_EXECUTION_DESIGN.md`.
6. Build310–Build313 status reports and branch inventory.

## Current truth
Main remains Build305 / 1.10.292 / code 305. PRs #46, #47, #49, #50, #52 and #54 are merged. No Build306–313 feature PR is merged.

## Validated
- Build309 #59: exact-head push #1993 and PR #1994 passed.
- Build310 #60: exact-head push #2014 and PR #2015 passed. Tests cover cancellation during handler, cancellation during independent verification and reopening the same DataStore file with a new registry. This is not an instrumented Android process-kill test.
- Build311 #61: exact-head PR #2011 passed; task-lifetime provenance overflow latch.

## Active
- Build312 #62: AgentObservationLedger overflow latch at observation 257; PR CI #2019 running.
- Build313 #63: Tasks screen mobile scrolling and bounded nested LazyColumn lists; PR CI #2023 running.
- Build306–309 remain open draft candidates already validated; physical-device acceptance is outstanding.

## Integration warning
Build310 and Build311 are sibling branches on Build309. Build312 and Build313 are sibling branches on Build311. Preserve both branches by deliberate rebasing/stacking and version reconciliation. Do not merge siblings independently.

## Next work
1. Inspect #2019/#2023 exact-head jobs and test logs.
2. Fix failures on their own branches; continue the other branch independently.
3. Review owner/guest visibility and provenance policy in the combined stack.
4. Continue OpenRouter privacy/provider routing review and GUI refinement.
5. Plan physical phone acceptance: owner lock/guest transitions, Tasks scrolling, Work Center, TalkBack, keyboard, orientation, Pollinations Quest-only image generation.
6. Keep PRs draft. No merge, signing, distribution, automatic retry or replay without explicit authorization.
