# NOUS Project Map

**Updated:** December 6, 2026

## Repository and branch topology

```text
main (documentation + coordination; manual-only health workflow)
  ├── migration/build280-source-tree-ci
  │     └── committed AetherAI/ source; direct Gradle CI; draft PR #7
  ├── feature/build277-adaptive-accessibility-router-security
  │     └── routing, owner-session security and adaptive navigation; CI #1176 passed
  ├── security/build278-route-and-tool-registry-hardening
  │     └── stricter route eligibility and tool registry; patcher test repair in CI
  ├── feature/build277-owner-approval-review-ui
  │     └── owner approval review UI implementation plan; source-based implementation not started
  ├── feature/build281-pollinations-quest-only-image-fallback
  │     └── server-attested Quest-only key policy, live image catalog and fallback
  ├── design/build279-living-interface-prototype
  │     └── Figma Signal Loom tokens, phone chat and Work Center prototypes
  ├── feature/penpot-readonly-plugin
  │     └── least-privilege Penpot read-only plugin; tests passed
  ├── feature/penpot-bridge-diagnostics
  │     └── MCP bridge diagnostics and connection checks; CI #19 passed
  ├── feature/dropbox-build-archive
  │     └── refresh-token uploader research/automation; CI #1022 passed
  └── archive/build178-snapshot-2026-12-06
        └── immutable historical rollback baseline
```

PR #7 is the current source-tree integration review. It remains a draft and is not merged. PR #6 points to the older `chore/github-ci-foundation` branch and is superseded for current source migration; do not merge it.

## Architecture map

| Layer | Responsibility | Key invariants |
|---|---|---|
| Presentation | Compose chat, navigation, Work Center, responsive layouts | Idle and active chat states differ; response-only zoom; accessible touch targets |
| Assistant orchestration | Intent, context, task planning and durable task state | Models propose; app-owned policy decides |
| Provider routing | Gemini, OpenRouter and modular providers | Free Only by default; exact model IDs; modality and quota awareness |
| Tool execution | App-authored schemas and trusted handlers | Active owner session, strict args, scoped grants, approvals |
| Data/workspace | Conversation, memory, research and local state | Encryption, bounded access and provenance |
| Backup/restore | Portable authenticated backup and transactional restore | Integrity checks, owner control, rollback |
| Image capabilities | Image generation vs image input/understanding | Treat as separate capabilities; verify each model from live metadata |
| Diagnostics | Provider attribution, route, model, quota and errors | Honest metadata; redact secrets; show actual model |
| Release pipeline | Source, tests, lint, APKs, source archive, checksums and device validation | CI ≠ device acceptance; signing owner-controlled |

## Source-of-truth policy

- Main is the documentation and coordination branch. Its workflow is manual-only; it has no Android source tree and no root-level `NOUS-*.zip`.
- Build280 is the committed-source migration candidate. The source tree builds directly; baseline run #1178 passed Full/Lite tests, Lint and APK assembly. Post-main-sync runs #1190/#1191 are pending with source-archive generation added.
- PR #7 is a draft integration review. Main was synchronized into the migration branch while preserving its direct-source workflow. Owner review and explicit approval are required before merge.
- Build277 remains the verified feature baseline; CI #1176 passed. Physical Compose/device acceptance remains open.
- Build278 continues independently; its patcher-generated Kotlin import newline defect has been corrected and is being retested.
- Build281 continues independently; it enforces Pollinations Quest-only policy and model-level image eligibility.
- Build279 remains the design/prototype line until owner review authorizes Compose implementation.
- Build178 is archive-only and must not be restored as main's build input.
- Dropbox stores verified build artifacts and continuity copies; GitHub stores code and canonical technical docs.

## Current integrations and provider rules

- OpenRouter: OpenAI-compatible API endpoint; model IDs are catalog IDs, not display aliases.
- Model capabilities must be read from current catalog metadata.
- Quota logic distinguishes account-level exhaustion from upstream provider limits where metadata supports it.
- Free Only rejects unverified paid routes; explicit paid authorization is separate from ordinary tool permission.
- Pollinations image generation requires a valid secret key with `questPollenOnly=true`; paid-enabled keys are blocked before image requests.
- Pollinations image selection reads the live official catalog and admits only healthy models marked `paid_only=false`; the actual model is captured from `x-model-used`.
- Quest-only does not mean zero-cost: image requests consume Quest Pollen. If Quest balance is insufficient, generation fails rather than using paid balance.
- Image response MIME is preserved for supported raster formats; unsupported formats fail clearly.
- Penpot plugin access is read-only and least-privilege; owner-issued MCP credentials stay in memory and are never committed.

## Quality gates

1. Committed-source verifier; reject root ZIP and legacy patcher workflow inputs.
2. Full and Lite unit tests.
3. Full and Lite Android Lint.
4. Full and Lite APK assembly.
5. APK metadata and SHA-256.
6. Committed source archive and SHA-256 manifest.
7. Physical-device install/launch.
8. Provider, image, permission, task and backup acceptance.
9. Dropbox upload and independent verification.
10. Owner review and explicit merge/release approval.
11. Before production release: SBOM/provenance, release signing and keystore recovery/backup review.

## Active documents

- [Current status](../README.md)
- [Universal Assistant roadmap](NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md)
- [Master handoff](NOUS_MASTER_HANDOFF.md)
- [Start here](NOUS_START_HERE.md)
- [Build280 migration record](NOUS_BUILD280_SOURCE_TREE_MIGRATION.md)
- [Build history](NOUS_BUILD_HISTORY.md)
- [Research standards](NOUS_RESEARCH_STANDARDS.md)
- [Branch inventory](NOUS_BRANCH_INVENTORY_2026-12-06.md)
- [Build281 Pollinations implementation](https://github.com/rjmjr69/Nous/blob/feature/build281-pollinations-quest-only-image-fallback/docs/NOUS_BUILD281_POLLINATIONS_QUEST_ONLY_IMAGE_ROUTING_2026-12-06.md)
- [Current status report](NOUS_STATUS_2026-12-06_BUILD281.md)


## December 6 continuation — live branch and evidence map (00:12 ET)

| Branch/PR | Responsibility | Current verified evidence | Next action |
|---|---|---|---|
| `main` | Docs/coordination only | Manual-only health workflow; no Android source or root ZIP | Keep coordination-only |
| `migration/build280-source-tree-ci` / PR #7 | Build280 source migration | PR head `5563f998`, 327 files, draft/open, mergeable=false; #1191 passed on earlier `0a91da05fc` | Resolve mergeability, run exact-head CI, review; no merge without owner |
| `chore/github-ci-foundation` / PR #6 | Older source migration candidate | Open/unmerged, mergeable=false; superseded | Do not merge by default |
| `feature/build277-adaptive-accessibility-router-security` | Routing/security/adaptive layout | CI #1176 passed | Device/instrumented UI and integration review |
| `security/build278-route-and-tool-registry-hardening` | Route/tool security | CI #1193 passed | Continue independent review and source-based integration planning |
| `feature/build281-pollinations-quest-only-image-fallback` | Quest-only image | CI #1195 passed; GitHub APK/source/diagnostics artifacts exist | Physical-device acceptance and Dropbox archive |
| `design/build279-living-interface-prototype` | Figma GUI | Dark idle chat node 16:422; Work Center 16:464 | Active conversation + responsive specs; Compose implementation separate |
| `feature/penpot-readonly-plugin` | Penpot plugin | Test #14 documented passed | Workspace installation/owner acceptance |
| `feature/penpot-bridge-diagnostics` | Penpot bridge | CI #19 documented passed | Live connection acceptance |
| `feature/dropbox-build-archive` | Dropbox uploader | CI #1022 documented passed | Verify actual connector uploads; do not infer |
| `archive/build178-snapshot-2026-12-06` | Historical rollback | Preserved | Immutable |

## Dropbox evidence map
- Root: `/NOUS`.
- Folders: `Builds/APK`, `Builds/Diagnostics`, `Builds/Source`, `Builds/Source-Archives`, `Documentation/Handoffs`, `Documentation/Roadmap`, `Documentation/Build-History`.
- Verified current APK folder includes Build280 run #1178 ZIP (61,926,059 bytes) and prior Build269–271 artifacts.
- Verified current diagnostics folder includes Build280 run #1178 (500,044 bytes).
- Checked listings did not contain Build280 #1191 or Build281 #1195 artifacts. Their GitHub artifacts expire 2027-01-05.
- Dropbox Paper Project Control Center: `/NOUS/NOUS Project Control Center — Must-Do, Must-Read & Progress Log.paper`.

The receiving chat must use `NOUS_HANDOFF_2026-12-06_CONTINUATION.md` as the exact start point. Build178 investigation is closed; do not restart it.


## Engineering continuation update — 00:18 ET

### New agent-security work
- Created isolated branch `security/agent-cancellation-propagation` from Build281 commit `fc24e6a42710eb71e918492b2b613fe09fdb45c0`.
- Found a concrete cancellation-propagation defect in `AgentTaskExecutor`: the result-verifier call caught all `Exception` values, which also swallowed coroutine `CancellationException`. This could report a failed verification instead of a cancelled task when cancellation occurred during verification.
- Fixed the catch order to rethrow `CancellationException` before handling ordinary verifier exceptions; added regression test `cancellationDuringResultVerificationIsReportedAndPropagated`.
- Commits: `c3741d68e66fc0fa8d5bec60bb44a3b06da9e974` (fix), `847ebcce17e2d69b8b5f4cf0142e2e195fbd4c8c` (test). CI is not yet verified; the source workflow's push filter does not include this branch. Do not call this fix CI-passed until a supported test run executes.

### PR #7 source review findings
- Comparing current `main` with `migration/build280-source-tree-ci` reports `diverged`: 81 commits ahead, 22 behind. The merge base is `3cf81bc155aa570d5de3836735cea2fcf8af5e9e`; current main is `99561806a78ac1cab57edef93f23f406db49bf8a`. This explains the current `mergeable=false` state; it is not evidence of a Build178 regression.
- Root `.github/workflows/build.yml` is the intended direct-source workflow: Java 21, Gradle 9.3.1, source verifier, Full/Lite tests, Lint, debug APKs, source archive and diagnostics. It does not select a ZIP or run patchers.
- Review identified a second workflow at `AetherAI/.github/workflows/build.yml`. GitHub does not activate workflows from this nested path, so it is currently inert. It is stale/confusing: Java 17, Gradle setup action v5, `actions: write`, push-to-main trigger, and optional signed release using signing secrets. Decide whether to remove it or clearly document it as inert before final PR approval; do not copy it to the repository root.
- PR #7 latest head remains `5563f998427b998fb23bb196674589c75a3cbc0e`; run #1191 validated earlier head `0a91da05fc`, not the current head. No PR review or review-thread records were returned. Keep draft/unmerged.

### GUI/Compose source inspection
- Build280 source already contains `ColumnScope.ChatTabContent()` extraction and the empty-state `ChatScreenPolicy.shouldShowWelcome(messages.size,busy)` gate; the welcome greeting is already conditional on empty/idle state.
- Existing Compose code has six functional navigation destinations (Chat, Research, Explore, History, Tasks, Tools), a bottom NavigationBar and an adaptive NavigationRail. Figma compact design notes specify four primary items (Talk, Work, Research, Tools) with a 72dp bar and 48dp minimum hit areas. Compose work must preserve access to Explore and History rather than silently dropping destinations.
- Keep response-only text zoom and actual runtime provider/model attribution as explicit acceptance criteria. No Figma node was changed in this continuation.

### Current Dropbox verification remains unchanged
- Dropbox has Build280 #1178 APK and diagnostics plus earlier Build269–271 backups. The checked destination listings did not show Build280 #1191 or Build281 #1195 uploads. Preserve the GitHub artifacts before 2027-01-05 and verify actual Dropbox contents before claiming archive completion.


## 00:22 ET status delta

- Agent cancellation branch now has latest commit `dea185f5feb94cd5551e2ad58c5bc127d00a86cc`. Earlier commits: executor fix `c3741d68`, regression test `847ebcce`, CI branch filter `8233a3bd`, change note `dea185f5`. The branch's root workflow now includes the branch in its push filter, but GitHub returned no workflow run for the latest commit; CI remains pending/unverified.
- Dropbox source-archive folder inspection confirms Build269–271 source backups and older archives, but no Build280 #1191 or Build281 #1195 source archives. The source folder likewise has no #1191/#1195 entries.
- Build279 Compose work remains a design-to-source task, not a completed implementation. Existing code already gates the idle welcome state and has a six-destination nav; the four-primary-item design must preserve Explore/History access.


## 00:26 ET — OpenRouter OAuth and migration security review

- Created isolated branch `security/openrouter-oauth-state-fail-closed` from Build281 source commit `fc24e6a42710eb71e918492b2b613fe09fdb45c0`.
- Found a fail-open edge case in `ProviderAccountLinker.validateOAuthState`: a blank expected state returned true. The normal PKCE start method generates a state token, but a blank/corrupt/legacy pending session could bypass callback state validation.
- Changed validation to reject missing or blank expected/returned state and compare the exact opaque UTF-8 values with `MessageDigest.isEqual`; no trimming/normalization. Added tests for blank expected state and exact opaque comparison.
- Commits: `62decd496b18742598bc6804e07b6c76a4369540` (fix), `b022d6ce8cc240e78cbbbbe293cbf21d3dbdee9c` (tests), `abc977466f25568cc1a564fedef22b297501f822` (change note). CI has not run; do not mark tested/verified.
- Android manifest review: FileProvider and notification/accessibility services are non-exported; MainActivity is exported for launcher/ASSIST/OAuth/share intents. Manifest declares high-impact optional permissions (SMS, phone, contacts, camera, microphone, location, local network) and `REQUEST_INSTALL_PACKAGES`; preserve explicit runtime owner consent and verify each capability's need before release. `largeHeap=true` also deserves measurement against the lightweight/storage/battery requirement; do not remove without profiling.
- Agent registry review shows owner-session checks before execution, guest-session blocking, exact approval grant consumption, live permission/paid-use rechecks before dispatch, and generic handler error redaction. Keep these as security invariants.


## 00:30 ET — downloaded artifact verification completed

- Created canonical evidence report: `docs/NOUS_ARTIFACT_VERIFICATION_2026-12-06.md`.
- Downloaded all six Build280 #1191 / Build281 #1195 GitHub artifact ZIPs and recomputed SHA-256. All six ZIP hashes exactly match GitHub artifact digests.
- Parsed JUnit XML from diagnostics: Build280 Full 1,006 + Lite 503 = 1,509 tests, zero failures/errors/skips; Build281 Full 1,032 + Lite 516 = 1,548 tests, zero failures/errors/skips. Both runs report Full/Lite tests, Lint and APK assembly passed.
- Verified inner APK hashes against each diagnostics `apk-metadata.txt`; all four match. Verified inner source ZIP SHA-256 against the included .sha256 file for both builds.
- Build280 source manifest: Build 277 / 1.10.231, source commit in run manifest `9598810221d55beecf29a34cefcbd7f8a737e599`, PR head at run `0a91da05fc`; it is not validation of today's later PR #7 head.
- Build281 source manifest: Build 281 / 1.10.235, commit `fc24e6a42710eb71e918492b2b613fe09fdb45c0`.
- Extracted Build281 debug APKs for physical-device testing: Full 48,955,468 bytes, SHA-256 `abf9337cee2d1c079bd3ebd68b33000565608cf0b8d48691ffebf9afb7f44b67`; Lite 26,141,582 bytes, SHA-256 `acfb86916adde439c4472e50b3cd54e4426cf281f882b0de1b678f05cb82f85b`.
- Dropbox verification is still pending for these six artifacts: current listings did not show #1191/#1195 in APK, diagnostics or source folders. GitHub artifacts expire 2027-01-05. APKs are debug builds, not production-signed; device acceptance remains outstanding.
