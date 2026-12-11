# NOUS current status — December 11, 2026

## Mainline truth
- Main is Build305 / 1.10.292 / versionCode 305 at `3a0ebf814a9b633072a39132e47e5adbdfaa4eda`.
- PR #54 (Build305 encrypted idempotency journal) is merged.
- Build305 exact-head push CI #1921 passed. Later exact-head PR CI #1938 passed on merged head `7ee833047f4f18e634abc5f6a3df8446308cfb95`. PR CI #1922 was cancelled and is not counted.
- No Build306–330 feature PR is merged. PR #56 is documentation-only and remains draft/open.
- No release signing, distribution or physical-device acceptance is claimed.

## Verified feature candidates
| Build | PR | Feature | Exact-head validation |
|---:|---:|---|---|
| 306 | #55 | Agent dispatch idempotency enforcement | Push #1958 and PR #1959 passed; historical/standalone candidate superseded by #69 |
| 318 | #69 | Clean-mainline agent dispatch, Tasks shortcut and owner outcome review | PR #2116 passed |
| 319 | #70 | Owner acknowledgement for external/derived provenance | PR #2171 passed |
| 320 | #72 | OpenRouter strict privacy on actual requests | Code-bearing PR #2173 passed |
| 321 | #74 | Actual Android process-death replay test | Android PR #2361 passed Full/Lite/Lint/APK; host push #65 failed before the app test during APK install; host PR #67 was cancelled; corrected host push #72 is in progress with `pm install-create` readiness preflight; no process-death pass |
| 322 | #75 | Tasks history compact-phone scrolling | Push #2226 / PR #2227 passed |
| 323 | #76 | Adaptive Work Center breakpoints | Push #2234 / PR #2235 passed |
| 324 | #77 | Work Center accessibility semantics | PR #2254 passed |
| 325 | #78 | OpenRouter cache-aware Fastest routing | Push #2278 / PR #2279 / rerun #2291 passed |
| 326 | #79 | Pollinations sk_ credential redaction | PR #2264 passed |
| 327 | #80 | Work Center responsive configuration regression tests | Push #2328 / PR #2329 passed |
| 328 | #81 | Encrypted journal corruption fail-closed | Push #2332 / PR #2333 passed |
| 329 | #82 | Compact-height owner-attention priority | Push #2355 / PR #2356 and docs-only refresh PR #2370 passed |
| 330 | #83 | Penpot manifest pin consistency and OAuth setup clarity | Push #2358 and PR #2359 passed on Build330; stacked-base refresh #2378 passed |

## Build331 — authenticated backup manifest consistency
- PR #84 is stacked on Build330 PR #83; branch `security/build331-authenticated-backup-manifest-consistency`, version 1.10.318 / code331.
- V4 import now verifies encrypted manifest product=NOUS and backupType=FULL_SYSTEM_BACKUP in addition to schema version, while preserving V2/V3 import.
- Adds independently authenticated fixtures for valid and mismatched manifest metadata.
- PR #2376 passed Full/Lite, Lint, APK assembly and artifacts; push #2375 remains in progress; Build330 base refresh #2378 passed. No push-CI pass claimed.

## Critical Build321 process-death gate
The host-controlled emulator test must prove all of the following:
1. First isolated app process durably writes DISPATCH_STARTED and invokes the fake handler once.
2. Host force-stops the complete app process.
3. A different PID starts and reopens the same encrypted journal.
4. Same task/step is blocked before the handler can run again.
5. The record remains unresolved/owner-review and the durable side-effect counter remains exactly one.

Host run #61 is invalid: the first handler result file was never produced, the PID/replay assertion was not reached, and a tee pipeline masked the child script's failure. Current PR #74 head is `1a662420f018fdfd12a51fd0dfbfe47dac34f16d`; host workflow #67 and Android PR CI #2361 are in progress. No process-death pass is claimed.

## Branch topology
- Agent/security: #69 → #70 → #72 → #74.
- GUI: #75 and #76 are siblings from #69; #77 → #80 → #82.
- Provider: #78 and #79 are siblings from #72.
- Journal corruption hardening: #81 is stacked on #74.
- Penpot: #83 is a separate main-based candidate.
- Docs: #56 is documentation-only, based directly on main.
- Earlier #55–68 include historical features and intermediate ports. Preserve traceability; compare unique diffs and ancestry before cleanup or integration.

## Penpot status
Main already contains remote MCP OAuth/PKCE, encrypted token storage, owner gating, explicit design-tab verification/selection, five bounded read-only operations and raw model execute_code blocking. Build330 #83 aligns the native plugin-manifest URL pin with the readiness checker, clarifies OAuth-first setup and removes inaccurate GitHub Pages prerequisite wording. Remaining owner-device checks: OAuth callback/browser return, explicit design-tab selection, five read-only inspections, write rejection, Penpot revoke and NOUS local-token removal.

## Remaining physical-device acceptance
- Owner/guest transitions and owner lock for Work Center/Tasks/private notes.
- TalkBack, 48dp targets, large font, compact landscape, keyboard resize, split-screen and orientation.
- Penpot OAuth, tab selection, read-only operations, write rejection and revoke/local-token removal.
- Real Pollinations Quest-only image generation; never request or expose an `sk_` token and never spend paid balance.
- Build321 process-death proof remains an automated host-emulator gate, separate from physical-device acceptance.

## Product and security invariants
Free-first; no automatic paid use; exact fresh owner approval; no model self-authorization; no automatic retry/resume for uncertain external writes; unknown outcomes remain owner-review-only; no secret exposure; Full/Lite parity; no release signing or distribution without owner approval; no feature merge without explicit owner authorization.
