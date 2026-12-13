> Historical snapshot archived 2026-12-13. This file is not the live project pointer. Use [ACTIVE_HANDOFF.md](../ACTIVE_HANDOFF.md) and [agent-state.json](../agent-state.json) for current status.

# GitHub cleanup and active workstreams — 2026-12-13

**Repository:** `rjmjr69/Nous`  
**Integration candidate:** PR #171, `integration/build377-appfunctions-mcp`  
**Cleanup result:** 16 superseded PRs closed; five PRs remain open at the audit snapshot.

## Consolidated integration

PR #171 is the sole Build378 integration candidate. It contains the combined GUI, restore/security, Android AppFunctions, MCP trust registry, dependency and release-governance changes. Do not merge older overlapping PRs independently.

At the audit snapshot, PR #171 code head `4066cfa650b76d44392479d6474182570252ddc7` was 203 commits ahead of main and 0 behind. Exact-head checks were:
- Android CI #3047 — in progress
- Penpot Read-Only Bridge #223 — in progress
- Process-death recovery #330 — in progress
- Agent Continuity #122 — success
- Release workflow validation #57 — success

Review state at that snapshot: 53 threads, 38 resolved, 15 unresolved (11 current, 4 outdated). All current findings must be dispositioned before merge.

## Closed as superseded

The following PRs were closed with an explanatory comment and evidence that their unique work was ported, superseded, or made redundant:

| PR | Reason |
|---:|---|
| #128 | Tink R8 keep-rule narrowing ported into #171; R8 validation pending. |
| #129 | Older Build357 GUI superseded by Build378 conversation-first Compose GUI. |
| #146 | Direct ancestor of newer vault/OAuth PR #150. |
| #148 | Activity Compose 1.13.0 and AndroidX Core 1.19.1 ported into #171. |
| #149 | Direct ancestor of newer vault/OAuth PR #150. |
| #150 | OAuth transaction logic superseded by stricter PR #163; newer restore baseline in #171. |
| #156 | Older security/updater/vault line superseded by newer Build378 implementation; redundant helper not used. |
| #161 | Stale competing roadmap closed; canonical roadmap/policy/ledger remain authoritative. |
| #165 | Direct ancestor of docs-hygiene PR #168. |
| #166 | Older GUI/security integration superseded by #171's newer restore and vault state machine. |
| #167 | Its head is an ancestor of #171. |
| #169 | AppFunctions runtime, tests and research consolidated into #171. |
| #170 | MCP trust registry and tests consolidated into #171. |
| #172 | GUI crossfade and accurate assistant compatibility copy verified in #171. |
| #173 | Automatic preview release publisher rejected; safer manual signed-tag release path documented in #171. |
| #174 | Focused AppFunctions/search fixes ported into #171. |

Closed PRs were not deleted from history. No branch deletion was performed.

## Remaining open PRs — preserve unique work

| PR | Workstream | Required next step |
|---:|---|---|
| #171 | Build378 integration | Finish exact-head CI, resolve current review findings, verify owner branch-protection gates, then merge and verify mainline APK. |
| #168 | Docs archive and hygiene | Reconcile its documentation/archive changes against the refreshed #171 handoff and agent-state before merging. |
| #163 | OpenRouter OAuth atomic persistence | Port the bounded AtomicFile transaction journal and rollback logic selectively onto the newer #171 SecureKeyVault baseline; do not replace the whole vault file. |
| #159 | Phase 0 implementation plans | Refresh stale plan references; preserve owner-only steps and block branch-protection changes until an always-running integration gate is proven. |
| #151 | Background lifecycle / process-death | Review its unique heartbeat, trigger engine, lifecycle coordinator and process-death workflow; port only validated unique behavior. |

## Important repository hygiene rules

- A PR being closed does not mean its branch ref was deleted. The available GitHub connection supports closing PRs and editing files but does not expose a branch-ref deletion operation. Branch refs are intentionally retained until a maintainer can delete them through GitHub's branch UI after confirming no open PR or dependent work uses them.
- Do not bulk-delete branches by age or naming pattern. Check open PRs, branch ancestry and unique commits first.
- Do not merge #168, #159, #151 or #163 blindly; they are retained because they contain unique work not yet integrated into #171.
- Do not describe Build378 as released, Dropbox-archived or device-accepted until the exact mainline SHA, release assets, hashes and owner-device test are verified.
- Main branch protection remains only partially observable through the connected integration. Required status-check contexts were previously empty in the exposed metadata; owner verification in GitHub settings is still required.

## Delivery status

The latest integrated mainline app remains Build376 at this snapshot. Build378 CI artifacts from older candidate heads are not release artifacts. Dropbox's last verified APK archive remains Build376. The current PR #171 head must pass its own exact-head checks after every new commit.
