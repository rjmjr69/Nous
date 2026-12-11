# NOUS Start Here — December 11, 2026

## Read this first
1. [Current status](NOUS_CURRENT_STATUS_2026-12-11.md)
2. [Branch inventory](NOUS_BRANCH_INVENTORY_2026-12-11.md)
3. [December 11 continuation handoff](NOUS_DECEMBER11_CONTINUATION_HANDOFF_2026-12-11.md)
4. [Project Map](NOUS_PROJECT_MAP.md)
5. [Universal Assistant Roadmap](NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md)
6. [Agent Execution Design](NOUS_AGENT_EXECUTION_DESIGN.md)
7. [Build321 process-death harness](NOUS_BUILD321_PROCESS_DEATH_HARNESS_2026-12-11.md)
8. [Build328–330 status](NOUS_BUILD328_329_330_STATUS_2026-12-11.md)

## Authoritative repository state
Main remains Build305 / 1.10.292 / code305 at `3a0ebf814a9b633072a39132e47e5adbdfaa4eda`. PR #54 is merged. Build305 push #1921 and later PR #1938 passed. No Build306–330 feature PR is merged.

## Immediate work
- Build321 #74: host push #65 (prior head), host PR #67 and Android PR #2361 are in progress. Host #61 is invalid (no first result, no PID/replay assertion, tee masked failure). No process-death pass claimed.
- Build330 #83: PR CI #2359 passed on current head; push #2358 is still running on an earlier code commit.
- Build329 #82: corrected exact-head push #2355 and PR #2356 passed.
- Build328 #81: push #2332 and PR #2333 passed.
- Continue the #69 → #70 → #72 → #74 agent/security chain; GUI #75/#76 → #77 → #80 → #82; provider #78/#79; #81 journal integrity; #83 Penpot.

## New work — Build331
PR #84 adds authenticated V4 backup manifest identity checks. Push #2375 is in progress; PR #2376 pending. Read `NOUS_BUILD331_STATUS_2026-12-11.md` before changing this branch.

## Owner constraints
Free-first; paid providers never automatic; exact fresh owner approval; no model self-authorization; unknown side effects owner-review-only; no automatic retry/resume; no secret exposure; Full/Lite parity; no feature merge, release signing or distribution without explicit owner authorization.
