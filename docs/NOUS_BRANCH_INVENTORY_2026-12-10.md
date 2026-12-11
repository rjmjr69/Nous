# NOUS branch inventory — December 10, 2026

## Main
- `main`: Build305 / 1.10.292 / code305.
- Merged PRs: #46, #47, #49, #50, #52, #54.
- Main is not being modified by the active feature branches.

## Current cumulative agent/security chain
| PR | Build | Branch | Base | Status |
|---:|---:|---|---|---|
| #69 | 318 | `integration/build318-mainline-owner-outcome-review` | main | Exact-head PR CI #2116 passed |
| #70 | 319 | `security/build319-owner-provenance-acknowledgement` | #69 | Exact-head PR CI #2171 passed |
| #72 | 320 | `privacy/build320-openrouter-strict-request-policy-v3` | #70 | Code-bearing PR CI #2173 passed; docs-only #2175 cancelled |
| #74 | 321 | `security/build321-android-process-death-recovery-test` | #72 | Android CI #2220 passed; host test fix c940ff...; host push #38 in progress |

## GUI candidates
| PR | Build | Branch | Base | Status |
|---:|---:|---|---|---|
| #75 | 322 | `ui/build322-task-history-compact-scroll` | #69 | Code head passed push #2226 / PR #2227 |
| #76 | 323 | `ui/build323-workcenter-adaptive-breakpoints` | #69 | Code head passed push #2234 / PR #2235 |
| #77 | 324 | `ui/build324-workcenter-accessibility-semantics` | #76 | Exact-head PR CI #2254 passed |

#75 and #76 are sibling candidates; do not merge them independently without reconciling their common GUI base. #77 is intentionally stacked on #76.

## New independent candidates based on Build320
| PR | Build | Branch | Base | Status |
|---:|---:|---|---|---|
| #78 | 325 | `feature/build325-openrouter-cache-aware-fastest` | #72 | Push #2260 pending; PR #2261 in progress |
| #79 | 326 | `security/build326-pollinations-secret-redaction` | #72 | PR #2264 in progress |

## Earlier feature branches #55–68
These contain the initial feature development and intermediate ports:
- #55 Build306 dispatch idempotency enforcement.
- #57 Build307 Tasks Work Center shortcut.
- #58 Build308 owner action-outcome review queue.
- #59 Build309 provenance-carrying summaries/tool handoffs.
- #60 Build310 cancellation and DataStore restart tests.
- #61 Build311 provenance overflow latch.
- #62 Build312 observation-lineage overflow latch.
- #63 Build313 Tasks compact-phone scrolling.
- #64 Build314 strict privacy request wiring.
- #65 Build315 owner provenance acknowledgement.
- #66 Build316 clean-mainline agent dispatch port.
- #68 Build317 Tasks Work Center shortcut port v2.

The cumulative #69/#70/#72 chain ports or supersedes much of this work. Keep the older PRs for traceability until the owner approves cleanup; do not merge them independently. Compare unique diffs and commit ancestry before any rebase, close or merge.

## Penpot integration already in main
- Main Build305 contains remote MCP OAuth/PKCE, encrypted token storage, explicit tab-session verification/selection, bounded read-only inspection operations and raw model execute_code blocking.
- Historical branches: #256–269, penpot-cimd-hosting/v2/v3, penpot-readonly-plugin, penpot-bridge-diagnostics, penpot-least-privilege-bridge and penpot-readonly-bridge-clean/security-hardening.
- These are superseded development streams, not active PRs to merge. Remaining Penpot work is owner-device acceptance; see docs/NOUS_PENPOT_SETUP_GUIDE.md.

## Documentation
- #56 is the documentation-only synchronization PR based on main.
- This branch contains the current status, roadmap, branch inventory, handoffs, build milestones and research notes. It does not contain app source changes.

## Safety / delivery rules
- All feature PRs remain draft/open.
- No feature merge, mainline modification, release signing, distribution or device acceptance is authorized.
- Free-first routing remains hard-bounded; paid routes never activate automatically.
- Never request or expose Pollinations `sk_` secrets.
