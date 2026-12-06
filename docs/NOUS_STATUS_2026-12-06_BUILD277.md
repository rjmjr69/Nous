# NOUS — Live Status and Handoff
**Date:** 2026-12-06 UTC  
**Repository:** https://github.com/rjmjr69/Nous  
**Default branch:** `main`  
**Integration branch:** `chore/github-ci-foundation`  
**Active feature:** `feature/build277-adaptive-accessibility-router-security`  
**Design:** `design/build279-living-interface-prototype`

## Verified repository state
- GitHub repository and source contents are readable through the connected integration.
- GitHub reports `main` as protected. The connected integration cannot read the branch-protection endpoint, so individual settings such as required checks and bypass policy are not independently verified.
- Draft PR #6 remains open from `chore/github-ci-foundation` to `main`; it is not merged.
- The recovered Android Gradle project is committed under `AetherAI/` on the integration branch and inherited by Build277. Main still points to its prior commit.
- The branch inventory is large. Preserve branches; do not mass-delete or archive without explicit owner approval.

## CI evidence
- Build276 run #1071 completed successfully: Full/Lite unit tests and APK assembly, Android Lint, and diagnostics/test-report upload. Full debug APK: 48,938,153 bytes, SHA-256 `9238e07c40fa2d996aa771c4d1830890bcf48497d9c60f762ead25f426d193c2`; Lite debug APK: 26,124,267 bytes, SHA-256 `56d58d34fd20b41e01c135c9493e40689908dba484e1946e8f2b7be91ff16d88`. Debug only; no device or release acceptance.
- Build277 run #1125 (commit `7e795529`) failed in test compilation: `NousAdaptiveNavigationChromeTest.kt` could not resolve Compose UI test assertions `assertDoesNotExist` and `assertExists`.
- Added explicit `testImplementation("androidx.compose.ui:ui-test")` on Build277 branch in commit `a8d5f5eaae577b84e699ed9273f30b9b8b75b61b`. Run #1129 / ID `47601617116` is queued/pending; this fix is not yet verified.
- Run #1126 / ID `47601232513`, commit `d2428a6e`, was still in progress at last check. Inspect its final result but prioritize run #1129 for the current branch head.
- PR #6 head `f74ea865c5d1f7a747ea11c5a7452db068d0d4ae` has two GitHub Actions checks completed successfully. PR remains open and merge state is blocked. CodeRabbit's PMD scan exceeded its 180-second time budget across many files; review is incomplete and no formal review/inline findings were returned.

## Build277 implementation requiring validation
- `ProviderRouteOptimizer` in `QuantumRouteOptimizer.kt` applies credential, image-capability and free-only eligibility before ranking; uses neutral cold telemetry, whole-token reasoning matching and Locale.US formatting; and scores SMART fallbacks.
- Unresolved correctness question: missing telemetry defaults to `hasApiKey=false` and `isLinkedAccount=false`. Verify route call sites supply real credential state, or change the API so missing telemetry does not incorrectly exclude a configured provider.
- Verify image capability and free-tier eligibility against actual provider/model/endpoint metadata. OpenRouter pricing must be checked per endpoint.
- `AgentToolRegistry` adds cancellation propagation, sanitized errors, owner/capability checks, per-argument allowlists/ranges/length bounds, explicit target requirements, and approval gating for LOCAL_WRITE and higher-risk actions.
- Capability decisions are `GRANTED`, `NEEDS_OWNER_PERMISSION`, and `DENY_INVALID_REQUIREMENT`. Verify missing grants are denied while no-requirement/read-only tools continue to work.

## Next actions
1. Finish Build277 and repair-branch CI inspection; collect test XML, APK artifacts, SHA-256, lint and security results.
2. Fix only evidence-backed failures and rerun.
3. Inspect routing call sites and provider catalog for credential/image/endpoint-price truth.
4. Review Build262 MCP OAuth/PKCE vault, Build255 encrypted owner memory, and Build236 security patcher against recovered app source; keep reviews isolated.
5. Implement GUI audit fixes in a dedicated adaptive-accessibility workstream: 48dp targets, selectable semantics, scrollable navigation, unified tabs, foldable-aware sizing, recomposition optimization, string resources and UI tests.
6. QA Build279 Figma frames and connect accepted design decisions to implementation without blocking CI/security tracks.
7. Update master roadmap, branch matrix, changelog and handoff with verified evidence only.
8. Do not merge PR #6 or feature branches into `main` until source-tree CI and protections are confirmed. Do not create a release-signed APK until release is authorized.

## Owner constraints
- Phone-first; do not ask the owner to perform work GitHub, CI or connected tools can perform.
- Free-first/local-first. Never use paid providers automatically; explicit owner authorization is required.
- Preserve experimental branches and integrate through PRs.
- Distinguish implemented, compiled, unit-tested, CI-verified, device-tested and released.


## Additional cross-branch findings — December 6
- Build277 run #1126 failed in Full and Lite test compilation because `assertDoesNotExist` and `assertExists` were unresolved despite an explicit `ui-test` dependency. Commit `1321f87eadb7c0004f788c765f4156e53e9e7f4b` replaces these extension calls with `onAllNodesWithTag(...).fetchSemanticsNodes()` plus JUnit assertions. Run #1135 / ID `47601933483` is pending. Run #1129 / ID `47601617116` was still running on the earlier dependency-only commit. Latest Build277 CI is not yet green.
- Build278 run #1080 / ID `47599314491` failed after 497 tests with six failures: five routing optimizer tests and one exact LOCAL_WRITE approval test. The assertions show missing credential telemetry causes free providers to be filtered out, image eligibility leaves too few candidates, and the approval test returns NEEDS_APPROVAL after the expected approval path. This is a behavior/contract failure, not a transient dependency issue.
- Build278 CI selected the legacy Build178 ZIP, SHA-256 `30353de350eac987542bbadc7b8a688169e3b3466097e26894fcc7077e097077`, not recovered Build276 source. Build278 must be treated as a legacy patcher/test workstream until ported onto canonical `AetherAI/` source and retested; do not integrate its ZIP build as current app source.
- Build279 Figma review: desktop frame `13:55` is a polished three-column Work Center composition. Phone frame `13:161` has a text-only bottom navigation with a 14dp-high frame; require 48dp minimum hit targets, icons and selected semantics before implementation acceptance. Figma review was read-only.
- New-chat continuity record: Dropbox Paper `/NOUS/NOUS Project Control Center — Must-Do, Must-Read & Progress Log.paper`; read it first in every new NOUS chat and update at meaningful milestones.


## Latest Build277 development — December 6, 2026
- Run #1135 failed at test compilation because two remaining onNodeWithTag calls were left after the Compose assertion cleanup. Commit 665d8572ddd672e30825f16a275f5a267d0608fb replaces those remaining calls with onAllNodesWithTag(...).fetchSemanticsNodes() and JUnit assertions.
- Routing test fixtures were corrected in commit 41b97b2b to provide explicit API-key telemetry for routes intended to be eligible. Production MainActivity already constructs telemetry from actual providerKeys and linkedAccounts; do not weaken fail-closed routing defaults.
- Added model-specific image capability to ProviderRoute and OpenRouter model catalog. OpenRouter image eligibility now uses verified model architecture.input_modalities and fails closed when catalog data is stale or absent. MainActivity attaches model modality to primary and fallback routes. Commits: a7b8b7b1, 674e93a7, 7c422015, 70c24e76.
- Added fresh/stale model modality and per-route eligibility tests in commits 964c2841 and b42feaa5.
- Security fix: AgentToolRegistry.isExecutableForOwner now requires an active owner session before treating an empty capability-requirements list as executable. Added regression test. Commits 1ea2c033 and 3d48aacf.
- Latest Build277 run #1144 / ID 47602442325 on commit b42feaa5 was still in progress at last check. Run #1147 / ID 47602502678 on latest security-test commit 3d48aacf was queued. These changes are not yet CI-verified.
- OpenRouter's official guidance confirms image input support is model-specific and exposed by architecture.input_modalities containing image: https://openrouter.ai/blog/tutorials/send-image-to-llm/.
- PR #6 integration branch CI: run #1137 on commit 1ff5fd10 completed successfully; run #1136 was still in progress. CodeRabbit on the same head was in progress after its earlier PMD timeout. PR #6 remains open and unmerged.
- Dropbox continuity: read /NOUS/NOUS Project Control Center — Must-Do, Must-Read & Progress Log.paper at the start of every new NOUS chat and update it after significant progress.


## GitHub source-of-truth repair update — December 6
- Inspected main .github/workflows/build.yml. It required exactly one root-level NOUS-*.zip, extracted it, and built the extracted AetherAI tree. It did not apply the newer feature branch patchers. Main's only root ZIP is the old Build178 archive (1,779,872 bytes, blob 9066d62e).
- Created archive/build178-snapshot-2026-12-06 from original main commit 7c2ca600cb7b3951b3385cf1702e72367b5884ba. This preserves the Build178 snapshot. The ZIP was deleted from chore/github-ci-foundation after preservation; PR #6 will remove it from main on merge.
- Updated PR #6 workflow to remove all push triggers, retain PR validation and manual workflow_dispatch, require committed AetherAI source, eliminate ZIP selection/extraction fallback, and run Full/Lite unit tests, Android Lint and Full/Lite APK assembly. Latest-head CI is required before merge.
- Recovered Build276 source tree remains in PR #6 as reviewable normal files. Build276 run #1071 passed Full/Lite tests, lint and APK packaging. The direct-source PR workflow must reproduce that result.
- Requested ci/patch_compose_refactor.py was not present in the main, PR #6, or Build277 trees inspected. Do not invent a patch. Build276's successful APK assembly is evidence that the recovered source does not currently exhibit the Build178 Compose method-size failure; direct-source CI is the final check.
- No direct changes to protected main and no merge performed. PR #6 is open for owner review.
