# NOUS GitHub Source-of-Truth Repair — December 6, 2026

## Verified repository state — current correction
Repository: `rjmjr69/Nous`
Default branch: `main`
Observed main head: `7c2ca600cb7b3951b3385cf1702e72367b5884ba`
Authenticated GitHub account: `rjmjr69`
Visibility: Public.

GitHub branch metadata reports `main` as protected. The connected integration cannot read the detailed branch-protection endpoint (403), so required checks, review requirements and bypass settings are not independently confirmed. Do not repeat the older claim below that main is unprotected; that was superseded by the current branch metadata.
The root of `main` still contains `NOUS-v1.10.132-Build178.zip` and does not contain the recovered Android Gradle project tree.
PR #6 (`chore/github-ci-foundation` → `main`) is open, not merged. It contains the recovered `AetherAI/` source tree and workflow source-selection changes. Its latest observed head is `f74ea865c5d1f7a747ea11c5a7452db068d0d4ae`; both GitHub Actions checks on that head passed. CodeRabbit PMD timed out after 180 seconds, so review is incomplete and PR merge state remains blocked.
Build276 run #1071 completed successfully, including Full/Lite tests and APK assembly, Android Lint and diagnostics upload. Debug APKs only; no physical-device acceptance or release signing.
Build277 run #1125 failed because Compose UI assertion APIs were missing from the unit-test classpath. Build277 commit `a8d5f5eaae577b84e699ed9273f30b9b8b75b61b` adds explicit `androidx.compose.ui:ui-test`; run #1129 is pending. Run #1126 on the previous commit was still in progress at last check.
The Dropbox continuity record is `/NOUS/NOUS Project Control Center — Must-Do, Must-Read & Progress Log.paper`. It is the new-chat must-read and ongoing task list; GitHub remains authoritative for source and CI facts.

## Confirmed CI configuration defects

1. The workflow push trigger uses a fixed branch allowlist. Newer Build255–279 branches are not included.
2. The main branch is not protected and has no required checks.
3. The workflow assumes source is extracted into `source/AetherAI`; it cannot directly build a committed project tree.
4. The archive-based source pipeline and patcher chain make it difficult to review the exact app source independently of CI.
5. The legacy main source archive is Build178. The repository README records that main CI run #749 failed on the legacy Compose/JVM method-size limit. That old archive must not be treated as the latest app baseline.

## Changes in this repair branch

- Push CI is configured to match all branches instead of a manually maintained branch list.
- Pull-request validation triggers are added for app source, Gradle configuration, CI and script changes.
- Source selection prefers a committed Gradle project at `AetherAI/` or repository root.
- The ZIP extraction path remains as a clearly labeled compatibility fallback until source recovery is complete.
- All downstream build, test and APK paths use the selected project path.

Branch: `chore/github-ci-foundation`
Draft PR: #6 — Repair CI branch coverage and restore committed-source support.

These changes are not merged and have not yet been validated by a GitHub Actions run. Do not describe this PR as a passing CI repair.

## Required source-tree recovery

1. Retrieve the latest successful Build276 source artifact and identify its exact source commit, workflow run, archive digest, and project layout.
2. Inspect the artifact contents before extracting or committing anything. Confirm that it contains the complete app source, Gradle wrapper/configuration, resources, manifests, tests, and generated-file exclusions.
3. Compare Build276 source with its parent Build272 and every intervening patcher/overlay. Record the exact source delta and provenance.
4. Recover a complete, reviewable Android project tree from the newest verified source artifact—not from the stale Build178 ZIP.
5. Commit the source tree on a dedicated recovery branch. Preserve the old ZIP as a historical artifact; do not silently overwrite or delete it.
6. Build directly from the committed tree. Run unit tests, Android Lint, CodeQL, source/secret checks, and APK metadata/hash verification.
7. Keep the ZIP-based path only until the direct-source workflow is proven reproducible; then deprecate the patcher-only source pipeline in a separate reviewed change.

## GitHub repository settings still requiring owner-side configuration

The available GitHub connection can inspect repository and branch-protection state but does not expose a write action for branch protection. Configure this in GitHub repository Settings after the correct workflow check names are known:

- Protect `main`.
- Require pull requests before merging.
- Require the successful Android CI status check(s) from the direct-source workflow.
- Require branches to be up to date before merging, if the workflow is reliable and does not create excessive churn.
- Block force pushes and branch deletion on `main`.
- Do not require an unknown or unstable check name; first obtain a successful Actions run and copy the exact check name.
- Keep owner bypass limited to the repository owner.

Do not enable a ruleset with guessed check names or merge this draft PR before its workflow is validated.

## Parallel branch policy

- Do not mass-merge branches by build number.
- Do not delete or archive branches until their commit ancestry, unique changes, CI evidence and supersession status are mapped.
- Keep independent feature branches isolated while source recovery and security review proceed.
- Record one authoritative integration candidate and explicit source ancestry for each build.
- Every APK must be traceable to repository, branch, commit, workflow run, source artifact digest, test report and APK SHA-256.
- Debug APK CI success is not physical-device acceptance or release signing.

## Acceptance criteria

- [ ] Complete source tree committed and reviewable.
- [ ] CI builds the committed source tree without extracting Build178 or applying opaque patch archives.
- [ ] A clean workflow run succeeds on the source-recovery branch.
- [ ] Tests, Lint and CodeQL evidence are attached to the same commit.
- [ ] APK SHA-256 and source artifact digest are recorded.
- [ ] Main branch protection and required checks are enabled by the owner.
- [ ] README, universal roadmap, build history and handoffs are reconciled with verified current branches.
- [ ] Build255, Build262, Build236, Build276 and Build278 receive independent source/security review before integration.


## Build276 artifact recovery evidence

- Workflow run: `47597434483` (run #1071); job `145917618260`; completed successfully.
- Source artifact: `15965706904`, downloaded and inspected. The artifact contains an outer ZIP wrapping `NOUS-v1.10.230-Build276.zip`; the inner archive contains a Gradle project rooted at `AetherAI/`.
- The extracted project contains the real `MainActivity.kt`, Gradle wrapper/settings, app module, manifest, resources, actual agent registry/approval manager, route optimizer and test sources. It is suitable as the source-recovery candidate, subject to provenance/diff and generated-file cleanup.
- Diagnostics artifact: `15966370415`.
- Full unit tests: 486 passed, 0 failures, 0 skipped.
- Lite unit tests: 486 passed, 0 failures, 0 skipped.
- CodeQL step completed successfully. Android Lint completed as advisory; findings still need triage.
- Full debug APK: 48,938,153 bytes; SHA-256 `9238e07c40fa2d996aa771c4d1830890bcf48497d9c60f762ead25f426d193c2`.
- Lite debug APK: 26,124,267 bytes; SHA-256 `56d58d34fd20b41e01c135c9493e40689908dba484e1946e8f2b7be91ff16d88`.
- Lite saves 22,813,886 bytes relative to Full.
- Both APKs are debug artifacts. They are not device-accepted or production release-signed.

A local reproduction attempt could not bootstrap Gradle 9.3.1 because this isolated analysis environment could not resolve `services.gradle.org`. This does not invalidate the successful GitHub Actions run; it means the independent local rebuild was not performed.

## Source-level review findings confirmed against Build276 app source

### Adaptive Signal Loom
- Drawer rows use a custom `Surface.clickable` without selected/tab semantics and 11dp vertical padding; the interactive target is below the recommended 48dp minimum.
- The rail and drawer content do not provide vertical scrolling for short windows/split-screen.
- Research and Tasks icons set content descriptions despite adjacent visible text labels.
- The bottom bar and adaptive navigation each hard-code their own tab list.
- The inspector recomputes `messages.lastOrNull { !it.fromUser }` on recomposition without `remember(messages)`.
- New task-inbox strings are hard-coded, including concatenated singular/plural text.
- Existing policy tests cover 900x479, but not the reported 840x479 boundary. No Compose UI tests were found for bottom-bar visibility in rail/drawer modes or IME padding continuity.
- Layout reads window width/height from `LocalConfiguration` and does not observe fold posture through WindowManager.

### Router
- FASTEST and REASONING sort the candidate list but do not hard-filter candidates that lack credentials or image capability. Image support is currently a score penalty, not an eligibility condition.
- MainActivity filters missing-key fallback providers, but always inserts the selected primary route before that filter; a selected primary with no usable key can still enter the optimizer.
- Missing telemetry defaults to one success and zero errors, which gives an unobserved provider a favorable reliability term.
- Reasoning matching uses substring checks such as `pro`.
- Numeric rationale formatting uses the process default locale.
- SMART falls back to the first eligible list item when the selected primary is absent, rather than choosing the lowest-cost eligible route.
- Free-only classification is already fail-closed for several account-billed providers and uses the OpenRouter model catalog for model-level tiering. The remaining review must verify that every OpenRouter endpoint candidate is constrained by live endpoint pricing / `max_price == 0`, not merely a model-level free flag.

### Agent tool registry
- The app source already has a process-local, expiring, single-use approval grant bound to task, step, tool, argument hash, intent, target, destination and provenance. This is stronger than the stale `ci/AgentToolRegistry.kt` mirror.
- The actual registry still catches generic `Exception` without rethrowing `CancellationException`, and returns raw `error.message` to the caller.
- `LOCAL_WRITE` is not included in `requiresApproval` or the default authorization-policy approval-risk set; this needs an explicit least-privilege decision and tests.
- Argument validation has global count/size/finite-number bounds, but lacks per-tool enum/range constraints.
- Owner session is rechecked before dispatch, but the handler must revalidate OS/account permission and current capability state at the actual side-effect boundary.

### Owner task inbox truth claim
The runtime's queue operation schedules only a bounded wake-up; the inbox transitions records to ready-for-owner-review and does not execute a model or tool. This supports the UI wording, but a regression test should assert that enqueue/recovery never invokes a model or handler and that only an explicit owner execution path can do so.

These are source-review findings, not fixes. No Build276 application source was modified in this repair PR.
