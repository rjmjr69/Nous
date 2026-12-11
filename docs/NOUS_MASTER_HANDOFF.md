# NOUS Master Handoff — December 11, 2026

## Mandatory read order
1. [Current status](NOUS_CURRENT_STATUS_2026-12-11.md)
2. [Branch inventory](NOUS_BRANCH_INVENTORY_2026-12-11.md)
3. [Continuation handoff](NOUS_DECEMBER11_CONTINUATION_HANDOFF_2026-12-11.md)
4. [Project Map](NOUS_PROJECT_MAP.md)
5. [Universal Assistant Roadmap](NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md)
6. [Agent Execution Design](NOUS_AGENT_EXECUTION_DESIGN.md)
7. [Build321 process-death harness](NOUS_BUILD321_PROCESS_DEATH_HARNESS_2026-12-11.md)
8. [Build328–330 status](NOUS_BUILD328_329_330_STATUS_2026-12-11.md)

## Mainline
Main is Build305 / 1.10.292 / code305 at `3a0ebf814a9b633072a39132e47e5adbdfaa4eda`. PR #54 is merged. Build305 push #1921 and later PR #1938 passed. No Build306–330 feature candidate is merged.

## Verified candidates
- Build306 #55: push #1958 and PR #1959 passed; standalone branch superseded by cumulative #69.
- Build318 #69: PR #2116 passed.
- Build319 #70: PR #2171 passed.
- Build320 #72: code-bearing PR #2173 passed.
- Build321 #74: host #67 cancelled, corrected push #72 in progress; Android PR #2361 passed Full/Lite/Lint/APK. No actual process-death pass; host #61 was false-positive and invalid.
- Build322 #75: push #2226 / PR #2227 passed.
- Build323 #76: push #2234 / PR #2235 passed.
- Build324 #77: PR #2254 passed.
- Build325 #78: push #2278 / PR #2279 / rerun #2291 passed.
- Build326 #79: PR #2264 passed.
- Build327 #80: push #2328 / PR #2329 passed.
- Build328 #81: push #2332 / PR #2333 passed.
- Build329 #82: push #2355 / PR #2356 passed on corrected current head.
- Build330 #83: PR #2359 in progress.

## Branch topology
- Agent/security: #69 → #70 → #72 → #74.
- GUI: #75/#76 siblings from #69; #77 → #80 → #82.
- Provider: #78/#79 siblings from #72.
- Journal integrity: #81 stacked on #74.
- Penpot: #83 based on main.
- Docs: #56 based on main, documentation-only.
- Older #55–68 are historical/intermediate and must not be merged blindly.

## Build331 backup/restore security candidate
PR #84 is stacked on Build330 #83. It verifies V4 payload manifest identity (NOUS product and FULL_SYSTEM_BACKUP type) against the authenticated envelope while preserving V2/V3 imports. Push #2375 is in progress; PR #2376 pending.

## Immediate work order
1. Finish #74 host process-death proof. Inspect full report and logs; require first handler count 1, force-stop, different PID, same encrypted journal reopened, replay rejected before handler, and count still exactly 1.
2. Finish #83 PR CI #2359 and review the manifest pin/allowlist regression tests.
3. Preserve #82's stack on #80 and its compact-height urgent-first behavior only when pending owner attention exists.
4. Complete current docs synchronization in PR #56; verify Dropbox Paper revisions.
5. Continue independent roadmap work on isolated branches without merging.

## Owner/device acceptance
- Owner/guest transitions and owner-private Work Center/Tasks data.
- TalkBack, 48dp targets, large font, compact landscape, keyboard-open and split-screen.
- Penpot OAuth, explicit design-tab selection, five read-only operations, write rejection, revoke and local-token removal.
- Pollinations Quest-only generation with no paid spend and no exposure of secret keys.
- Release signing/distribution only after explicit keystore approval.

## Non-negotiable boundaries
Free-first; paid providers never automatic; exact fresh owner approval; no model self-authorization; no automatic retry/resume for unknown external side effects; unresolved outcomes owner-review-only; no secret exposure; Full/Lite parity; no main merge, signing or distribution without explicit owner authorization.
