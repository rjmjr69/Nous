# FORENSIC AUDIT REMEDIATION — December 12, 2026

**Authoritative source:** owner-uploaded `NOUS Forensic Code and GitHub Audit.md`, audited main commit `8e55ac3ed4d22be073891e35b7aa8b18297fa292`. Full finding-by-finding disposition is in `docs/NOUS_FORENSIC_AUDIT_REMEDIATION.md`; durable decisions are in `docs/DECISIONS.md`. Do not repeat the forensic investigation without new contrary evidence.

## Root causes that must remain visible
- The vault previously converted Keystore initialization and encrypted credential decryption failures into empty maps/objects. This could make existing secrets appear absent and permit unsafe overwrite. Empty is valid only when no encrypted or legacy record exists.
- CI used ambient Gradle instead of the repository checksum-pinned bootstrap; the custom ZIP extraction lacked path/symlink safety checks.
- Penpot workflow contained a contents:write job that committed generated output directly to main.
- Update installation accepted APKs without a published digest; Android signing continuity alone was the fallback.
- Process-death evidence was not green. Run #187 exposed app startup ANR due synchronous WorkManager reconciliation; Build369 moved reconciliation to a daemon executor. Run #191 was a workflow configuration error (missing required emulator action `script` input; test never ran). The fix is on PR #151; run #192 is the new validation attempt. Do not report pass until its host test actually executes and passes.
- Repository-level token defaults, secret scopes, required checks, stale-review dismissal and admin bypass are settings outside the current GitHub connector's available actions; they remain open until verified in GitHub settings.

## Current remediation checkpoint
- Draft PR #156 `security/audit-remediation-p0` ports fail-closed provider and linked-account reads, preserves encrypted records on read errors, pauses automatic restore after vault read failure, requires SHA-256 before APK installation, uses the checksum-pinned Gradle bootstrap, hardens ZIP extraction, removes Penpot auto-push, adds Dependabot/governance templates, and records all 16 audit findings. Exact-head build CI has not yet been recorded for PR #156; it is not merge-ready.
- PR #151 now contains emulator retry handling and runs the host process-death test in a separate step. Current validation run #192 (ID `49013380587`) is in progress; related Android CI #2773 (ID `49013380464`) is pending. PR #151 is still one commit behind current main and must be reconciled after test evidence.
- PR #155 GUI exact-head CI #2764 (ID `49012023721`) is in progress. PR #154 documentation exact-head CI #2766 (ID `49012064262`) is in progress.
- Main remains unchanged. No feature branch has been merged or deleted as part of this checkpoint.

## Merge and release gates
Never merge on branch labels or PR number. Require current-main ancestry, exact-head Full/Lite tests, lint, R8, APK size checks, relevant security/process-death tests, resolved review threads, final diff review, and mainline CI. APK evidence must bind build label, versionName/versionCode, source SHA, workflow run, artifact ID, SHA-256, signing type and owner-device acceptance. CI does not prove physical ARM64 device acceptance.

---

- Further Build377 GUI refinement on current head 0996ee544d233b1597d80741b334d498ee2df6a6 replaces four always-visible routing chips with one compact dropdown and defaults chat tips off while retaining the existing setting to enable them. Android package identity remains versionCode 377 / versionName 1.10.323. Exact-head CI #2763 (49011991763) is pending; no APK from an earlier/superseded head is valid for delivery.
# CANONICAL DIAGNOSIS & PREVENTION — December 12, 2026

Carry this diagnosis forward; do not repeat the investigation without new contrary evidence.

- Build376 CI passed, but owner acceptance failed: its visible GUI changes were limited to idle welcome/navigation; the active chat header remained unchanged and the owner reported the installed app looked identical.
- Build376 was mislabeled at the Android package level: Gradle still declared versionCode 335 / versionName 1.10.322. Every APK must be checked against its build label, versionName, versionCode, source SHA, CI run, artifact ID, size, SHA-256 and signing type.
- PR-only features are not in the app until merged to main and included in a new exact-main build. A branch's build number or green CI does not ship it.
- Security PRs #146, #149 and #150 are a dependent credential-vault/recovery series with overlapping SecureKeyVault and restore logic. #150 is 89 commits ahead / 2 behind main; unresolved recovery/persistence review findings remain. Do not merge the layers independently or by PR-number order.
- PR #151 is a separate lifecycle/process-death stream (16 ahead / 1 behind); it needs exact-head Android CI, process-death validation and review.
- Build377 PR #155 fixes the active chat header/navigation and package identity, and its More-selection review finding was corrected in follow-up code/tests. Its latest exact-head CI must pass before APK delivery.
- CI does not prove physical ARM64 handset GUI acceptance or hardware-backed Keystore recovery. Record owner/device acceptance separately.
- Merge gate: exact current-main ancestry, resolved review findings, exact-head Full/Lite tests, lint, R8, APK budgets, relevant process-death/security tests, final diff review, then mainline CI. Keep main unchanged until all applicable gates pass.
- APK gate: prove the active chat path changed, verify Android package metadata, download the artifact from the exact passing head, checksum it, and explicitly mark device acceptance pending until owner confirmation. Never call the app hack-proof; state verified controls and residual risks.

Build376 source: 8e55ac3ed4d22be073891e35b7aa8b18297fa292; CI #2742 passed; package metadata 1.10.322 / code 335. Build377 PR #155 base: 8e55ac3ed4d22be073891e35b7aa8b18297fa292. Original CI #2757 was cancelled by same-branch concurrency after follow-up commits; it was not a test failure. Follow-up commits: 2d117aa90a6ad522716d4dcfc9f7449540231967 and 0996ee544d233b1597d80741b334d498ee2df6a6. Fresh exact-head CI run #2758 (49011651614) is running on the corrected head.

---

# CURRENT CHECKPOINT — December 12, 2026 (Build376 GUI merged; Build377 documentation sync)

**Main:** `8e55ac3ed4d22be073891e35b7aa8b18297fa292` — Build376 minimal conversation-first GUI is merged through PR #153.
**Mainline CI:** run #2742 (`49006859064`) completed successfully on this exact main commit. Full/Lite unit tests, Android Lint, APK assembly, source archive, CycloneDX/SBOM supply-chain evidence, diagnostics and artifact uploads succeeded.
**Application version:** still Build365 — Android 1.10.322 / versionCode 335. Build376 is a UI-only change; no app version bump or production release is claimed.
**GUI:** idle welcome is now a quiet NOUS mark, short greeting and existing composer. Four primary destinations are Chat, Tasks, Research and Tools; Explore, History and Work Center are behind More. Settings remains available. All destinations are preserved. Physical ARM64 phone/tablet acceptance remains pending.
**Current Full/Lite APK artifact:** GitHub Actions artifact #16630853316 from run #2742, ZIP SHA-256 `39e4f2706220d637f7403829d5e453ca0ad0bc96a2ebcbd52cfe9c4468c5e702`. Full APK: 51,972,640 bytes, SHA-256 `bbeae144af8a96945055de65abd2e0293d5540b5725347a5c2f0af30d08932e4`. Lite APK: 29,142,650 bytes, SHA-256 `9c3dd071f3d11661d61fe43e4f90bb37747808d5bfce301cf2fc3365ea2d9979`. Both are debug/test builds, not production-signed.
**Open PRs (8):** #128, #129, #146, #148, #149, #150, #151 and #152. #145 was closed as superseded by #151; its branch remains preserved. #125 and #126 are closed with branches retained. #147 and #153 are merged.
**Security gates:** PR #150 Build374 exact-head Android CI #2743 passed, but CodeRabbit requested changes with unresolved credential-recovery/persistence findings; do not merge. PR #151 Build369 current-mainline sync passed Android CI #2741 and process-death test #187, but its latest CodeRabbit review still requests changes and automatic reviews are paused; obtain fresh review and resolve findings before merge. PR #149 Build373 CI #2694 passed, but its follow-up chain remains under review. No security PR is release-ready solely because CI is green.
**GitHub cleanup:** 262 branch refs across feature 125, security 44, integration 22, docs 21, ui 9, deps 8, test 7, unprefixed 5, fix 4, chore 3, privacy 3, release 3, research 3, archive 2, agent 1, design 1 and migration 1. No branch refs deleted. Four merged/unprotected zero-ahead branches remain candidates only after tag, device-evidence and external-reference checks. GitHub connector exposes no delete-ref operation; never simulate deletion by force-moving a branch.
**Dropbox:** existing Build376 archive through exact-head PR CI run #2724 is present at `/NOUS/Builds/APK/NOUS-Build376-Full-Lite-APKs-run2724.zip`, with supply-chain evidence and build diagnostics also present. Newer mainline run #2742 artifacts are on GitHub and the APKs have been extracted for the owner, but run #2742 has not yet been independently archived in Dropbox. Do not call Dropbox current through #2742 until upload and metadata verification complete.
**Owner acceptance needed:** install the Lite APK and inspect the compact phone layout, keyboard-open composer, landscape/tablet navigation rail and drawer; confirm all secondary destinations remain reachable through More. Record observations before another GUI polish pass.

---

# CURRENT CHECKPOINT — December 12, 2026 (Build373 follow-up to Build371 cleanup)

> Verified main: df31d810cff13178ae3494082b215d747e786321. Latest successful main Android CI: run #2674 (48973248439). Latest application build on main: Build365 / Android 1.10.322 / versionCode 335. Build369, Build370, Build371, Build372 and Build373 are separate open PR workstreams; none is represented as merged application code.

- Open PRs: #125 Build353 Compose BOM experiment; #126 Build354 Activity/Core; #128 Build356 Tink/R8; #129 Build357 minimal conversation-first GUI; #145 Build369 process-death trigger completeness; #146 Build370 fail-closed credential vault; #147 Build371 GitHub cleanup; #148 Build372 Activity/Core stable refresh; #149 Build373 credential recovery integrity.
- Latest observed exact-head checks: #145 Android CI #2688 and process-death run #178 are rerunning after cancellation; #146 Android CI #2681 passed but independent review requested changes and identified high-risk recovery gaps; #147 documentation corrections pushed and re-review requested; #148 Android CI #2682 passed and CodeRabbit approved, physical ARM64 acceptance remains; #149 Android CI #2694 is running, independent review pending.
- Current GitHub branch count: 258 (agent 1, archive 2, unprefixed 5, chore 3, deps 8, design 1, docs 20, feature 125, fix 4, integration 22, migration 1, privacy 3, release 3, research 3, security 42, test 7, ui 8). The Build371 pruning audit below captured 257 refs before the Build373 branch was created.
- Four unprotected branches have merged PRs and compare as zero commits ahead of main: integration/build303-mainline-port-v3 (PR #46), privacy/build320-openrouter-strict-request-policy-v3 (PR #72), security/build304-workcenter-owner-session-redaction-v2 (PR #52), and security/build334-clean-mainline-port-v3 (PR #97). They remain strong cleanup candidates pending tag/device/external-reference checks; no delete action is exposed.
- No branch refs were deleted or force-moved. The connected GitHub integration exposes no branch-delete action. Preserve the Build178 snapshot, pre-integration main archive, active PR branches, and all unique feature/security history.
- Mainline Build365 run #2674 passed Full/Lite tests, lint, R8, APK assembly, size budgets and CycloneDX SBOM generation. Build372 and Build373 are not yet accepted application releases.
- Dropbox's latest verified Full/Lite APK archive remains Build280 run1178. Build365 GitHub artifacts are not yet verified in Dropbox; do not mark the backup current until uploaded and independently checked.
- Cleanup rule: do not delete a branch solely because its name has a -v2/-v3 suffix. Require PR/review/workflow reference checks, semantic diff review, unique-commit disposition, device/test evidence review and a recoverable source archive.

---

## Historical inventory checkpoints

## HISTORICAL CHECKPOINT — December 11, 2026

> **Build363 integration checkpoint.** Seven validated feature PRs have been merged into main. Feature integration head: `6a141677bc83dc10b810ab6c2d8fe91e23384bdf`. Documentation-only PR #134 then merged as `a4cdaf5c66979e3bad7f026a2ef003c6d7f52d42`; documentation-only PR #135 synchronized the README, branch inventory and Build363 ledger as `60a8ce3515db38eace5230c4ce39b2320cd0b557`. The Android app remains version 1.10.321 / versionCode 334; Build363 is an engineering/documentation milestone, not an APK version bump.

## Verified integration

- PR #132 Build360 process-death recovery proof — squash merge `47421ada5f613ebb5c80354211fd6ea16f4e8c77`; exact-head Android CI #48877454869 and dedicated process-death run #48877454855 passed.
- PR #133 Build361 owner-session gate before private background-job decryption — `24b130480cec22e2844c82e4dbb57d06ea67b0cc`; exact-head CI #48878055542 passed.
- PR #123 Build351 explicit owner-request priority — `371a5be33c637becdbd62de6c1ad4d8211ffe4bd`; exact-head CI #48875569481 passed.
- PR #130 Build358 fail-closed invalid OpenRouter spend state — `a2cd5ba503ee9acf79af8af53791bd0f332624c5`; exact-head CI #48876643958 passed.
- PR #121 Build349 compact-height owner-review priority — `1812803705aa451dc58ce9a449e490bbb1b5f6fe`; exact-head CI #48875296602 passed.
- PR #131 Build359 AppFunctions/KSP compile and toolchain proof — `9d86f6ab7dff7149fc07b2f463762315360b1780`; exact-head CI #48877051146 passed.
- PR #122 Build350 fail-closed AppFunctions exposure policy — `6a141677bc83dc10b810ab6c2d8fe91e23384bdf`; exact-head CI #48877674273 passed.
- PR #134 Build362 permanent documentation completeness directive and security research — `a4cdaf5c66979e3bad7f026a2ef003c6d7f52d42`; documentation-only.

## Remaining active gates

| PR | Work | Latest evidence | Remaining acceptance |
|---|---|---|---|
| #129 / Build357 | Minimal conversation-first GUI | Exact-head CI #48876506675 passed | Owner phone/ARM64 UI acceptance |
| #124 / Build352 | Lifecycle 2.11.1 | Exact-head CI #48876899763 passed | Physical ARM64 smoke tests |
| #126 / Build354 | Activity Compose 1.13.0 + Core KTX 1.19.1 | Exact-head CI #48876090263 passed | Physical ARM64 startup/navigation/back/launcher tests |
| #127 / Build355 | Ktor 3.6.2 | Exact-head CI #48876228217 passed | ARM64 streaming, SSE, TLS, cancellation and offline tests |
| #128 / Build356 | Tink R8 keep-rule narrowing | Exact-head CI #48876251240 passed | Minified Lite AES-GCM and encrypted-grant persistence/restart test |
| #125 / Build353 | Compose BOM 2026.12.00 | Exact-head CI #48877233999 failed | Diagnose APK metadata/size failure; no merge |
| #117 / Build345 | Combined Compose/AndroidX update | Lite APK 29,947,729 bytes vs 29,360,128-byte budget | Superseded by isolated experiments; do not merge |

Older PRs #102/#112 (process-death), #115 (Tink), #118 (Ktor), and #120 (GUI) are superseded by current-main replacements or merged proof. Do not merge stale stacks independently.

## Security and product constraints

- Free Only remains the default. Paid providers, models, APIs and fallbacks require explicit owner approval.
- Guest/locked sessions cannot read private owner job payloads or invoke owner-authorized tools.
- AppFunctions policy exposes only explicitly allowlisted, executable, free, read-only tools; AgentToolRegistry remains the execution authority.
- Consequential actions retain exact-action owner approval, bounded capability grants, durable idempotency and independent result verification. Ambiguous outcomes remain owner-review-only; never auto-replay.
- GUI remains minimal, conversation-first and adaptive to available app-window width and height. Keep specialist destinations behind More and reveal details contextually.
- No production signing, distribution, paid-provider activation, permission expansion or approval bypass occurred. No new APK was produced by these merges.
- No software is claimed to be “hack-proof”; use defense-in-depth and MASVS-mapped evidence.

## Documentation and rollback

Build362 established the permanent documentation directive. Every code/configuration/dependency/UI/security/workflow/agent-policy change must record UTC timestamp, build, branch, commit SHA, requester/author, rationale, affected files, verification evidence, status, security implications and rollback. Synchronize README, roadmap, project map/branch inventory, build history and handoff. Roll back an individual change by reverting its corresponding squash commit after confirming no later dependency relies on it; never reset or overwrite main.


## Main and backup
- Main: Build320, dc98a7a182404c6881b7bb6b65135041c8b17fd0.
- Backup: archive/main-pre-integration-2026-12-11, 3a0ebf814a9b633072a39132e47e5adbdfaa4eda.
- Merged: PR #69 Build318; PR #85 Builds319–320.

## Current cumulative integration PRs
| PR | Build | Feature | Current status |
|---|---:|---|---|
| #74 | 321 | Android process-death no-replay proof | Android PR #2407 passed; host push #79 and host PR #80 in progress |
| #89 | 322–326 | Compact Tasks, adaptive/accessibility Work Center, OpenRouter cache-aware routing, Pollinations secret redaction | Callback integration fix committed; exact-head CI #2414 in progress |
| #80 | 327 | Work Center configuration regression tests | #2328/#2329 passed; stacked GUI source |
| #81 | 328 | Journal corruption fail-closed | #2332/#2333 passed; stacked on #74 |
| #82 | 329 | Compact-height owner-review priority | Code head #2355/#2356 passed; docs #2370 passed |
| #83 | 330 | Penpot manifest pin consistency | #2358/#2359 and refresh #2378 passed |
| #84 | 331 | Authenticated backup manifest identity | #2375/#2376 passed |
| #87 | Docs | December 11 handoff and branch inventory | Docs-only PR; exact-head CI #2412 in progress, may be superseded by latest docs commits |

## Included source branches
- #70 and #72 → merged PR #85 (Build319/320).
- #75 and #77 (which includes #76) plus #78 and #79 → cumulative PR #89 (Build322–326).
- #80 Build327 and #82 Build329 are the GUI chain.
- #74 Build321 → #81 Build328 process-death/journal-integrity chain.
- #83 → #84 Penpot/backup chain.
- PR #86 provider-only integration CI #2409 passed; its changes are included in PR #89.
- PR #88 was closed and replaced by PR #89 to ensure a main-targeted CI run.

## Superseded PRs closed
#55, #57, #58, #66, #68: integrated in PR #69.
#56: stale docs snapshot.
#70, #72: integrated in PR #85.

## Merge order
Mainline Build320 → Build321 → Builds322–326 → Build327 → Build328 → Build329 → Builds330–331.
Keep Build321 host proof as an independent security gate before claiming crash recovery. Use merge commits to preserve stacked branch ancestry.


