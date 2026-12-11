# NOUS continuation handoff — December 11, 2026

## Read first
1. `NOUS_CURRENT_STATUS_2026-12-11.md`
2. `NOUS_BRANCH_INVENTORY_2026-12-11.md`
3. `NOUS_PROJECT_MAP.md`
4. `NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md`
5. `NOUS_AGENT_EXECUTION_DESIGN.md`
6. `NOUS_BUILD321_PROCESS_DEATH_HARNESS_2026-12-11.md`
7. Build328–Build330 status notes.

## Mainline truth
Main remains Build305 / 1.10.292 / code305 at `3a0ebf814a9b633072a39132e47e5adbdfaa4eda`. PR #54 is merged. Build305 push #1921 and later exact-head PR #1938 passed. No Build306–330 feature PR is merged.

## Current milestones
- Build306 PR #55: push #1958 and PR #1959 passed; standalone work is superseded by cumulative #69.
- Build318 #69 PR #2116 passed.
- Build319 #70 PR #2171 passed.
- Build320 #72 code-bearing PR #2173 passed.
- Build321 #74: current head `1a662420f018fdfd12a51fd0dfbfe47dac34f16d`; host workflow #67 and Android PR #2361 in progress. Do not claim process-death proof. Host #61 was invalid because no first handler result was produced and tee masked failure.
- Build322 #75 push #2226 / PR #2227 passed.
- Build323 #76 push #2234 / PR #2235 passed.
- Build324 #77 PR #2254 passed.
- Build325 #78 push #2278 / PR #2279 / rerun #2291 passed.
- Build326 #79 PR #2264 passed.
- Build327 #80 push #2328 / PR #2329 passed.
- Build328 #81 push #2332 / PR #2333 passed.
- Build329 #82 push #2355 / PR #2356 passed on code head; docs-only refresh PR #2370 queued.
- Build330 #83 PR #2359 passed on current head; push #2358 remains in progress on earlier code commit.

## Build331 started
PR #84 is a new backup/restore security candidate stacked on Build330 #83. It validates the authenticated V4 payload manifest's product and backup type, preserving V2/V3 import compatibility. Push #2375 and PR #2376 are both in progress; Build330 base refresh #2378 is in progress. Do not claim validation until both Build331 workflows complete.

## Immediate next steps
1. Inspect Build321 host workflow #67 logs and report. Require a successful first action, force-stop, different restarted PID, persisted DISPATCH_STARTED owner-review state, and durable side-effect count exactly one. Diagnose without weakening the assertion or changing production ABI filters.
2. Finish Build330 #83 PR CI #2359. Inspect whether the manifest-pin equality test and allowlist/CORS tests pass; do not broaden allowed URLs or OAuth scopes.
3. Keep Build329 #82 stacked on validated Build327 #80; review latest exact-head test coverage and maintain compact-height behavior only when owner attention is pending.
4. Update PR #56 and canonical GitHub documents through Build330; verify all Paper document revisions and current section content.
5. Continue independent roadmap work on isolated branches. Do not merge feature branches or release-sign without explicit owner authorization.

## Branch topology
- Agent/security: #69 → #70 → #72 → #74.
- GUI: #75/#76 siblings from #69; #77 → #80 → #82.
- Provider: #78/#79 siblings from #72.
- Journal corruption: #81 stacked on #74.
- Penpot: #83 based directly on main.
- Docs: #56 based directly on main.
- Older #55–68 are historical/intermediate except their standalone CI evidence; no blind merges.

## Physical-device acceptance
- Owner/guest session transitions and private Work Center/Tasks data.
- TalkBack, large font, 48dp targets, compact landscape, keyboard-open and split-screen.
- Penpot OAuth, explicit design-tab selection, five read-only operations, write rejection, revoke and local-token removal.
- Pollinations Quest-only generation with no paid spend and no exposure of secret keys.
- Release signing/distribution remains prohibited until owner keystore approval.

## Non-negotiable constraints
Free-first; paid providers never automatic; exact fresh owner approval; no model self-authorization; no automatic retry/resume for unknown external side effects; unresolved outcomes owner-review-only; no secret exposure; Full/Lite parity; no main merge without explicit owner authorization.
