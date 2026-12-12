# NOUS GitHub Cleanup Report — December 12, 2026

## Scope and verified baseline

- Repository: rjmjr69/Nous
- Current main commit: aad1162e81ec0a36c5eed678a0fb1f1043f0b090
- Current application milestone: Build363
- Android version: 1.10.321 / versionCode 334
- Build364 is documentation-only. It does not change Android source, app version, permissions, signing, provider behavior or release artifacts.
- GitHub branch search returned 252 branches over three pages. The count is a point-in-time observation.

## Open pull requests

All six open PRs are drafts targeting main. Each was created from merge base e51758d823dd6e4f3eed1e112264d8d67f3e3c2d, which is 10 commits behind current main. Their current heads are 2–3 commits ahead and the compare status is diverged.

| PR | Branch | Head | Ahead / behind | CI | Outstanding gate |
|---|---|---|---:|---|---|
| #124 Build352 Lifecycle 2.11.1 | deps/build352-lifecycle-2111-isolated | 7ba16f5d18843c5f333b8b1768a645741f00f96c | +3 / -10 | #48876899763 pass | Physical ARM64 smoke test |
| #125 Build353 Compose BOM 2026.12.00 | deps/build353-compose-bom-2026-12-isolated | 279c711ef4b3e67cf86feef68be2cc3af5f4797e | +3 / -10 | #48877233999 fail | Lite APK 29,914,949 bytes; 554,821 bytes above 29,360,128 limit |
| #126 Build354 Activity Compose/Core KTX | deps/build354-activity-core-stable-refresh | bc786a35f018168374244a38514469d13d5c0c26 | +2 / -10 | #48876090263 pass | Physical ARM64 startup/navigation/back/launcher tests |
| #127 Build355 Ktor 3.6.2 | deps/build355-ktor-362-clean-mainline | 46a2ab4aa470ac013fa61a0fef3b696a219240a4 | +2 / -10 | #48876228217 pass | Physical ARM64 streaming/SSE/TLS/cancellation/offline tests |
| #128 Build356 Tink R8 narrowing | security/build356-tink-r8-narrowing-clean-mainline | 0feae9798be7fd6947f0fe6b80edaa7017aba231 | +2 / -10 | #48876251240 pass | Minified Lite AES-GCM and encrypted-grant persistence/restart |
| #129 Build357 minimal GUI | ui/build357-minimal-gui-clean-mainline | 8ce36495e7839c80a8118a9ecfe743ea84ff8b97 | +2 / -10 | #48876506675 pass | Owner physical phone/ARM64 UI acceptance |

Documentation-only PR #137 was merged as `aad1162e81ec0a36c5eed678a0fb1f1043f0b090`; no feature PR was merged or closed as part of this cleanup checkpoint.

## Integration and branch strategy

1. Treat current main as the only authoritative integration base.
2. Reconcile each open PR independently. Do not wholesale merge old ancestry or stack siblings.
3. Preserve exact behavior while selectively porting only the intended change onto current main.
4. Run Full/Lite unit tests, Compose UI tests, lint, R8, APK size checks and supply-chain evidence on the exact final head.
5. Require physical ARM64 validation for the five device-gated PRs.
6. Keep #125 blocked until the Lite APK is within the existing hard budget; inspect DEX and dependency contribution rather than raising the budget to hide regression.
7. Close only PRs proven to be duplicates or superseded. Record their replacement and retained branch before closure.

## Historical branch classification

The branch namespace contains multiple generations:
- archive/* — immutable rollback/build snapshots; preserve.
- docs/* — documentation, roadmap and handoff work; retain current records and close only superseded drafts after confirming their contents are captured.
- deps/* — isolated dependency experiments; preserve until their measured outcome is recorded.
- security/* — security fixes, proofs and experiments; never delete solely because a newer branch exists. Verify whether tests and production changes were merged.
- feature/* — capability and product work; classify as merged, superseded, active or unique/unmerged by comparing commits and file changes.
- integration/* and migration/* — clean ports and source-tree migration. Preserve the active source-of-truth and evidence until replacement CI passes.
- ui/* and design/* — retain current GUI implementation and prototypes until physical acceptance and owner review.
- research/* and test/* — retain research and reproducibility evidence until it is linked from canonical documentation.

A branch name, age, or apparent ancestry is not sufficient evidence for deletion. Branch refs were not deleted or force-moved. The connected GitHub action set exposes no branch-delete operation. Do not emulate deletion by force-moving a ref.

## Mainline integrations already documented

Build363 includes feature integrations #132, #133, #123, #130, #121, #131 and #122, followed by documentation PR #134 and README/inventory/ledger synchronization PR #135. The app version remains 1.10.321 / code 334. No production signing or distribution occurred.

## Dropbox artifact status

The connected Dropbox account remains usable through the assistant-side integration. This is not the same as an unattended GitHub Actions OAuth uploader. Dropbox's existing build archive was previously verified through Build280 APK artifacts; do not call a current Build363 backup complete until the exact APK/source/diagnostic files are uploaded and independently listed with matching sizes.

## Security and release guardrails

- Do not describe NOUS as hack-proof. Maintain defense-in-depth and evidence mapped to OWASP MASVS.
- Free Only remains the default; paid providers and paid fallbacks require explicit owner authorization.
- Guest/locked sessions cannot access private owner job payloads or owner-authorized tools.
- Consequential actions retain exact-action approval, bounded grants, durable idempotency and independent result verification.
- Do not expand Android permissions, release signing, distribution or production credentials as part of branch cleanup.

## Change record

- Date: 2026-12-12 UTC
- Engineering milestone: Build364 (documentation-only)
- Branch: docs/build364-github-cleanup-20261212
- Base: main at aad1162e81ec0a36c5eed678a0fb1f1043f0b090
- Requester: repository owner
- Author: ChatGPT-assisted repository maintenance
- Rationale: replace stale checkpoint claims with verified current branch/PR/CI/device-gate status and establish a safe cleanup procedure.
- Files: README.md; docs/NOUS_BRANCH_INVENTORY_2026-12-06.md; docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md; docs/NOUS_MASTER_HANDOFF.md; docs/NOUS_BUILD_HISTORY.md; this report.
- Verification: live repository branch search; open-PR search; PR metadata; main-vs-head comparisons; exact-head workflow-run results; Dropbox roadmap/handoff/build-history reads.
- Status: merged to main through PR #137; follow-up correction branch documents the resulting main commit.
- Security impact: documentation only; no executable behavior changed.
- Rollback: revert documentation merge commit `aad1162e81ec0a36c5eed678a0fb1f1043f0b090` after checking dependent documentation; no application code is involved.
