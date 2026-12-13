# NOUS — Canonical Engineering Status

**Snapshot:** December 6, 2026  
**Repository:** https://github.com/rjmjr69/Nous  
**Purpose:** Single current snapshot. Historical status files remain useful as chronology but must not override this document.

## Executive status

NOUS has a verified integrated Android debug candidate at Build285. Source migration PR #7 has passed its latest recorded head CI but remains draft and unmerged. Penpot read-only bridge PR #8 has passed plugin CI but still needs real workspace/browser/device acceptance. Dropbox's connected integration is working, but latest candidate artifacts have not yet been archived. No production-signed release or physical-device acceptance is claimed.

## Verified build candidate

| Item | Evidence |
|---|---|
| Build | 285 |
| Version | 1.10.251 / versionCode 285 |
| Branch | feature/build285-integrated-navigation-model-manager |
| Commit | cb3e5e91cf02b35d91bea0a067af2f13474baa7f |
| CI | [Run #1248](https://github.com/rjmjr69/Nous/actions/runs/47616896054) |
| Tests | Full 525 + Lite 525 = 1,050; zero failures/errors/skips |
| Other checks | Android Lint and Full/Lite debug APK assembly passed |
| Release state | Debug APK only; no physical-device acceptance; no production signing |

Build285 integrates Build282 Signal Loom compact navigation, Build283 model catalog/capability intelligence, and Build284 Model Manager capability cards. Explore and History remain reachable through More and adaptive navigation.

## Pull requests and integration controls

### PR #7 — source migration

- URL: https://github.com/rjmjr69/Nous/pull/7
- Branch: migration/build280-source-tree-ci
- Current head: 6ac6bcd5aff428684a83d7c9c2db93f93b719474
- Latest-head CI: [run #1271](https://github.com/rjmjr69/Nous/actions/runs/47618922772), completed successfully.
- State: draft, open, unmerged; mergeable at last inspection.
- Remaining: fresh CodeRabbit review against exact current head, review all findings and complete diff, owner approval, then post-merge main validation.

### PR #8 — Penpot read-only bridge

- URL: https://github.com/rjmjr69/Nous/pull/8
- Branch: feature/penpot-readonly-bridge-clean
- Head: 9a3072622d90a4f2804995fd5a96c8975cd4641a
- State: draft, open, unmerged.
- Workflow #35 passed. Plugin permissions are limited to user:read, content:read, library:read.
- Remaining: browser CORS validation, owner workspace install, phone connection test and least-privilege key handling. GitHub Pages is disabled; raw GitHub manifest is the current installation route.

No PR is to be merged automatically. Do not revive superseded PR #6 or the historically divergent feature/penpot-readonly-plugin branch as an integration candidate.

## Workstream map

| Workstream | Current baseline | Next acceptance |
|---|---|---|
| Source migration | PR #7 latest CI green | Fresh review + owner merge approval |
| OpenRouter | Build283/285 catalog and model capability work | Live-key free/paid/429/budget and exact route attribution tests |
| Agent execution | Durable jobs, checkpoints, provenance, scoped approval grants and bounded executor | Exact-action owner review UI and device flow |
| GUI | Build282 Compose navigation + Build285 integration | Active chat, Work Center and adaptive device acceptance |
| Image generation | Build281 Quest-only policy and live catalog | Actual image bytes, decode/display; Quest exhaustion never spends paid balance |
| Penpot | PR #8 plugin CI green | Browser and phone connection acceptance |
| Dropbox | Connected integration recovered; Build269 archived | Archive Build284/285 and verify file names/sizes |
| Release | Debug artifacts | Device acceptance, keystore decision and owner-authorized signing |

## Deep research notes

### OpenRouter

- OpenRouter publishes current free-model inventory and limits. Free variants ending in :free are documented at 20 requests/minute and 50 requests/day for accounts below the qualifying credit threshold; after at least $10 purchased, the documented daily allowance rises to 1,000. Failed attempts count toward the daily cap. These are platform defaults, not an entitlement value to hard-code; NOUS should consume authoritative live account/model metadata and report the actual resolved provider/model. Sources: https://openrouter.ai/collections/free-models and https://openrouter.ai/pricing.
- The openrouter/free alias dynamically chooses an eligible free model. If adopted, UI/diagnostics must record the actual returned model/provider rather than showing only the alias. Use only when Free Only policy and requested modalities/tool support can be verified.
- OpenRouter pricing currently lists the Free plan with no platform fee, free model access and no budget/spend-control features; Standard pay-as-you-go lists a 5.5% platform fee on credit purchases. Do not infer a model's cost from plan tier; use model pricing and account budget/remaining balance at dispatch.

### Android and mobile security

- Android security guidance recommends minimizing access to user data, validating all inputs, avoiding sensitive logging, keeping credentials in secure storage, and disabling WebView JavaScript unless required. It warns that addJavascriptInterface can expose native methods to untrusted frames. Source: https://developer.android.com/privacy-and-security/security-tips.
- For required WebView/native communication, use HTTPS, narrow origin allowlists and message validation; avoid wildcard origins and expose only the minimum methods. Source: https://developer.android.com/develop/ui/views/layout/webapps/native-api-access-jsbridge.
- OWASP MASVS provides a control map for storage, cryptography, authentication, network, platform interaction, code, resilience and privacy. It is a verification framework, not a certification claim. Sources: https://mas.owasp.org/MASVS/03-Using_the_MASVS/ and https://mas.owasp.org/MASVS/08-MASVS-NETWORK/.

## Product invariants — non-negotiable

1. Free-first/local-first; no automatic paid provider, model, image balance or subscription action.
2. Explicit owner authorization is required before paid API usage; a model's suggestion is not consent.
3. Model output is untrusted. App-owned policy validates tool name, schema, arguments, exact target/destination, provenance, risk, owner session, capability grants, expiry and result verification.
4. Queueing a task, app resume, notification wakeup or background scheduling does not authorize model invocation or tool execution.
5. Consequential actions require visible exact-action review and single-use short-lived authorization bound to task/step/arguments/session.
6. Secrets are encrypted and redacted from logs, diagnostics, crash reports and exported artifacts.
7. Keep the app lightweight; prefer local capabilities and bounded caching/retries; avoid unnecessary polling and background work.
8. Distinguish implemented, compiled, tested, CI-verified, artifact-verified, device-tested and released.

## Build286 — next feature increment

**Branch target:** feature/build286-owner-approval-review-center, starting from Build285 commit cb3e5e91cf02b35d91bea0a067af2f13474baa7f.

Objective: make the existing owner-bound approval machinery understandable and safe in the GUI. This increment must not widen tool permissions or enable new external side effects.

Acceptance: display exact action/tool, target, destination, risk, cost and provenance; clearly identify paid use; deny if owner session or budget evidence is absent; distinguish approve/deny/cancel/expired; bind a single-use grant to exact action arguments and session; ensure task queue/background wake never executes; add deterministic policy/UI tests for guest, expired, revoked, unknown provenance, missing destination, changed arguments and unauthorized paid actions.

## Immediate next actions

1. Build and validate Build286 on a separate branch from Build285.
2. Continue OpenRouter integration tests independently, especially free-only route eligibility, resolved-model attribution and spend guard behavior.
3. Continue active-chat/Work Center GUI development independently.
4. Re-run current-head PR #7 review and resolve only verified findings.
5. Complete image generation, Penpot and Dropbox acceptance as separate tasks.
6. Archive Build284/285 artifact ZIPs to Dropbox and verify each uploaded object.
7. Do not sign or publish a production release until the owner authorizes the keystore and device acceptance is complete.

## Evidence links

- Build285 CI: https://github.com/rjmjr69/Nous/actions/runs/47616896054
- PR #7: https://github.com/rjmjr69/Nous/pull/7
- PR #7 run #1271: https://github.com/rjmjr69/Nous/actions/runs/47618922772
- PR #8: https://github.com/rjmjr69/Nous/pull/8
- Penpot workflow #35: https://github.com/rjmjr69/Nous/actions/runs/47618281505


## New integration finding — Build285 and PR #7 are divergent

A direct GitHub compare found that Build285 and the source-migration PR #7 branch share merge base 6e0ad68f2647e3b845000881bbd83a118b26b7c6 but are diverged: Build285 is 42 commits ahead, while PR #7 is 164 commits ahead. This is not a safe blind-merge relationship.

The migration branch contains later security/reliability corrections that were not present in Build285's source baseline, including process-wide job-store locking, checkpoint size retention, bounded result verification, OAuth callback compare-and-set, paid OpenRouter budget preflight, persistent monthly usage totals, stricter model pricing classification, cookie-free DNS-pinned public research and hardened backup restore.

Build286 now selectively ports those corrections while retaining Build285 Signal Loom navigation, multimodal model metadata, Model Manager capability cards and image-generation work. See docs/NOUS_BUILD286_SECURITY_RECONCILIATION.md on the Build286 branch for the file/test inventory.

Build286 CI run #1300 was still running against source commit 73b788c69343359da85fccad03e8f21bbdb1f327 at the last check. Do not report a pass until a successful run validates the final source head. PR #7 and PR #8 remain separate draft PRs and must not be merged without owner approval.


## Build286 / Build287 active development — December 6

### Build286 — selective security reconciliation + owner approval review

- Branch: feature/build286-owner-approval-review-center; draft PR #10 against Build285.
- Build286 adds fail-closed owner review presentation, carries paid-use authorization in the immutable approval request, and selectively ports security fixes from PR #7 while preserving Build285 GUI/model capabilities.
- Run #1300 failed on missing paidUseAuthorized request propagation and a missing paid-spend status API. Those integration mismatches were corrected; backup restore read-error checks were also ported.
- Latest run #1313 is in progress against commit caefb40ce6a9c9ce142abdf5baaab71cec3a5fd1. No pass is claimed until it finishes.

### Build287 — response-only pinch zoom

- Branch: feature/build287-response-only-zoom; draft PR #11 based on Build286.
- Removes pinch zoom from the whole chat LazyColumn and applies independent zoom to assistant response text only. User messages, images, composer, controls and navigation remain unchanged. Double-tap resets a response to 100%; scale is bounded to 80–240%.
- Run #1315 is pending against commit ddc7adfe8fde59cb5e34644063f9925c4861f584.
- Phone gesture acceptance remains outstanding.

Build285 remains the last integrated candidate with fully successful recorded CI. Build286 and Build287 are still development branches, not accepted releases.


## Validation update — December 6, 2026

- Build286 run #1313 failed during unit-test compilation because the added route-capability test omitted the assertFalse import. The import has been added; latest run #1319 is in progress against source commit 09f8930469af34a2e73edf9a2ccf07a243f12fe2.
- PR #7 review's Penpot hierarchy dispatch comment was addressed with an explicit unreachable HIERARCHY_TREE branch; the review thread is resolved. PR #7 latest source-head CI run #1318 is in progress.
- Build287 run #1315 remains pending; its branch contains the response-only zoom implementation and unit tests.
- None of these runs is yet a successful final-head validation. Build285 remains the last fully verified integrated candidate.


## Dropbox archive inventory recheck — December 6

Fresh listings of /NOUS/Builds/APK, Source-Archives, Diagnostics and Source show Build280 artifacts as the newest integrated candidate currently archived. Build269, Build270 and Build271 are also present. Build284, Build285, Build286 and Build287 artifacts are not present in the inspected folders. The connected Dropbox integration is working, but no new artifact upload was initiated in this session.


## OS backup security correction

Build286 now explicitly declares Android 12+ data extraction rules and legacy full-backup rules. Both cloud and device-to-device transfer exclude all app-private data domains, while android:allowBackup remains false. This replaces the previous XML rules that included settings and AetherAI files. NOUS's own encrypted export/import remains the supported backup path. See the Android Auto Backup documentation: https://developer.android.com/identity/data/autobackup


## Build288 development — December 6

- Branch: feature/build288-owner-approval-inbox; draft PR #12 based on Build286.
- Adds a bounded, process-local AgentApprovalInboxController exposing pending exact-action requests through StateFlow.
- Explicit Approve creates a single-use grant through AgentApprovalGrantManager; Deny, timeout, task cancellation, owner logout, guest activation, process cancellation and owner/guest state callback errors fail closed.
- Pending approvals are not persisted; process death cannot resume an action. Queue maximum is eight; wait maximum is two minutes.
- This is the approval-inbox foundation only. It does not yet connect a real action, external connector or paid API. The next increment wires one app-authored LOCAL_WRITE encrypted-note action and Compose UI.
- Latest CI run #1337 is pending against commit 5c395de96819db911c0b6f0310347a1a5e7fa1da.


## Build286 latest validation — run #1333

Build286 run #1333 passed against source commit 9623680f79401301fedd50101fd04468cffa28ed:
- Full: 559 tests passed, 0 failures/errors/skips.
- Lite: 559 tests passed, 0 failures/errors/skips.
- Full/Lite Android Lint passed with 181 non-blocking warnings per variant.
- Full/Lite debug APKs, source archive and diagnostics were produced.
- The previous DataExtractionRules warning is gone after explicit Android 12+ cloud/device-transfer exclusions and legacy backup exclusions.
- APK SHA-256: Full 40eb31c0409d94d68dc6f63dfa9fd5456a1a51909997038a91dea53e3e4e25cf; Lite fd5f4641af0ddc3d0cd19979d5aacceb54548174d58c9728b8eab44e287b7048.
- These remain debug APKs; phone installation and production signing are outstanding.

Build287 run #1338 reached unit tests and failed only because the test expected a NaN current scale combined with a valid zoom factor to remain at 100%; the correct safe behavior is to default the current scale to 100% and apply the valid zoom. The test now uses both invalid inputs for the reset case. Latest run #1343 is queued. The test now uses both invalid inputs for the reset case. Latest run #1343 is queued.


## PR #7 latest validation — run #1332

The source-migration branch passed run #1332:
- Full: 523 tests passed, zero failures/errors/skips.
- Lite: 523 tests passed, zero failures/errors/skips.
- Full/Lite Debug and Release Lint passed; 181 non-blocking warnings per variant.
- Full/Lite debug APKs, source archive and diagnostics artifacts were created.
- Explicit Android backup exclusions are present; DataExtractionRules warning is absent.
- The Penpot HIERARCHY_TREE review thread is resolved.


## Latest Build287/Build288 checkpoint — December 6

- Build287: the stale global zoom reference and test imports are corrected. Run #1338 found one incorrect test expectation for NaN current scale combined with valid zoom; the test now verifies the both-invalid fallback. Run #1347 is in progress.
- Build288: the owner approval inbox now re-evaluates AgentApprovalReviewPolicy at grant issuance, requires a fresh positive paid-budget verification callback for paid actions, and fails closed if owner/guest state checks throw. Run #1349 is in progress.
- Build288 remains an inbox foundation only. Build289 will wire the encrypted private-note action and Compose approval UI.


## Paid-action approval hardening — December 6

AgentApprovalReviewPolicy now treats explicit paid authorization as a paid action even when estimated cost is zero/unknown. Paid actions with unknown cost are blocked; paid actions with a known positive cost require both explicit owner authorization and a fresh positive budget-verification result. This policy is re-evaluated inside AgentApprovalInboxController at grant issuance, not only in the Compose card.

Exact-head CI after this change:
- Build286 run #1345 in progress.
- Build287 run #1347 in progress.
- Build288 run #1349 queued.


## Build287 gesture refinement

Response zoom now consumes only two-finger pinch gestures. One-finger scrolling and text selection remain available inside assistant responses. Double-tap resets the response to 100%; the zoom state remains independent per assistant message. Latest exact-head validation run #1351 is pending.


## Build288 validation — run #1349

Build288 owner approval inbox foundation passed against source commit bec1923414743e01403042a5a0663f003ef293aa:
- Full: 570 tests passed, zero failures/errors/skips.
- Lite: 570 tests passed, zero failures/errors/skips.
- Full/Lite Android Lint passed with 181 non-blocking warnings per variant.
- Full/Lite debug APKs, source archive and diagnostics were produced.
- Full APK SHA-256: 5b66b7b547f2a27fad4445d3f66a90b9e1248e939f7a311607f004037469f7e0.
- Lite APK SHA-256: 69fc9abddb67caac9a0b332f834429b67b1c65b00965a574100f911062ae6b26.
- This is the approval-inbox foundation only; no actual local or external action is wired. Build289 owns the first encrypted local-note action and Compose connection.


## Build287 CI correction

Run #1351 failed at Kotlin compilation because the detectTransformGestures import was removed while the separate image-preview zoom still uses it. The import has been restored; assistant response zoom continues to use the dedicated two-finger-only gesture handler. Latest exact-head run #1352 is queued.

## December 6 — parallel development checkpoint

### Validated feature branches
- Build286 / 1.10.255 — PR #10. Run #1345 passed; Full/Lite tests, lint and debug APK artifacts completed. This line contains the selective security reconciliation and owner approval review.
- Build287 — PR #11. Run #1352 passed after restoring the image-preview transform import. Assistant-response pinch zoom is per-message; only two-finger pinch is consumed, preserving one-finger scroll and selection.
- Build288 — PR #12. Run #1353 passed after removing duplicate approval cards. The process-local inbox remains bounded to eight requests/two minutes, revalidates the exact request at grant issuance, and fails closed on owner/guest errors. This is an inbox foundation, not an action executor.

### Active build branches
- Build289 / 1.10.267 — PR #13, branch `feature/build289-owner-approved-local-note`. Run #1364 is validating the first end-to-end owner-approved local action: one fixed LOCAL_WRITE tool creates a private note in app-private encrypted storage. The exact title, body and fixed destination are shown before approval; body is capped at 700 characters so the full content fits the approval preview. The Tasks Work Center displays saved notes after verified write. No network, external connector, paid API, shell, arbitrary path or background execution.
- Build290 / 1.10.271 — PR #14, branch `feature/openrouter-provider-intelligence`. Run #1356 is validating OpenRouter routing changes: free-only uses `provider.only` without forced `provider.order`, preserving adaptive provider selection inside the verified free allowlist; Smart leaves OpenRouter's adaptive router alone; Fastest explicitly requests latency sorting. `X-OpenRouter-Metadata: enabled` is parsed to attribute the selected provider/model when top-level metadata omits it.

### Penpot bridge security follow-up
- PR #8 remains the original read-only bridge draft with outstanding review findings.
- PR #15 stacks a hardening branch on PR #8: unconditional 48 KiB task-response cap, per-connection response binding to prevent stale task replies crossing reconnects, library deduplication before the eight-library cap, real SHA-256 tamper tests, read-only build job separated from privileged publication, and source-freshness gating before Pages deployment. Latest workflow run #43 is pending; prior runs #36–#41 exposed and corrected build-script issues.

### Source migration and coordination
- PR #7 remains draft. Run #1332 passed, and current source includes the exhaustive Penpot hierarchy branch, release-signing checks at signed package execution rather than Gradle configuration, preference restore allowlists, conversation read-error checks, and durable restore terminal markers. Code review state still needs a fresh review/owner disposition; do not merge solely on the green run.
- PR #9 remains documentation-only and keeps all feature branches isolated. PR #10–#15 remain draft and require review/explicit owner approval before merge.
- Dropbox's inspected build-artifact folders still lag GitHub: Build280 was the newest archived artifact set in the folders inspected; newer build outputs are available as GitHub Actions artifacts and have not yet been mirrored there.

### Safety and release
- All Android CI runs above produce debug artifacts only. No production signing, keystore rotation, release publication or merge was performed.
- Paid providers remain owner-authorized only; Build289's local note action is free/local and has no external side effects.

### Research references
- OpenRouter provider selection: https://openrouter.ai/docs/guides/routing/provider-selection
- OpenRouter adaptive-routing design update: https://openrouter.ai/blog/announcements/how-we-rebuilt-provider-routing/
- OpenRouter Chat Completions routing metadata header and response schema: https://openrouter.ai/docs/api/api-reference/chat/send-chat-completion-request

## Build289/Build290 validation results

- Build289 / 1.10.267 — PR #13, branch feature/build289-owner-approved-local-note. Run #1364 PASSED: Full 574/574 and Lite 574/574, zero failures/errors/skips; Android Lint and Full/Lite debug APK assembly passed. The first owner-approved encrypted local note is wired into Tasks/Work Center with exact title/body preview, fixed destination and saved-note listing. Lite APK SHA-256 290985700f3d99acfecdeae1b8f1adcea2ddf2662e5b0ea0b8aeaf5f1d2281c7; Full APK SHA-256 d639309ebf3fe372fdd94e40fc904459da2fbc7bbf6a3cd7c43b2aad1ae0256d.
- Build290 / 1.10.271 — PR #14, branch feature/openrouter-provider-intelligence. Run #1356 PASSED: Full 573/573 and Lite 573/573, zero failures/errors/skips; Android Lint and Full/Lite debug APK assembly passed. Free Only now preserves OpenRouter adaptive selection within the verified allowlist; Smart uses the default router; Fastest requests latency sorting; selected endpoint metadata populates provider attribution. Lite APK SHA-256 27e89e24fdd52bb6fb29db4b9b488e3630ae9008b0b48f8feed399ad05e6f601; Full APK SHA-256 a1e9e18476ab1c4eb40558631909f2a33b17e5b9ebe0e83705d8e076e3818835.


## Build291 — chat-requested private note (December 6)

- Draft PR #16, branch `feature/build291-chat-approved-local-note`, version 1.10.275 / code 291, stacked on Build289.
- Chat advertises the local-note tool only for an explicit note request; negative or unrelated messages do not receive the tool schema. The runtime independently checks the same intent gate.
- The model can propose title/body, but the full content and fixed NOUS encrypted private-notes destination must be approved by the owner. Build289's encrypted store and exact-action single-use grant remain the only write path.
- Owner denial/timeout/session change stops the current tool loop without retry. At most one note is created per user request. All other write-capable tools remain excluded.
- Full/Lite CI is pending on the latest exact head. Physical-device acceptance remains required.
- Specification: [NOUS_BUILD291_CHAT_NOTE_TOOL_SPEC.md](NOUS_BUILD291_CHAT_NOTE_TOOL_SPEC.md).


## December 6 — latest parallel development checkpoint

- **Build289 / PR #13:** encrypted private-note action passed exact-head run #1364. Full/Lite: 574 tests each, zero failures/errors/skips; Lint and debug APK assembly passed. This is a draft feature branch, not merged or device-accepted.
- **Build290 / PR #14:** OpenRouter adaptive provider routing and actual provider/model attribution passed run #1356. Full/Lite: 573 tests each; Lint and debug APK assembly passed. Free Only retains verified zero-price endpoint allowlisting, no fallback and BYOK owner attestation.
- **Build291 / PR #16:** explicit-intent chat integration for one owner-approved encrypted note passed exact-head run #1372. Full/Lite CI, Lint, debug APKs and artifacts succeeded. Other write tools remain excluded; denial/timeout stops the tool loop.
- **Penpot / PR #15:** security-hardening workflow run #43 passed pinned upstream build, plugin tests, bundle validation and guarded publication job. Pages deployment was skipped because Pages is not enabled.
- **Build292 / PR #17:** in progress on `feature/build292-openrouter-privacy-routing`. Adds an explicit owner-controlled OpenRouter privacy option requesting `zdr: true` and `data_collection: "deny"`, while preserving Free Only allowlists, zero-price caps, no-fallback and Fastest sorting. It is opt-in and fails closed if no eligible endpoint exists. Latest CI run #1380 is pending.

### Current gates
1. Complete Build292 Full/Lite CI and inspect exact-head diagnostics.
2. Perform owner-controlled phone acceptance for Build287 response zoom and Build289/291 private-note approval; verify real OpenRouter provider/model attribution.
3. Validate the current PR #15 head after its workflow-generated bundle commit; keep Pages deployment unclaimed until repository Pages is enabled.
4. Keep PRs #7–#17 separate; no merge, production signing or paid-provider authorization without owner approval.


## Additional review work — December 6

- PR #7 source migration: fixed the backup export boundary so the AES-GCM 16-byte authentication tag is included in the ciphertext/Base64 size cap; removed disabled automatic vault-mirroring callers that still eagerly serialized conversation history despite an empty passphrase; launch backup discovery now recognizes v4 and reads candidates through a bounded streaming reader. New boundary/discovery tests were added. Exact-head Full/Lite CI run #1392 is in progress.
- Build292: strict OpenRouter privacy request policy passed run #1380 on source head 50aa023de37afdc31b5d9ca0c865d86c234327981b; a changelog-only follow-up is being validated in run #1393.


### Exact-head revalidation — December 6
- Build290 follow-up current PR head 049655341118ef23446b46e6a07ac6c44d8a3129 passed run #1382 (Full/Lite tests, Lint, debug APKs, source archive and diagnostics).
- Build291 follow-up current PR head 4f60dedc2f48438818e63bc7cb0a84f90f46c60d passed run #1381 (Full/Lite tests, Lint, debug APKs, source archive and diagnostics).


## PR #7 source-migration review follow-up — current scope

- Added an explicit Android Network Security Configuration: cleartext is denied by default and permitted only for localhost/loopback hosts; external HTTP remains blocked.
- Updated Android Studio minimum guidance to Panda 3 (2025.3.3 Patch 1) or newer for the API 37 / AGP 9.1.1 baseline.
- Source verifier now rejects root-level NOUS ZIP inputs and legacy ZIP/patcher workflow references.
- Restore rollback now journals each imported conversation ID before its file write and deletes only those IDs. A concurrent owner chat created during restore is not inferred as an import and is preserved.
- The same transaction-aware import callback is used for both encrypted system backups and legacy workspace bundles. Added regression coverage for concurrent chats and interrupted restore recovery.
- Exact-head Full/Lite CI run #1408 is in progress; the Windows Gradle bootstrap and remaining review findings are still open.


### Build292 exact-head validation complete
- Current PR #17 head 2bb33a7bad1e7e66903874e67beb02eacac2dbba passed run #1393. Full/Lite unit tests, Android Lint, Full/Lite debug APK assembly, source archive and diagnostics succeeded. Real OpenRouter endpoint acceptance and handset UI acceptance remain open.


### Build292 diagnostics refinement — December 6
- Live Context and Copy Diagnostics now include the OpenRouter strict-privacy setting state (ZDR and data-collection denial requested) alongside actual provider/model, routing mode, eligible routes, Free Only and fallback state. This makes the owner-controlled privacy constraint visible in the same diagnostic artifact used to inspect route attribution.
- Exact-head validation of the diagnostics UI and changelog is pending in run #1410; previous Build292 source and docs head passed run #1393.


### Build292 diagnostics validation complete
- Exact PR #17 head 433f3144f2d28b8e38f8496a74e92c6cd5f48d1a passed run #1410. Strict-privacy state is visible in Live Context and Copy Diagnostics beside actual provider/model, route mode, eligible route order, Free Only and fallback state. Full/Lite tests, Lint, APK assembly, source archive and diagnostics passed.


## Build280 wrapper and restore review update
- Windows and Unix Gradle bootstrap scripts now read the pinned Gradle distribution URL and verify the official SHA-256 before extraction; the Gradle 9.3.1 binary checksum is pinned. See [Build280 review reconciliation](NOUS_BUILD280_REVIEW_RECONCILIATION_2026-12-06.md).
- Run #1411 passed the backup/restore, v4 discovery, loopback network and source-verifier changes on source head a7329afd0fd1059e71beff62f1ed60a508b2cb03. Wrapper/checksum follow-up source head ecf323bb8b48301c12b2ac738371cbb6ca2a1339 is pending exact-head run #1418.


## Additional PR #7 review fixes — December 6
- Attachment previews now default to empty, preventing accidental persistence of full Base64 image payloads when a producer omits the thumbnail.
- Penpot token inventory enumerates only the remaining prefix that fits the 30-token output cap.
- OpenRouter reasoning-detail accumulation tracks encoded size incrementally, preserves exact final-size validation and stops immediately when the reasoning stream becomes incomplete.
- Removed the unused conflicting connector approval helper; the active approved-connector execution path remains unchanged.
- Added regression tests for attachment preview privacy, bounded Penpot token enumeration and OpenRouter reasoning delta aggregation/oversize rejection. Latest exact-head CI run #1420 is pending.
