# GitHub branch pruning audit — December 12, 2026

**Repository:** `rjmjr69/Nous`  
**Audited main:** `df31d810cff13178ae3494082b215d747e786321`  
**Branch count:** 255 refs across three complete search pages.  
**Open PRs at audit:** #125, #126, #128, #129, #145, #146.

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

1. Review the 12 duplicate-name families above with compare/PR checks.
2. Close/merge completed PRs only after exact-head CI and review gates.
3. Move genuinely superseded branches into an archive namespace only if a safe rename/move action becomes available; otherwise preserve until delete-ref access is provided.
4. Recount branches and update this audit after each authorized cleanup batch.
