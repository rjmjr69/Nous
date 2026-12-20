# NOUS GitHub forensic inventory and cleanup audit — 2026-12-20

**Audited repository:** `rjmjr69/Nous`  
**Default branch:** `main`  
**Exact main SHA observed:** `40a2357c6f42c8086fbd89515502a6fa19c1250c`  
**Repository last pushed at observation:** 2026-12-20T03:28:52Z  
**Audit mode:** read-only for refs; no branch was deleted, force-moved, or rewritten.

## Inventory

| Measure | Observed |
|---|---:|
| Remote branch refs | 351 (four pages: 100 + 100 + 100 + 51) |
| Pull requests inspected | 243 (three pages: 100 + 100 + 43) |
| Open PRs | 36 |
| Closed PRs | 207 |
| Branch names with no matching PR in the inspected PR history, excluding archive refs | 119 |
| Archive-prefixed branches | 2 |
| Distinct branch tips | 350 |
| Exact duplicate-tip groups | 1 |

The one exact duplicate-tip group is:
- `integration/build326-provider-mainline-port`
- `integration/build329-gui-mainline-port`
- Both point to `16d9105d3ed7315c7692ad3534dc5ee9b3bd39d6`.

This is a duplicate pointer, not permission to delete either ref. No delete-ref action is exposed by the connected GitHub toolset.

### Branch namespace by prefix

| Prefix | Count |
|---|---:|
| feature | 144 |
| security | 48 |
| integration | 33 |
| docs | 27 |
| fix | 20 |
| dependabot | 13 |
| deps | 11 |
| ui | 11 |
| chore | 7 |
| test | 7 |
| research | 6 |
| privacy | 3 |
| release | 3 |
| ci | 2 |
| archive | 2 |
| Other single/two-ref namespaces | 14 |

## Active PR and recovery protection

All 36 open PR head refs are protected from cleanup. The most relevant current workstreams were checked against their exact heads:

| PR | Branch head | Current exact-head validation |
|---|---|---|
| #245 | `ca96115eec3a42b7dbb3636796f0eae8f6cb5e69` | Android and process-death in progress; docs and continuity passed |
| #238 | `bd3a0a7124626d408f6da274b3960fb39170c12b` | Android, process-death, docs and continuity passed |
| #230 | `d6f4447277fe909b122c049ecd0437afb94d9c1e` | Android, process-death, docs and continuity passed |
| #246 | `da36d20ab62211c2590f675a839aff577137f881` | Android, process-death, docs and continuity passed |
| #247 | `7ca3862f3f67607ca278ef65d9352e7019591ea5` | Android run cancelled; docs and continuity passed |
| #248 | `b3cc1341b9dc730e093572ec233e782a40b97b30` | Android in progress; docs and continuity passed |
| #244 | `e7ec884ca8463d950c4010b65c27d4e0ef31abdd` | Android, process-death, docs and continuity passed |
| #237 | `bab7a5dbf4a4142ca48c5697fc5eddb03e769025` | No workflow runs returned for this exact SHA |

No candidate is promoted or merged by this inventory.

## Divergence and unique-tree protection

The Build381 recovery/download branches are not interchangeable:
- #238 vs #245: diverged, 62 commits unique to #245's side and 88 unique to #238's side.
- #238 vs #244: diverged, 10 commits unique to #244's side and 88 unique to #238's side.
- #238 vs #237: diverged, 271 commits unique to #237's side and 129 unique to #238's side.
- Relative to main, the inspected heads are ahead: #245 103 commits, #238 129, #244 51, #237 271, and #230 314. These are not safe branch-deletion candidates.

The 14 repeated-name/version families from the prior Build371 audit were re-compared. All 14 pairs remain **diverged**:
- Build338 OAuth research: 4 / 3 commits ahead/behind.
- Build362 docs directive: 60 / 1.
- Build303 integration v2/v3: 60 / 24.
- Build317 integration v1/v2: 13 / 7.
- Build335 GUI/provider port v1/v2: 33 / 26.
- Penpot CIMD v2/v3: 5 / 2.
- Build320 privacy v1/v2: 14 / 9; v2/v3: 16 / 9.
- Build295 release alignment v1/v2: 2 / 2; v2/v3: 12 / 1.
- Build304 session-redaction v1/v2: 11 / 7.
- Build321 clean-main v1/v2: 56 / 10.
- Build334 clean-port v2/v3: 7 / 7.
- CodeRabbit experiments: 1 / 2.

These results confirm that names and suffixes do not establish equivalence. Preserve both sides until semantic diff review confirms that every unique source, test, document, artifact reference and device-evidence record is retained.

## Cleanup decisions

1. **No branch deletion or force update performed.** The connected GitHub actions expose branch search, creation and guarded updates, but no delete-ref operation. The GitHub REST delete-reference endpoint requires repository Contents write permission; see [GitHub delete-reference documentation](https://docs.github.com/en/rest/git/refs#delete-a-reference).
2. **No stale PR was closed merely to reduce counts.** Superseded candidates #195/#200/#201 remain protected until their replacements are integrated and verified as required by the project continuity rules. #238/#245/#244/#237 remain open because their commit graphs diverge and they contain distinct changes.
3. **No orphan branch was classified as dead from age or naming.** The 119 no-PR branches require ancestry, tree and source-value review. Historical feature/security branches may contain unique work not represented in an open PR.
4. **No releases were returned by the GitHub Releases API.** Tag enumeration was not available through the connected API, so tag state is UNVERIFIED—not assumed empty.
5. **No archive branch was created for candidates.** Creating another branch without a delete-ref capability would increase namespace size rather than clean it.

## Required next cleanup pass

1. Obtain a GitHub connection with Contents:write / delete-reference capability, or use the repository UI with owner authorization.
2. Before deleting any branch, prove its head is reachable from main or create and verify an immutable archive ref for its exact SHA; retain source tree, PR, checks, artifacts and device-evidence links.
3. Prioritize zero-ahead merged branches and exact duplicate-tip refs for review; do not delete divergent branches.
4. For the 119 no-PR refs, batch ancestry checks against main, then inspect every ahead branch's unique commit list and tree before deciding to retain, archive or prune.
5. Re-run branch and PR inventories after each cleanup batch and verify every archived SHA remains resolvable.
6. Keep Build380 and all current Build381/Build391 work protected.

## Scope and limitations

The 351-branch inventory and 243-PR history are complete for the returned four branch pages and three PR pages at the observation time. Workflow evidence is exact-head evidence only for the SHAs listed above. This report does not assert that all 351 branch trees were individually diffed against main; the no-PR refs and historical merged/closed refs still require ancestry/tree review. Repository branch-protection settings and tag enumeration were not verified through the available connection.


## Follow-up live inventory — 2026-12-20 07:40 UTC

A fresh paginated GitHub API read was performed after new workstreams were opened.

| Measure | Latest observed |
|---|---:|
| Branch refs | 358 |
| Pull requests inspected | 249 |
| Open PRs | 38 |
| Closed PRs | 211 |
| Distinct branch-tip SHAs | 357 |
| Exact duplicate-tip groups | 1 |
| Branch refs without a matching PR head (excluding archive-prefixed refs) | 120 |

The exact duplicate-tip group remains the two integration branches recorded above. The count of unlinked branch refs increased by one since the previous audit. These are **unlinked**, not automatically stale or safe to delete. No refs were deleted or force-moved; the connected GitHub action set still does not expose delete-reference.

### Current active candidate heads
- #245 Build391 recovery: `9b00e0a33ca08223f02e8bc3e3b74ce0ead88a98` — exact-head Docs/continuity passed; Android and process-death gates in progress. Prior code head `d3eb90e` passed all four gates and produced verified Full/Lite APKs.
- #246 external-agent session identity: `3189a3b1c6a24ccf1911a9a7fa20d29debd76947` — Docs/continuity/process-death passed; Android CI rerun in progress after earlier dependency-resolution failure.
- #247 ADK Kotlin spike: `de4155a5fc19ab61da9eb28298200eeca1ca0ba6` — exact-head Android CI passed; Draft research only.
- #248 Koog spike: `901cb605bffffd3ac8ec8bb3c2085f51ee04600a` — Docs/continuity passed; Android CI in progress after serializer-plugin fix.
- #254 this forensic cleanup record: `0faf419c5332ca3b930ac0d285558f516df3e71b` — Docs/continuity passed.
- #260 OpenRouter free-router quota fix: `0fb5bece7ac59ec89c879bbd6eebe05c4a449846` — Docs/continuity passed; Android CI in progress.
- #230 GUI branch remains `d6f4447277fe909b122c049ecd0437afb94d9c1e`; its prior exact-head CI baseline remains green but no selective integration into #245 is claimed.

No branch deletion, merge, force update or cleanup action is authorized by this inventory. Reconcile commit trees and archive unique work before any owner-side deletion.

