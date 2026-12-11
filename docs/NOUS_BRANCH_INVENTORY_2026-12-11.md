# NOUS branch inventory — December 11, 2026

## Main and backup
- Main: Build320, dc98a7a182404c6881b7bb6b65135041c8b17fd0.
- Backup: archive/main-pre-integration-2026-12-11, 3a0ebf814a9b633072a39132e47e5adbdfaa4eda.
- Merged: PR #69 Build318; PR #85 Builds319–320.

## Current cumulative integration PRs
| PR | Build | Feature | Current status |
|---|---:|---|---|
| #74 | 321 | Android process-death no-replay proof | Host push #79 and host PR #80 in progress; Android PR #2407 in progress |
| #75 | 322 | Tasks history scrolling | Previous exact-head CI #2226/#2227 passed |
| #76 | 323 | Adaptive Work Center breakpoints | Previous exact-head CI #2234/#2235 passed |
| #77 | 324 | Work Center accessibility semantics | Previous exact-head CI #2254 passed |
| #86 | 325–326 | OpenRouter cache-aware Fastest + Pollinations secret redaction | Current exact-head PR CI #2409 in progress |
| #80 | 327 | Work Center configuration regression tests | #2328/#2329 passed |
| #81 | 328 | Journal corruption fail-closed | #2332/#2333 passed; stacked on #74 |
| #82 | 329 | Compact-height owner-review priority | Code head #2355/#2356 passed; docs #2370 passed |
| #83 | 330 | Penpot manifest pin consistency | #2358/#2359 and refresh #2378 passed |
| #84 | 331 | Authenticated backup manifest identity | #2375/#2376 passed |

## Source branches included in integration PRs
- #70 and #72 → merged PR #85 (Build319/320).
- #78 and #79 → cumulative PR #86 (Build325/326); close after #86 merges.
- #75/#76/#77/#80/#82 are GUI stack.
- #74 → #81 process-death/journal-integrity stack.
- #83 → #84 Penpot/backup stack.

## Superseded PRs closed
#55, #57, #58, #66, #68: integrated in PR #69.
#56: stale documentation snapshot; new docs PR replaces it.

## Merge order
Mainline Build320 → Build321 → Builds322–324 → Builds325–326 → Build327 → Build328 → Build329 → Builds330–331.
Do not merge around the Build321 host process-death gate. Use merge commits to preserve stacked branch ancestry.
