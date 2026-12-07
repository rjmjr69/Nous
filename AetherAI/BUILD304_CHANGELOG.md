# Build304 — Work Center owner-session privacy boundary

**Version:** 1.10.291  
**Version code:** 304  
**Base:** Build303 selective mainline integration (PR #46)

## Security fix

- Add a synchronous, pure Work Center snapshot policy that returns an empty snapshot unless the owner session is unlocked and guest mode is inactive.
- Apply the policy at the Work Center rendering boundary, rather than relying only on asynchronous state cleanup after a lock or guest transition.
- Hide task counts, pending approvals, private-note counts, recent activity titles/details, provider/model attribution and route-mode details from locked and guest sessions.
- Preserve the complete snapshot for an unlocked, non-guest owner session.

## Scope and invariants

- No new permissions, provider requests, external writes, paid API use or background execution.
- Existing guest navigation restrictions and state-clearing effects remain defense in depth.
- No changes to task execution, approval grants, owner credentials, provider routing or image generation.
- Build304 is stacked on PR #46 and is not independently integrated into main.

## Validation

- Regression tests cover guest mode, locked owner mode and normal owner visibility.
- Full/Lite unit tests, Android Lint and debug APK assembly must pass on the exact PR head.
- Physical-device transition testing remains a separate acceptance gate.


## Mainline integration checkpoint — December 7, 2026

- Build303 foundation PR #46 has been merged into main with merge commit dfc5d9a9acd580d76d9123947c10e03a6af3185f.
- OpenRouter Fastest routing PR #47, selected-provider attribution PR #49 and credential-safe Pollinations HTTP PR #50 have also merged into main.
- Build304 PR #52 has been retargeted from the merged integration branch to main. The exact source head remains e3a55ba39a89750e010404d3e8e6e4d74567c46b; its previous exact-head Full/Lite tests, lint and APK CI passed, but a fresh validation against the updated mainline is required before merge.
- Physical owner/guest transition acceptance remains an owner-device gate.
