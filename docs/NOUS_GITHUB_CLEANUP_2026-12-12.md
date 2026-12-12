# CURRENT CHECKPOINT — December 12, 2026 (Build364 clean-port sync)

**Main:** `e42fa507a889a438902f1f105ff852694cd16be8`  
**Application milestone:** Build363; Android 1.10.321 / versionCode 334.  
**Build364:** documentation and branch reconciliation; no app version bump or APK generated.

## Verified GitHub state
- 248 branches across three paginated searches. Prefix counts: feature 125, security 38, integration 22, docs 17, ui 8, deps 7, test 6, unprefixed 5, fix 4, privacy 3, release 3, research 3, archive 2, chore 2, agent 1, design 1, migration 1.
- Documentation-only PRs #137 and #138 merged. No feature PR merged.
- Six open feature PRs #124–#129 were selectively rebuilt on current main; all are 0 commits behind. #124/#125 are 3 ahead; #126–#129 are 2 ahead.
- Current exact-head CI and process-death workflows are running: #124 48929523582/48929523420; #125 48929571063/48929571081; #126 48929460009/48929459995; #127 48929441536/48929441625; #128 48929477840/48929477877; #129 48929612416/48929612466.
- Previous CI results on old heads are no longer current. #125's previous Lite size failure was 554,821 bytes over the cap; the new run must remeasure.
- Physical device validation remains for Lifecycle, Activity/Core, Ktor, Tink and the minimal GUI.
- No branch refs were deleted or force-moved. Historical, archive and unique feature branches remain preserved.

## Current clean-port heads
- #124: `dac4868cbe23035b8a76dc0bf1fc519f7fdae905`
- #125: `de0a0018192c73ae07693835d06d573857df2305`
- #126: `c264d0da826bfbad40a3cde354c4a1528c9549d3`
- #127: `fd17244e4ff95ff6f8cb621ee7b7e3b2fa6d845c`
- #128: `6de1620cb36e052e8ad5b2194150fd48d762c0e2`
- #129: `ddfca387ef30d9e8dab8a0feb18fd72f8d3a0fdf`

## Dropbox artifact state
Latest verified APK archive in `/NOUS/Builds/APK` is Build280 Full/Lite run1178. No Build363/364 APK backup is claimed. Connected Dropbox uploads are assistant-side; no unattended GitHub Actions uploader has been verified.

---

# NOUS GitHub Cleanup Report — December 12, 2026

## Scope and verified baseline

- Repository: rjmjr69/Nous
- Current main commit: aad1162e81ec0a36c5eed678a0fb1f1043f0b090
- Current application milestone: Build363
- Android version: 1.10.321 / versionCode 334
- Build364 is documentation-only. It does not change Android source, app version, permissions, signing, provider behavior or release artifacts.
- GitHub branch search returned 248 branches over three pages. The count is a point-in-time observation.

## Open pull requests

All six open feature PRs are drafts targeting main and have been selectively rebuilt from current main `e42fa507a889a438902f1f105ff852694cd16be8`. Each is 0 commits behind. Their exact current heads and run IDs are recorded in the latest checkpoint at the top of this document. Previous old-head CI results are historical and not current.

| PR | Branch | Current head | Ahead / behind | Current CI |
|---|---|---|---:|---|
| #124 Lifecycle | deps/build352-lifecycle-2111-isolated | dac4868cbe23035b8a76dc0bf1fc519f7fdae905 | +3 / 0 | #48929523582 / #48929523420 running |
| #125 Compose BOM | deps/build353-compose-bom-2026-12-isolated | de0a0018192c73ae07693835d06d573857df2305 | +3 / 0 | #48929571063 / #48929571081 running |
| #126 Activity/Core | deps/build354-activity-core-stable-refresh | c264d0da826bfbad40a3cde354c4a1528c9549d3 | +2 / 0 | #48929460009 / #48929459995 running |
| #127 Ktor | deps/build355-ktor-362-clean-mainline | fd17244e4ff95ff6f8cb621ee7b7e3b2fa6d845c | +2 / 0 | #48929441536 / #48929441625 running |
| #128 Tink R8 | security/build356-tink-r8-narrowing-clean-mainline | 6de1620cb36e052e8ad5b2194150fd48d762c0e2 | +2 / 0 | #48929477840 / #48929477877 running |
| #129 Minimal GUI | ui/build357-minimal-gui-clean-mainline | ddfca387ef30d9e8dab8a0feb18fd72f8d3a0fdf | +2 / 0 | #48929612416 / #48929612466 running |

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
