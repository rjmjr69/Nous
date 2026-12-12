# CURRENT CHECKPOINT — December 12, 2026 (Build376 merged; Build374/Build369 validation)

> Verified main: `8e55ac3ed4d22be073891e35b7aa8b18297fa292`. Latest successful main Android CI remains #2674; main CI #2742 is running. Latest app version remains Build365 / Android 1.10.322 / versionCode 335; Build376 is UI-only and does not increment the version.

- **Open PRs (9):** #128 Build356 Tink/R8; #129 Build357 minimal GUI; #145 Build369 original process-death filter; #146 Build370 fail-closed vault; #148 Build372 Activity/Core; #149 Build373 credential recovery; #150 Build374 recovery atomicity; #151 Build369 current-main synchronization; #152 Build375 documentation refresh.
- **Closed as superseded:** #125 Build353's 2025.06.01 Compose BOM experiment is obsolete relative to stable BOM 2026.12.00; #126 Build354's Core KTX declaration is superseded by #148's Core 1.19.1 artifact. Both branches are preserved.
- **Merged:** #147 Build371 repository cleanup (`8175f20c092e2967199da545df99a7dbee99cccc`) and #153 Build376 minimal conversation-first GUI (`8e55ac3ed4d22be073891e35b7aa8b18297fa292`).
- **PR #152 / Build375:** exact-head documentation CI #2740 passed and CodeRabbit approved; final merge remains pending.
- **PR #150 / Build374:** current head `44f3ba464c65f02dd605efc388dbd3aa01478fb6`; Full/Lite CI #2743 running and fresh review requested. Atomic OpenRouter OAuth credential pair, fail-closed incomplete-rollback publication, and OAuth validation tests added.
- **PR #151 / Build369 mainline sync:** current head `0d451bf4abdb5133c67cbc057a22322d9512a97a`; Android CI #2741 and process-death run #187 are running. Scheduler reconciliation is serialized off-main.
- **PR #148 / Build372:** exact-head CI #2682 passed and CodeRabbit approved; current-main reconciliation and physical ARM64 lifecycle acceptance remain.
- **PR #149 / Build373:** exact-head CI #2694 passed; follow-up security work continues in Build374. **PR #146 / Build370:** CI #2681 passed; later reviews identified recovery-integrity gaps.
- **Live branch count: 262 refs** (agent 1, archive 2, unprefixed 5, chore 3, deps 8, design 1, docs 21, feature 125, fix 4, integration 22, migration 1, privacy 3, release 3, research 3, security 44, test 7, ui 9).
- Four merged, unprotected zero-ahead refs remain cleanup candidates pending tag, device-evidence and external-reference checks. No refs deleted or force-moved.
- Dropbox backup is current through Build376 run #2724. The Full/Lite APK ZIP, source archive, CycloneDX/SHA256 supply-chain evidence and diagnostics archive are uploaded and size-verified: APKs at /NOUS/Builds/APK/NOUS-Build376-Full-Lite-APKs-run2724.zip; source at /NOUS/Builds/Source-Archives/NOUS-Build376-source-archive-run2724.zip; evidence and diagnostics at /NOUS/Builds/Diagnostics/NOUS-Build376-supply-chain-evidence-run2724.zip and NOUS-Build376-build-diagnostics-run2724.zip. All are debug/test artifacts, not release-signed.
- **No production release claim:** latest app version remains Build365. Main CI #2742 is pending; Build376 UI merge does not create a new version.

## Cleanup safety

No branch refs were deleted or force-moved. Preserve Build178 snapshot, pre-integration main archive, active PR branches and unique feature/security history. Branch deletion requires review/automation/tag/device/external-reference checks, disposition of unique commits, a recoverable source archive and a fresh head check. Current GitHub connector has no branch-delete operation.
