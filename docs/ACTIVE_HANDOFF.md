# Active NOUS Agent Handoff

**Updated:** 2026-12-14 16:36 UTC  
**Authority:** Owner direction is to finish verified work into `main`, continue parallel workstreams, and never report branch-only work as integrated.  
**Source of truth:** GitHub `main`. Dropbox mirror is **not verified current**.  
**Resume rule:** Read `AGENTS.md`, `docs/AGENT_CONTINUITY_PROTOCOL.md`, `docs/INTEGRATION_ACCEPTANCE_POLICY.md`, `docs/GUI_RESEARCH_AND_DIRECTION.md`, `docs/ROADMAP.md`, this handoff and `docs/agent-state.json`; then verify live refs and exact-head checks.

## Mainline checkpoint

- Latest observed main before PR #193: `eef80769a724874aa17d090d006a8c51e9b85cc9`.
- Integrated app: Build378, versionName `1.10.324`, versionCode `378`.
- Build378 integration PR #171 merged at `186d407fd4a24458b1f9cadb58fdb7493cd984c2`.
- Exact merge-SHA Android CI passed in run [49183136360](https://github.com/rjmjr69/Nous/actions/runs/49183136360), and process-death recovery passed in [49183136384](https://github.com/rjmjr69/Nous/actions/runs/49183136384).
- Exact merge-SHA Build378 debug APKs are recorded below. They are not signed production releases or physical-device acceptance.
- Main Android CI on `1c2f4ea8b4971a42bc05365c1d4ffac7952d078b` passed in run [49187546429](https://github.com/rjmjr69/Nous/actions/runs/49187546429), before the dependency maintenance batch. A fresh combined current-mainline build is required after the dependency merges; PR #193's Full/Lite build supplies that validation.
- Mainline docs hygiene and continuity on `eef80769...` passed. Mainline process-death run [49190573768](https://github.com/rjmjr69/Nous/actions/runs/49190573768) was pending at last observation.
- No GitHub Release is published. No Dropbox sync or owner-device acceptance is claimed.

## Dependency maintenance merged

These nine PRs were individually validated on their submitted heads and squash-merged:

| PR | Change | Merge SHA |
|---|---|---|
| #176 | actions/setup-node 7.2.0 | `4845d77f31bc7b9a2312625324ee04b12ef43f88` |
| #177 | org.json 20260814 | `9f09b22e561702637019bef7c05625d005eefc90` |
| #178 | actions/setup-python 7.1.0 | `0fa94c67a69077358e1b8b8ce0896867bab616f0` |
| #179 | actions/checkout 7.0.1 | `bd27cfb01f6059933c2c27a09dc9723678420e50` |
| #180 | actions/download-artifact 8.0.2 | `52083af2c5e34a23064b862b87eb98da621bc10b` |
| #181 | gradle/actions/setup-gradle 6.4.1 | `eef80769a724874aa17d090d006a8c51e9b85cc9` |
| #183 | Guava 33.8.0-android | `de32da4f2668ab154a012d3e7483ac7963e66cce` |
| #184 | OkHttp 5.5.1 | `ff2dcef586bccb40d0de7dace117df1cadf99036` |
| #185 | LiteRT-LM 0.20.1 | `553f31733923c71e8be8c25c79f910dff106fe45` |

PR #182 was superseded by open PR #194 (Gradle wrapper 9.9.4). PR #194's earlier Full/Lite CI passed; process-death was still in progress. The branch now calls the committed `AetherAI/gradlew` from the host script and runs emulator readiness/test inside the emulator action script. Fresh Full/Lite and process-death checks are pending on the updated head; CodeRabbit's Gradle-wrapper and emulator-ordering findings need fresh review. Do not merge until exact-head Full/Lite, process-death and review all pass.

## Active PR #193 — Build378 post-merge correctness

- PR: [#193](https://github.com/rjmjr69/Nous/pull/193)
- Branch: `mainline/build378-postmerge-hardening-current`
- Base: `eef80769a724874aa17d090d006a8c51e9b85cc9`.
- Latest app/test code head before continuity-ledger/handoff refresh: `e16d2f44593e3ba1a798f0c7a0b64c3cb3abcfad` (22 commits ahead of main, 0 behind at that checkpoint).
- Ledger refresh commit: `3203c09a69b39457ee839345b1ae93a8333312d2`; the following handoff refresh is documentation-only. Re-query the live PR head before treating checks as exact-head evidence.
- Scope: persist pending GitHub App Factory token drafts on Settings Save & Exit; bind updater SHA-256 to the accepted response; harden quote-aware HTML comment and active-content parsing; fix Kotlin newline escapes; add regression tests; require `docs/ACTIVE_HANDOFF.md` in the continuity gate.
- The earlier PR #191 head failed Full/Lite compilation because the new helper was not imported and the newline character literal was malformed. Those defects were fixed in #193.
- A later Full/Lite run failed one HTML regression: the `<script-widget>` element was misclassified as raw-text `<script>`. The scanner now parses full custom-element names including hyphens and colons.
- Additional reviewed cases are covered: CSS `<a` text before script removal, CDATA apostrophes and literal tag text, textarea literal markup-like content, and preservation of unsaved provider/linked-account/Factory-token drafts during vault read-back.
- The process-death workflow now performs emulator readiness and test execution inside the emulator action's script, before the action tears down the emulator.
- Fresh exact-head Android CI, process-death, docs hygiene and continuity checks were triggered after these fixes; results were pending at handoff. CodeRabbit must re-review the updated head.
- Do not merge until exact-head Full/Lite, process-death/no-replay, docs hygiene, continuity and fresh review pass.

## Closed or held workstreams — do not treat as merged

| PR | Verified state | Required next step |
|---|---|---|
| #187 background scheduler/lifecycle | Closed unmerged. Later head `1e549269...` failed Android CI; process-death was cancelled and continuity failed. Earlier head `12cf19d8...` passed Android CI but process-death remained in progress. | Preserve branch. After #193, port only unique async WorkManager reconciliation, durable policy generation, trigger persistence and UI confirmation onto latest main; add fresh tests and validate. |
| #151 original lifecycle branch | Closed, superseded; stale. | Do not merge wholesale. |
| #159 Phase 0 plans | Closed unmerged. Five plans still need refresh against current Build378/mainline and owner settings. | Refresh all five plans and stale-reference checks; preserve owner-only settings gates. |
| #163 OpenRouter OAuth atomicity | Closed unmerged; based on superseded vault. | Port bounded AtomicFile OAuth transaction journal, PKCE account validation and read-back/rollback tests onto current vault after #193. |
| #182 Gradle wrapper | Open, held by explicit 9.3.1 guard failure. | Update policy/guard deliberately, then test current main. |
| #191 and #192 post-merge hardening | Closed as superseded by #193. | Retain refs for traceability; do not merge. |

PRs #168 (docs cleanup) and #175 (process-death path coverage) are merged. PR #171 includes Build378 GUI, restore/security, AppFunctions and MCP trust integration. Do not reopen superseded branches or delete branch refs that still contain unique work.

## Build378 exact-mainline debug APK evidence

From exact merge-SHA CI run [49183136360](https://github.com/rjmjr69/Nous/actions/runs/49183136360), source SHA `186d407fd4a24458b1f9cadb58fdb7493cd984c2`, artifact ID `16705501427`:

| Edition | Size | SHA-256 |
|---|---:|---|
| Full | 51,749,938 bytes | `205d32f91f1e48b29f36a400d0f6e815ed2105583bd7e830c5ea380fe1d852e3` |
| Lite | 28,919,948 bytes (27.58 MiB) | `825fcaa138dddc2225ca6e3d2a4de2bb971f8cf9ac51b940585e439cef693b7e` |

Lite is 440,180 bytes below the 28 MiB budget (29,360,128 bytes). Package IDs: Full `com.aetherai.app`, Lite `com.aetherai.app.lite`. Artifact ZIP SHA-256: `e0db576a86b64c703b98cb2a0d0878e65115b9158981396c009e4a51e571ac57`. These are debug/test APKs, not production-signed releases.

## Security and product invariants

- Free-first/local-first; paid APIs/providers require explicit owner approval.
- Owner-only access; connected assistants default off; per-request consent and revocation; generic remote MCP execution remains disabled.
- Credential/restore state fails closed; unreadable data is not an empty store; do not overwrite recoverable credentials.
- Portable backups exclude device-local vault authority. Updates require exact accepted SHA-256 and Android signer checks.
- Lite APK size limit remains 28 MiB; do not raise it to conceal an overage.
- GUI remains conversation-first, adaptive and reduced-motion-aware. CI is not owner-device acceptance.

## Immediate resume order

1. Poll #193 exact-head Full/Lite, process-death, docs hygiene and continuity after the current source/ledger/handoff refresh; inspect logs and fix any root cause.
2. Obtain fresh CodeRabbit review on the current #193 head, resolve actionable findings and merge only after every required check passes.
3. Poll #194 exact-head Full/Lite and process-death after the committed-wrapper and emulator-script fixes; obtain fresh review and merge only when green.
4. Verify resulting main SHA and its own Android CI, process-death, docs and continuity results. Rebuild/re-hash APKs if app source changed.
5. Port unique scheduler/lifecycle behavior from closed #187/#151 onto fresh main and validate independently.
6. Refresh the five #159 Phase 0 plans and port #163 OAuth atomicity as separate focused workstreams.

## Owner gates

- Physical ARM64 owner-device acceptance is pending; test ordinary Q&A, backup restore, AppFunctions, GUI, keyboard/landscape/resizing and accessibility.
- Owner-admin GitHub branch protection/ruleset settings require owner review; integration cannot read the full protection configuration.
- Google Connected Apps/AppFunctions enrollment and Android 16+ support remain separate owner/platform gates.
- Dropbox authorization/archive is not verified current; upload only exact merged-main artifacts and independently verify hashes.


## Gradle/toolchain and credential durability repairs — 2026-12-14 16:36 UTC

- Current main checkpoint: 01e5643a1ad16ba9c427e3dec5a8567e7f749bb8; Build378 / 1.10.324 / versionCode 378 remains integrated. No exact-main integrated Android CI has yet been recorded for this SHA.
- PR #194 branch deps/gradle-wrapper-9-9-4-hardened-bootstrap is at code head b4990b31abb7c02a9c7be7062289cd312f6c399e, 47 commits ahead and zero behind current main. It pins Gradle 9.9.4 with the distribution SHA-256, AGP 9.4.1, Kotlin Compose 2.5.0 and API 37.2; the process-death workflow assembles the Full APK before emulator boot, keeps all emulator interaction inside the action script, removes ADB daemon resets, bounds ADB calls and allocates 4 GB / 4 cores.
- The credential durability finding is fixed: SecureKeyVault now distinguishes a verified ciphertext commit followed only by legacy cleanup failure from an unsuccessful ciphertext commit. MainActivity refreshes/publishes credential snapshots only for the former; it no longer treats same-instance SharedPreferences readback as proof of disk durability after a failed commit. Regression coverage checks the durable-cleanup classification.
- The PR's web parser uses a 1 MB input cap, a context-aware forward scan for CDATA, random marker prefixes, and one-pass marker restoration; it parses complete XML names including underscore and period characters. The old unbounded CDATA regex and repeated placeholder fold are absent.
- Fresh exact-head Full/Lite, process-death, docs, continuity and CodeRabbit checks are required after the latest changes. PR #195, #197 and #198 remain separate active workstreams; see docs/agent-state.json for their heads and next actions. No merge, release, Dropbox archive or owner-device acceptance is claimed.


## Toolchain, metadata parser and credential durability checkpoint — 2026-12-14 16:44 UTC

- PR #194 source checkpoint is 75158bb4299cf44bcec05efd1c3d7198533b1844, 54 commits ahead and zero behind current main 01e5643a1ad16ba9c427e3dec5a8567e7f749bb8. Gradle wrapper and emulator changes remain in this candidate.
- The public metadata parsing path was further hardened: meta-description extraction no longer uses broad unbounded regex matching; a bounded attribute scanner recognizes either attribute order, and search-link parsing is capped. Regression tests cover oversized metadata and alternate attribute order.
- Credential persistence now distinguishes ciphertext commit failure from post-commit legacy cleanup failure; UI verified snapshots advance only after the ciphertext commit and readback are confirmed.
- Exact-head Full/Lite run 49336878300 and process-death run 49336878484 are in progress; docs hygiene 49336878582 and continuity 49336878555 passed. Fresh CodeRabbit review and owner-device validation remain pending.


## CycloneDX build configuration correction — 2026-12-14 16:50 UTC

- The 3.5.1 fallback trial failed Kotlin DSL compilation because that plugin version does not expose failOnUnresolvedDependencies on CyclonedxDirectTask. That strict dependency-completeness guard is part of the 3.6.x direct-task API, so the build has been restored to CycloneDX 3.6.1 while retaining the correct tasks.withType<CyclonedxDirectTask> configuration.
- This is separate from the earlier transient plugin-resolution error on PR #195; main 01e5643a previously passed with CycloneDX 3.6.1. The current code checkpoint is 1c367ff4c8741bd19eddb4e24d5fb0a55b4662a. Fresh exact-head Full/Lite and process-death validation are required.


## Emulator CPU allocation forensic fix — 2026-12-14 16:54 UTC

- The first repaired PR #198 process-death run (49336067242) still failed because the emulator action's own input reported Cores: 2 even though emulator-options contained -cores 4. Android ActivityManager logs showed both NOUS and Android system processes failing startup while CPU pressure was extremely high; this was emulator starvation, not proof of an application replay defect.
- Added the explicit emulator-runner input cores: 4 in all four active repair branches, matching the existing -cores 4 launch option and 4096 MB memory. The prior script-level ADB daemon reset is removed and ADB operations remain bounded.
- Current source checkpoint for PR #194: 252ddd9ffb7b68c591f03e65b80008132aad0b7c; 59 commits ahead and 0 behind current main 01e5643a1ad16ba9c427e3dec5a8567e7f749bb8. Fresh exact-head Full/Lite, emulator process-death/no-replay, docs and continuity checks are required. No process-death pass is claimed yet.


## Credential rollback regression coverage — 2026-12-14 17:04 UTC

- Added a dedicated Robolectric test class that verifies failed provider-key writes restore the previously confirmed encrypted blob and authoritative marker, and failed linked-account writes remove blob/marker keys that were previously absent. The production helper restores the SharedPreferences in-memory map before a failed-write exception is returned.
- The current source checkpoint is 9ad8d465716bcb961c8383101edeb188feef2c1f, 61 commits ahead and 0 behind main 01e5643a1ad16ba9c427e3dec5a8567e7f749bb8. Exact-head Full/Lite and process-death runs must complete after this test addition and emulator CPU-input correction.


## Gradle 9.9.4 / Lite size follow-up — 2026-12-14 21:30 UTC

- Research confirmed Gradle 9.9.4 includes the December security fixes and is recommended by Gradle. Kotlin 2.5.0 fully supports Gradle through 9.8.1 but explicitly permits newer Gradle with possible deprecations/feature gaps; AGP 9.4.1's minimum Gradle is 9.6.0. The exact branch build did execute successfully on 9.9.4, but full compatibility remains conditional on fresh CI.
- Forensic comparison of exact artifacts: mainline Lite APK was 28,936,332 bytes (budget 29,360,128; headroom 423,796); the candidate at `e7767bd` was 31,235,371 bytes (over budget by 1,875,243). The candidate's DEX increased by 2,223,880 bytes; resources increased by 71,633 bytes. The lossless WebP assets were pixel-identical and already optimized, saving 454,873 bytes. This is not an image-optimization regression.
- The candidate's Compose BOM jump to `2026.12.00` pulled Compose UI/runtime/Material3 1.13.1/1.5.0 versus mainline's 1.11.0/1.3.1 and caused a large unisolated dependency delta. Do not claim it is the sole cause without a fresh build comparison. As a targeted size experiment, this branch now reverts only the Compose BOM to `2024.12.01`, retaining Gradle 9.9.4, AGP 9.4.1, KGP 2.5.0 and coroutines 1.11.0. Latest source head before the ledger/handoff commit: `facce7ea4797a43e73399f5d974d360afe3cdce4`.
- Next: trigger exact-head Full/Lite and process-death runs, inspect the new Lite size report, and keep the 28 MiB cap with at least 100 KB headroom. Do not minify debug variants, remove core dependencies, or raise the cap to force green.
