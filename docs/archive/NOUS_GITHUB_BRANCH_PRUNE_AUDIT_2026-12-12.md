# GitHub branch pruning audit — December 12, 2026

**Repository:** `rjmjr69/Nous`  
**Audited main:** `df31d810cff13178ae3494082b215d747e786321`  
**Branch count at Build371 audit time:** 257 refs across three complete search pages. The live inventory is now 258 after creation of the Build373 security follow-up branch.  
**Open PRs at audit:** #125, #126, #128, #129, #145, #146 and this audit PR #147 (seven total). Current open PR count is nine after #148 Build372 and #149 Build373 were opened.

## Findings

The branch namespace is oversized and contains repeated version-suffixed workstream names. A repeated name is only a deletion candidate, not proof that its commit or code is redundant. Preserve unique feature history and recovery points until branch ancestry, PR state and diff equivalence are verified.

### Duplicate-name families requiring ancestry/diff review

| Family | Branches | Proposed disposition |
| --- | --- | --- |
| Build338 Pollinations research | `docs/build338-pollinations-native-oauth-research`, `...-v2` | Compare tree/diff; keep canonical and archive only if identical/merged |
| Build362 docs directive | `docs/build362-documentation-completeness-directive`, `...-v2` | Compare; keep canonical |
| Build303 integration | `integration/build303-mainline-port-v2`, `...-v3` | Compare against merged selective port; retain only unique changes |
| Build317 integration | `integration/build317-mainline-tasks-workcenter-port`, `...-v2` | Compare; preserve best validated port |
| Build335 GUI/provider integration | `integration/build335-gui-provider-clean-port`, `...-v2` | Compare; preserve best validated port |
| Penpot CIMD | `penpot-cimd-v2`, `penpot-cimd-v3` | Compare to hosted bridge work; keep only active deployment path |
| Build320 privacy | `privacy/build320-openrouter-strict-request-policy`, `...-v2`, `...-v3` | Compare; preserve strongest security implementation |
| Build295 release alignment | `release/build295-version-alignment`, `...-v2`, `...-v3` | Compare; check tags/releases before archive |
| Build304 session redaction | `security/build304-workcenter-owner-session-redaction`, `...-v2` | Security history; do not delete until diff/ancestry review |
| Build321 current-main clean | `security/build321-current-main-clean`, `...-v2` | Compare; preserve process-death security coverage |
| Build334 clean port | `security/build334-clean-mainline-port-v2`, `...-v3` | Compare; preserve only validated security port |
| CodeRabbit experiments | `test/coderabbit-integration-check`, `...-2` | Likely obsolete experiment; verify no open PR/unique code before removal |

## Active branches and PRs — not deletion candidates

- PR #125 Build353 Compose BOM experiment — open; size/CI validation and base synchronization required.
- PR #126 Build354 Activity/Core refresh — open draft; exact-head validation required.
- PR #128 Build356 Tink/R8 narrowing — open draft; physical ARM64 acceptance required.
- PR #129 Build357 minimal GUI — open draft; MainActivity selective-port conflict and device acceptance remain.
- PR #145 Build369 process-death trigger completeness — open; emulator retry is in progress.
- PR #146 Build370 fail-closed credential vault — open; exact-head Full/Lite CI is in progress.



## Pairwise comparison results — December 12, 2026

The following comparisons were run against the branch pairs listed above. Every pair is **diverged**; each side has commits not present on the other side. These results rule out deleting either ref based only on the repeated suffix/name. File/change counts are GitHub compare metadata, not a proof of semantic equivalence.

| Family / pair | Ahead | Behind | Changed files | Changes | Result |
| --- | ---: | ---: | ---: | ---: | --- |
| Build338 research → v2 | 4 | 3 | 4 | 107 | Diverged; retain both pending content review |
| Build362 directive → v2 | 60 | 1 | 63 | 3,870 | Diverged; retain both |
| Build303 port v2 → v3 | 60 | 24 | 39 | 1,321 | Diverged; retain both |
| Build317 work-center port → v2 | 13 | 7 | 8 | 79 | Diverged; retain both |
| Build335 GUI/provider port → v2 | 33 | 26 | 26 | 786 | Diverged; retain both |
| Penpot CIMD v2 → v3 | 5 | 2 | 4 | 289 | Diverged; retain both |
| Build320 privacy → v2 | 14 | 9 | 12 | 266 | Diverged; retain both |
| Build320 privacy v2 → v3 | 16 | 9 | 12 | 267 | Diverged; retain both |
| Build295 release → v2 | 2 | 2 | 2 | 16 | Diverged; retain both |
| Build295 release v2 → v3 | 12 | 1 | 12 | 433 | Diverged; retain both |
| Build304 session redaction → v2 | 11 | 7 | 8 | 135 | Diverged; retain both |
| Build321 clean branch → v2 | 56 | 10 | 38 | 1,485 | Diverged; retain both |
| Build334 clean port v2 → v3 | 7 | 7 | 6 | 355 | Diverged; retain both |
| CodeRabbit test → -2 | 1 | 2 | 1 | 11 | Diverged; retain both pending PR/usage review |

**Conclusion:** no branch is yet cleared for deletion. Four merged, unprotected refs are strong cleanup candidates, but tag, device-evidence and external-reference checks remain outstanding. The CodeRabbit experiment pair still has divergent commits and requires workflow-reference and test-value review. The audit recorded seven open PRs; the live repository now has nine.

## Deletion gate

A branch is eligible for deletion only after all are true:
1. No open PR or review thread depends on it.
2. Its unique commits are already merged, superseded by a reviewed canonical branch, or explicitly archived.
3. A commit comparison confirms no unique code/docs/tests remain.
4. The canonical branch and a reproducible source archive are retained.
5. No user/device acceptance evidence exists only on that branch.

## Tooling limitation

The currently connected GitHub actions support branch search, branch creation and guarded ref updates, but do not expose a branch-delete operation. Do not emulate deletion by force-moving a branch to `main`; that destroys the branch's pointer/history and is not an acceptable substitute. Actual branch deletion requires a delete-ref-capable GitHub connection or the repository's GitHub UI.

## Cleanup execution order

1. Pairwise comparison completed for the listed repeated-name families; all comparisons diverged. Perform semantic diff and PR/workflow-reference review before any future pruning.
2. Close/merge completed PRs only after exact-head CI and review gates.
3. Move genuinely superseded branches into an archive namespace only if a safe rename/move action becomes available; otherwise preserve until delete-ref access is provided.
4. Recount branches and update this audit after each authorized cleanup batch.


## Strong merged-branch cleanup candidates — December 12, 2026

A second pass compared every branch in the repeated-name families directly with current `main`. Four refs are now strong candidates for pointer cleanup: each is unprotected, has a closed-and-merged PR, and compares as `ahead_by=0` against main (the branch tip is already contained in main). Their unique commits therefore remain reachable through main even if the branch pointer is later removed.

| Branch | Merged PR | Merged at (UTC) | Commits ahead of main | Commits behind main | Protection | Assessment |
| --- | ---: | --- | ---: | ---: | --- | --- |
| `integration/build303-mainline-port-v3` | #46 | 2026-12-07 04:58:31 | 0 | 388 | Unprotected | Strong cleanup candidate |
| `privacy/build320-openrouter-strict-request-policy-v3` | #72 | 2026-12-11 09:43:07 | 0 | 169 | Unprotected | Strong cleanup candidate |
| `security/build304-workcenter-owner-session-redaction-v2` | #52 | 2026-12-07 05:00:15 | 0 | 378 | Unprotected | Strong cleanup candidate |
| `security/build334-clean-mainline-port-v3` | #97 | 2026-12-11 15:26:39 | 0 | 81 | Unprotected | Strong cleanup candidate |

Before actual deletion, confirm no release tag, device-acceptance record or external automation depends on the ref. No branch was deleted in this audit because the connected GitHub integration has no delete-ref operation. The other reviewed branches still have unique commits ahead of main and must be preserved pending semantic review.
