
## Parallel branch inventory and supersession map — December 4, 2026

### Verified independent candidates
- **Build230 permission necessity** (feature/build230-permission-necessity): run #660 full CI passed, 59 suites / 285 tests, CodeQL/Lint passed; APK SHA-256 b8bfccfd7cdce3b2cd4e8a9e0ab70fe0c62c262c80512d901432ef720fc8b2aa. Dropbox archive verified. Adds exact-scope capability requirements and host-owned grant callback (default deny); no owner-facing grant UI or durable grant manager yet.
- **Build231 portable backup**: run #716 full CI passed, 58 suites / 290 tests.
- **Build233 portable backup v4**: run #747 full CI passed, 56 suites / 289 tests; stronger authenticated backup envelope than Build231, but baseline lacks Build229 security changes.
- **Build235 capability planning**: run #753 full CI passed, 59 suites / 288 tests; includes Build227 provenance + Build229 trusted intent, cost-aware capability catalog and fail-closed UNKNOWN/PAID policy.

### Retained experiments / superseded forks
- **Build230 workspace export/import** (feature/build230-workspace-export-import): run #664 passed, but its first portable workspace codec is superseded by Build231/Build233. Keep for history; do not merge.
- **Build234 capability-aware task intake** (feature/build234-capability-aware-task-intake): run #671 passed, but Build235 is the newer candidate because it includes provenance/intent and defaults unpriced tools to UNKNOWN. Do not merge both.
- **Build231 capability-aware task intake**: no recorded CI run; superseded by Build234/Build235.
- **Build230 encrypted workspace export/import**: retained experimental branch; no recorded CI run or verified artifact. Do not treat as a release candidate.
- **Build230 adaptive GUI** remains a separate design/mockup branch, not production code.

### Proposed Build236 integration — NOT started
A separate integration branch could combine:
1. Build231's Build228 encryption + Build229 trusted-intent/action-provenance baseline and portable v3 restore;
2. Build233's authenticated v4 backup envelope and portable workspace codec, with the post-commit rollback and multi-category restore issues documented as release gates;
3. Build230 permission-necessity exact-scope requirements and host-owned grant callback;
4. Build235's capability catalog, deterministic task-gap explanations, cost classification and fail-closed UNKNOWN/PAID behavior.

The integration must preserve separate controls: capability grant ≠ exact action approval ≠ paid-use authorization. It must use sufficiency-first, least-privilege selection and never auto-escalate to a broader tool after transient failure. No existing branch is to be overwritten or merged. Start only as a new isolated branch after owner approval of the integration direction.


## Build235 verified milestone — December 4

Build235 run #753 completed full CI successfully. Build227 provenance, Build229 trusted-intent and Build235 capability-planning patchers/validators passed; Android build and unit tests passed (59 suites / 288 tests, zero failures/errors); CodeQL and Android Lint passed. Debug APK size 46,110,706 bytes; SHA-256 c70812953ebf26778f282f8f7a1c060279b49a796473cdac4bf02cc96c88de8b. APK, patched source and diagnostics are archived in verified Dropbox paths:
- /NOUS/Builds/APK/Build235-debug-APK-run753.zip
- /NOUS/Builds/Source/Build235-patched-source-run753.zip
- /NOUS/Builds/Diagnostics/Build235-diagnostics-run753.zip

The earlier 14 test failures were caused by legacy test-only AgentToolSpec fixtures omitting cost. Production correctly defaults missing cost to UNKNOWN and blocks it. The patcher now marks fake test tools explicitly FREE and the validator checks this; production UNKNOWN/PAID fail-closed behavior remains unchanged. Debug only; not release-signed or device-tested.


## Post-CI restore transaction review — Build236 release gate

A source-level review of the verified Build233 source archive found two follow-on integrity issues that are not covered by the current 289-test suite:

1. ResearchWorkspaceStore.restoreFromBackup() writes the new encrypted snapshot through save(), then performs read-back verification. If the post-commit verification fails, it returns false but does not restore the previous encrypted/legacy preference values. Normal successful read-back is tested; failure-after-commit rollback is not.
2. The MainActivity full-backup restore flow applies selected provider keys/settings/conversations before calling restoreWorkspaceData(), where a Research Workspace restore failure can throw. This can leave a partially applied multi-category restore even though the UI reports failure.

These do not invalidate the CI pass, but they are release blockers for claiming an atomic restore. Build236 should:
- preflight/decode/validate every selected category before mutating destination data;
- stage workspace encryption and verify the candidate before committing;
- snapshot prior encrypted/legacy values and restore them if post-commit verification fails;
- stage selected preferences/credentials/conversations or report explicit per-category partial outcomes with safe rollback;
- test a forced post-commit read-back failure and prove the old workspace remains intact;
- test a multi-category restore where the workspace fails and ensure no earlier selected category is silently half-applied;
- display the number of existing destination records and require the explicit replace confirmation already present in Build233.

Keep Build233 as a verified CI artifact, but do not mark device/release acceptance complete until the Build236 transaction/recovery tests and real-device tests pass.


## Integration architecture note — Build231 / Build233 / Build235

Build231 is Build229 + portable workspace v3; Build233 is Build228 + portable workspace v4; Build235 is Build227/229 + capability-aware planning. Their source trees differ. The next integration target is Build236: retain Build235's trusted-intent/provenance/capability planning and port Build233's authenticated v4 backup and portable codec without replacing newer security code. This must be an explicit three-way integration with tests, not a branch merge by version number.


## Parallel development refresh — December 4, 2026

- **Build233 portable Research Workspace v4:** full CI passed run #747; 56 suites / 289 tests, zero failures/errors; CodeQL and Android Lint passed. APK size 46,094,322 bytes; SHA-256 2d638efa58576176f035be97eb5dd9fd7c4a5ab173b5d36f43acf5dceccf84e9. APK/source/diagnostics verified in Dropbox under /NOUS/Builds/. Debug only; device acceptance pending.
- **Build231 portable workspace:** full CI passed run #716; 58 suites / 290 tests; CodeQL and Android Lint passed. Debug APK/source/diagnostics verified in Dropbox.
- **Build235 capability-aware task planning:** run #751 is in Android compilation/unit tests; CodeQL and Lint pending. No full pass yet.
- **Build226 OpenRouter routing:** full CI passed run #739; artifacts verified in Dropbox.
- **Build234 Capability Explorer:** full CI passed run #741; artifacts verified in Dropbox.
- **Build228 encrypted Research Workspace:** full CI passed run #623; device migration/Keystore invalidation tests remain pending.
- **Build230 adaptive GUI:** research/mockup branch only; MagicPath now has five concept directions, including Owner-Led Adaptation. No production UI code was changed.
- Research usage snapshot: Firecrawl 777/1,000 remaining; Scite 150/250 used (100 remaining); MagicPath 46/50 used (4 remaining). Reset dates and Firecrawl trial cancellation reminder are in the canonical main handoff.
- Proposed Build236 follow-on: explicit required-effect/authority scopes, sufficiency-first then tightness selection, and no privilege escalation after transient failures. It is a proposal, not Build235 implementation.
- Main branch run #749 failed on legacy Build178 source archive because MainActivity Compose generated method exceeded the JVM method-size limit; this does not invalidate the independently verified feature branches.
- All debug APKs remain unsigned for production and not device-tested. Do not merge feature branches without explicit review.


## Parallel CI update — December 4

- **Build231 portable workspace backup:** full CI passed in run #716 (58 suites / 290 tests, zero failures/errors; CodeQL and Android Lint passed). Debug APK 46,110,706 bytes, SHA-256 8f08d99e90ffb3d1a66038b47e07031ca323412f4077a9305d0c6a4ec8e2879f. APK/source/diagnostics archived in verified Dropbox paths under /NOUS/Builds/. Device tests remain pending.
- **Build233 portable workspace backup follow-on:** run #747 has passed patchers, validator, Android compilation and unit tests; CodeQL is running and Android Lint/artifact verification remain pending. The timestamped-envelope comparison defect from run #745 was fixed by comparing normalized snapshot records.
- **Build235 capability-aware task planning:** latest run #751 is active after enabling Build235/Build231 branch CI triggers on main. It is progressing through the cumulative patch chain. No Build235 pass is claimed.
- **Build226 OpenRouter routing:** full CI passed run #739; debug artifacts verified in Dropbox.
- **Build234 Capability Explorer:** full CI passed run #741; debug artifacts verified in Dropbox.
- Debug builds are not release-signed or device-tested. Do not merge branches solely because their CI passes.


## December 4 — GUI research expansion and fifth concept

The research report now includes a second Scite/Firecrawl pass covering user-led adaptation, personalized GUI-agent reliability, explainable changes, accessibility, and existing Android primitives. New findings are translated into design decisions: owner-led suggestions with previews/undo; direct manipulation alongside natural-language requests; stable semantic IDs/accessibility labels; no moving active targets; coarse local usage explanations; and user-approved/time-delayed adaptation.

The MagicPath concept board now includes a fifth option, **Direction E — Owner-Led Adaptation**. It shows why a suggestion appeared, two contextual actions, PIN/HIDE/NOT NOW/WHY controls, preview/apply and undo, and a local/resettable preference note. It is a wireframe only; no production Kotlin, Compose, dependencies, navigation or runtime preference changes were made.

Open the editable board: https://www.magicpath.ai/files/479465882926596096

Research report: docs/NOUS_RESEARCH_REPORT_ADAPTIVE_GUI_2026-12-04.md

# NOUS — Current development handoff (December 4, 2026)

## Active branch matrix

| Branch | Scope | Latest verified state |
|---|---|---|
| `feature/build226-openrouter-endpoint-routing` | OpenRouter endpoint routing / Free Only allowlist | **Full CI passed** run #739. Debug APK + source + diagnostics archived in Dropbox. Not device-tested. |
| `feature/build228-encrypted-research-workspace` | Keystore-encrypted Research Workspace | **Full CI passed** run #623. Device migration/invalidation tests remain release gates. |
| `feature/build230-adaptive-expressive-interface-design` | Adaptive minimalist GUI research and mockups | Design/mockup only; no production GUI code committed. MagicPath concept board has four directions. |
| `feature/build233-portable-research-workspace-backup` | Portable workspace backup/restore + authenticated System Backup v4 | Patcher/validator pass on run #745; Android build/unit tests pending. Earlier run #742 failed test compilation; fixes committed. No verified APK yet. |
| `feature/build234-capability-explorer` | Owner-only Capability Explorer and capability catalog integration | **Full CI passed** run #741. Debug APK + source + diagnostics archived in Dropbox. Not device-tested. |

Build227 action provenance also has a recorded full CI pass. Build206 capability foundations are integrated into Build234 after Build229 trusted-intent patches. Do not assume any of these branches are merged together.

## Verified Dropbox artifacts
- Build226 APK: `/NOUS/Builds/APK/Build226-debug-APK-run739.zip`; SHA-256 `340e32129d9dbbd9fb6993e0f9eb3c59ef5a43e701fd6ad3f2e66fbebd707b78` (46,094,322 bytes).
- Build226 source: `/NOUS/Builds/Source/Build226-patched-source-run739.zip`.
- Build226 diagnostics: `/NOUS/Builds/Diagnostics/Build226-diagnostics-run739.zip`.
- Build234 APK: `/NOUS/Builds/APK/Build234-debug-APK-run741.zip`; SHA-256 `01c8aa0a6751769c71882e454f11cfdf55930f3bf3fc6dd5e18ab12dd08df367` (46,127,090 bytes).
- Build234 source: `/NOUS/Builds/Source/Build234-patched-source-run741.zip`.
- Build234 diagnostics: `/NOUS/Builds/Diagnostics/Build234-diagnostics-run741.zip`.
- Both APKs are CI-generated debug builds, not release-signed and not device-tested.

## Build233 immediate next step
Run #745 (`47276479032`) passed Build228 and Build233 patchers/validators and is pending at Android build/unit tests. If it passes, verify CodeQL/Lint and APK metadata, then archive APK/source/diagnostics to Dropbox. After CI, the owner must perform real-device export/import and replacement-confirmation testing; do not claim device verification from CI.

## GUI direction and MagicPath
MagicPath concept board: https://www.magicpath.ai/files/479465882926596096. Four directions: Quiet Core, Context Appears, Quiet Signal, Adaptive Presence States. Expressive icon/color indicates NOUS's actual system state, not inferred feelings. Adaptive shortcuts remain optional, explainable, pinnable/hideable/resettable; protected actions never gain authorization automatically. No app GUI code has been changed by this mockup work.

## Research standards and tools
All active branches now include `docs/NOUS_RESEARCH_STANDARDS.md` sections requiring Scite/Firecrawl use, primary-source and academic research, provenance/cross-checking, honest search feedback and credit accounting. Current balances: Firecrawl 783/1,000; Scite 145/250 (105 remaining, trialing; resets Dec 11); MagicPath 38/50 (12 remaining; weekly reset Dec 11). Firecrawl historical endpoint usage today: 250 scrape + 79 search credits; four feedback submissions attempted, individual refunds not confirmed. Avoid unnecessary scraping and MagicPath calls.

Firecrawl cancellation reminder is active for December 7 at approximately 11:10 p.m. Eastern; verify the actual trial billing deadline in the account.

## Working rules
- Keep one writer per branch; never merge or overwrite other feature branches without review.
- Continue parallel work across independent branches; do not let one failing build block all others.
- No paid API use automatically; owner approval required.
- Never let AI-generated add-ons self-approve or gain owner credentials.
- Distinguish patcher/validator pass, Android build/tests, CodeQL, Lint, artifact generation, device test and release signing.
- Update status, README, changelog, test report, roadmap and master handoff as each branch changes.

---


## Build233 run #745 — latest progress

The corrected portable workspace patcher and validator passed. Android build/unit tests are now the remaining CI gate for run `47276479032`. Earlier run #742 failed only unit-test compilation due missing `assertFalse` import/nonexistent fixture helper; both are corrected.

---


## Build233 latest CI update — run #742

Production APK compilation succeeded, but unit-test compilation failed because the inserted `ResearchWorkspaceStoreTest` tests lacked an `assertFalse` import and referenced a nonexistent `sampleSnapshot()` helper. The patcher and validator now correct both. Run #745 (`47276479032`) is pending. No Build233 full CI pass or verified APK yet.

---


## Build234 verified milestone — December 4

Build234 run #741 completed full CI successfully: capability integration, Build234 patcher/validator, Android build/unit tests, CodeQL and Android Lint passed. Debug APK size 46,127,090 bytes; SHA-256 `01c8aa0a6751769c71882e454f11cfdf55930f3bf3fc6dd5e18ab12dd08df367`. APK, patched source and diagnostics are archived in verified Dropbox paths under `/NOUS/Builds/`. Debug build only; not release-signed or device-tested.

---


## Build226 verified milestone — December 4

Build226 run #739 completed successfully: Android build/unit tests, CodeQL and Android Lint passed. Debug APK is 46,094,322 bytes, SHA-256 `340e32129d9dbbd9fb6993e0f9eb3c59ef5a43e701fd6ad3f2e66fbebd707b78`. APK, patched source and diagnostics are archived in verified Dropbox paths under `/NOUS/Builds/`. This is a debug build, not release-signed or device-tested.

---


## Build233 CI correction — December 4

Run #740 reached Kotlin compilation but failed on an unsupported escaped null character in generated `SecureKeyVault.kt`. The patcher now emits the correct Kotlin `\u0000` character literal (commit `62f66d4582a4093768cd581ce9e67760562f013a`). Run #742 (`47275754880`) is testing the fix; no Build233 APK/full CI pass yet.

---


## Parallel branch CI snapshot — December 4
- Build226 run #739: routing patch and validator passed; Android build/tests running.
- Build233 run #740: Build228 + Build233 patchers/validators passed; Android build/tests running.
- Build234 run #741: capability integration, UI patcher and validator passed; Android build/tests running.
- None is yet a full CI pass or device-tested APK.

---

## MagicPath concept-lab update — December 4

The editable concept board now has four directions in `NOUS Adaptive Interface — Concept Lab`: (A) Quiet Core, (B) Context Appears, (C) Quiet Signal, and (D) Adaptive Presence States.

Direction D explores a small presence mark with honest states: ready, listening/thinking/researching, needs clarification, and completed. The pulse is a visual progress/state cue, not a literal health heartbeat. Color and icon shape describe NOUS's actual system state; they must not pretend to know the owner's emotions.

Adaptation principles shown in the mockup: learn layout/shortcuts/theme from repeated use and explicit owner feedback; explain why a control appeared; let the owner pin, hide or reset it; never diagnose feelings from text/behavior; never hide safety controls; suggestions stay optional; protected actions never gain authorization automatically.

Mockup only — no production GUI code has been changed by the MagicPath work. Open the concept board: https://www.magicpath.ai/files/479465882926596096

---

## Build233 portable workspace recovery — implementation update

Build233 branch `feature/build233-portable-research-workspace-backup` now has a staged patcher, validator and tests. It embeds a normalized Research Workspace snapshot inside the existing encrypted System Backup, excludes device-bound ciphertext/Keystore keys, re-encrypts under the destination device's Keystore key and verifies read-back. New exports use authenticated System Backup v4 (GCM AAD, bounded PBKDF2 310,000–600,000, 20-character passphrase); legacy v2/v3 imports remain.

Restore has a separate Research Workspace checkbox and explicit replacement confirmation for non-empty destination data. Run #718 was cancelled during rapid branch updates; no successful CI or APK is claimed. See Build233 branch docs for current status.

---

## Research plugin accounting — December 4 refresh
- Firecrawl current balance: 796 of 1,000 credits. Historical endpoint split for Dec 4: 250 scrape + 79 search credits used. The meter cannot attribute usage to individual jobs. Four honest feedback submissions were attempted; individual refunds were not confirmed. Avoid further heavy Firecrawl scraping/research until necessary.
- Scite: 145/250 used, 105 remaining, pay-as-you-go 0.
- MagicPath: 38/50 used, 12 remaining.
- Research standard now includes Scite/Firecrawl workflows and honest feedback/credit accounting. Recheck balances before intensive research.

---

## Build226 live update — December 4, 2026
- Run #656 passed patch integrity/application and policy validation but failed Kotlin compilation due duplicate identical `allModels()` declarations.
- Run #661 failed before source validation because the first normalizer used an over-escaped regex. The patcher was corrected to literal prefix matching and newline-safe normalization in commit `413867d9ed618d290f8d7df2ad3e5ae8cc7f483e`.
- Run #666 (`47271689778`) is now pending. No Build226 APK is verified. Keep all integrity and Free Only policy gates strict.

---

## Continuation update — December 4, 2026 (latest verified checkpoint)

### Build status corrections
- **Build229 — CI PASS:** run #653 (`47269269886`), commit `4be88ec80b7252f6d22fdc74451a468852c90ae3`. Task-intent lock, host-generated task identity and untrusted observation provenance passed source validation, Kotlin/Android compilation, unit tests, CodeQL, Android Lint and artifact upload. Device acceptance remains pending.
- **Build226 — repair stage passes, Kotlin compile failed:** run #656 (`47270541970`) passed gzip integrity, patch application and endpoint policy validation. Android compile failed because generated `OpenRouterModelCatalog.kt` contained two identical `allModels()` declarations; downstream MainActivity errors were consequences of overload ambiguity. Patch-pipeline duplicate normalization committed as `06a01623686d5faf4fd761b366ae51443bf6f1d2`; run #661 (`47271296316`) is now in progress. Do not call Build226 verified until full CI passes.
- **Build228 — CI PASS and Dropbox archived:** run #623; APK artifact 15809560479, diagnostics 15809505749, source archive 15809360137. All three ZIP archives were verified in Dropbox under `/NOUS/Builds/`. Physical-device migration, process-restart and Keystore invalidation tests plus portable encrypted workspace export/import remain open.
- **Build227 — CI PASS:** run #613; device acceptance remains pending.

### Build230 — GUI research and concept work
- Branch: `feature/build230-adaptive-expressive-interface-design`; documentation and mockups only, no production Kotlin/Compose or APK.
- Design: `docs/NOUS_ADAPTIVE_EXPRESSIVE_INTERFACE_DESIGN.md`.
- Research report: `docs/NOUS_RESEARCH_REPORT_ADAPTIVE_GUI_2026-12-04.md`.
- Status/changelog/review: `docs/NOUS_BUILD230_STATUS.md`, `BUILD230_CHANGELOG.md`, `BUILD230_TEST_REPORT.md`.
- Existing Figma study: https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP/NOUS-GUI-Concept-Studies-Non-Production.
- New private MagicPath concept lab: https://www.magicpath.ai/files/479465882926596096. Three first-pass directions: Quiet Core, Context Appears and Quiet Signal.
- Existing Figma study and new MagicPath board are separate artifacts; no production UI change is committed.

### Research plugin usage and evidence
- Scite was used for literature discovery, full-text reading where licensed, citation metadata and source/limitation checks. Current point-in-time plan reading: 115/250 used, 135 remaining, pay-as-you-go 0.
- Firecrawl was used for targeted paper, source-code and official Android documentation searches. Two search jobs received honest positive quality feedback; each refunded one usage credit. Current point-in-time balance: 1,023 credits; team refund counter 4 today; daily cap 100.
- MagicPath concept lab quota at last check: 16/50 calls used, 34 remaining.
- Balances are snapshots; recheck before intensive work. Do not mark irrelevant results bad to obtain credits. Research details and evidence limits are in the Build230 report.

### Design decisions supported by research
- Preserve stable navigation and composer anchors; naive frequency-based menu rearrangement can create surprise and relearning costs (Todi et al., CHI 2021, DOI 10.1145/3411764.3445497).
- Prefer a local deterministic suggestion ranker and occasional explicit owner preference comparisons over early reinforcement learning or a cloud profile.
- Show at most two contextual suggestions with “Why this?”, pin/hide/snooze/undo/freeze/reset controls.
- Use Android Compose adaptive layout, window size classes, semantics and Material 3 dynamic color instead of recreating platform primitives.
- No mood inference from camera, microphone, typing, location or biometrics. Owner-selected mood/intent palette only. A NOUS mark may express explicit runtime states (thinking, working, waiting, ready, error, uncertain); never imply that NOUS has human feelings or measure a heartbeat.
- A shortcut appearing never grants authorization; protected actions still require the host authorization reference monitor and exact owner approval.

### Parallel engineering rule
Keep all existing workstreams moving independently: capability manager; research/source intelligence; OpenRouter protocol, tool loop, routing and diagnostics; backup/restore; trusted runtime; durable jobs; free-only and owner-session controls; action provenance; encrypted research workspace; GUI exploration. Do not merge or overwrite branches without source/base comparison and integration CI. Update each affected branch's status, changelog, test report, README, Start Here, roadmap and master handoff. Read `docs/NOUS_RESEARCH_STANDARDS.md` before new research or code changes.

---
# NOUS current engineering handoff — 2026-12-04

## Active handoff summary — keep parallel work moving

### Verified and in-flight builds

- **Build229 — PASS:** branch `feature/build229-intent-observation-boundary`; commit built `4be88ec80b7252f6d22fdc74451a468852c90ae3`; workflow [#653](https://github.com/rjmjr69/Nous/actions/runs/47269269886). The single Android CI job completed successfully, including source archive, diagnostics and debug APK uploads, CodeQL post-analysis. Build229's trusted task-intent lock, host-generated task identity and untrusted observation/provenance boundaries are CI-verified. Physical-device acceptance is not established.
- **Build226 — IN PROGRESS:** branch `feature/build226-openrouter-endpoint-routing`; latest run #656, ID `47270541970`. Previous patch-recovery attempts failed on gzip trailer/CRC validation. The latest attempt now passes the compressed-patch integrity test, applies the OpenRouter endpoint routing patch and passes its policy validator. Kotlin/Gradle tests and artifact steps have not yet completed; wait for the terminal workflow result.
- **Build228 — PASS:** branch `feature/build228-encrypted-research-workspace`; run #623. Encrypted workspace implementation passed CI. APK artifact `15809560479`, diagnostics `15809505749`, source `15809360137`; all three ZIP archives have been verified in Dropbox at `/NOUS/Builds/` (APK under APK, other two under Diagnostics and Source). Device migration, process-restart, Keystore invalidation and portable encrypted export/import tests remain outstanding.
- **Build225 — PASS:** branch `feature/build225-agent-job-store-integrity`; run #601.
- **Build224 — PASS:** branch `feature/build224-durable-agent-jobs`; run #597.
- **Build227 — PASS:** branch `feature/build227-action-provenance-envelope`; run #613.

### New GUI exploration — Build230 (documentation/mockups only)

- Branch: `feature/build230-adaptive-expressive-interface-design`, based on successful Build229 line.
- Design document: `docs/NOUS_ADAPTIVE_EXPRESSIVE_INTERFACE_DESIGN.md`.
- Figma: [NOUS GUI Concept Studies](https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP/NOUS-GUI-Concept-Studies-Non-Production).
- Scope: sleek minimalist chat-first interface; contextual actions that surface when useful; local owner-controlled shortcut learning; owner-selected and optional context palettes; optional NOUS system-state mark/activity pulse; task and research surfaces; accessibility, privacy and permission boundaries.
- **No production Kotlin/Compose/theme/navigation changes were made.** The branch is a design/research proposal and must remain separate until owner review.
- Design rule: shortcuts can be suggested from habits; they do not grant authorization. Avoid emotion inference from face, voice, typing or biometric signals. The mark should express explicit system states, not claim that NOUS has feelings. An activity pulse must never be mistaken for a heart-rate monitor.

### Research work performed with the new plugins

- **Scite:** literature searches on adaptive mobile interfaces, user-context modeling, usability reward models, anthropomorphism, affective interfaces and trust. Full text was read in multiple sections for the IEEE Access 2021 paper `10.1109/ACCESS.2021.3095300`, the 2024 MTI paper `10.3390/mti8040026`, and the 2018 HCI context framework `10.1007/978-3-319-91797-9_20`. Scite citation counts/classifications are discovery aids, not proof of evidence quality. A surfaced 2026 Research Square item is a preprint and must not be treated as peer-reviewed.
- **Firecrawl:** official Android Compose adaptive layout, Compose accessibility and Material 3 color system pages were retrieved. Implementation implications: use window size classes/content panes and preserve continuity; give dynamic controls meaningful semantics and scalable content; use semantic color roles and contrast-safe palettes.
- Continue using Scite to read full papers, inspect citation stances and verify references; use Firecrawl to inspect original docs, repositories, papers and implementation sources. Record credits and feedback honestly. Do not invent bad search results to obtain credits.

### Existing parallel branches — preserve, do not collapse

Build206 capability manager; Build207 research workspace; Build208 source intelligence; Builds209/214/215 OpenRouter tool calling/coordinator; Builds210/212 backup/restore; Build211 PIN/restore; Build213 trusted runtime; Builds216/217 free-only and owner-session hardening; Build218 strict tool batches; Build219 combined notification hardening; Build220 restore/navigation UX; Build221 durable checkpoints; Build222 runtime recovery; Build223 orchestration; Build224 durable jobs; Build225 store integrity; Build226 endpoint routing; Build227 action provenance; Build228 encrypted research workspace; Build229 intent/observation boundary; Build230 adaptive GUI design exploration.

The branches are independent workstreams, not one integrated release. Recheck each head and latest CI before using it. Avoid a branch-wide merge simply because two builds passed; integration requires explicit dependency mapping, patch/source comparison and regression CI.

### Next autonomous actions

1. Wait for Build226 run #656; if it fails after the patch-integrity stage, diagnose the first actual Kotlin/test/CodeQL failure rather than revisiting the now-passing gzip stage.
2. Continue backup/restore reliability: implement encrypted research workspace export/import using an owner-controlled recovery design; keep device-bound Keystore data from becoming the only copy. Build228 must not be considered recovery-complete without this.
3. Advance Build206 capability manager into task-intake/route-resolution proposals, while ensuring it cannot execute or authorize by itself.
4. Continue Build207/208 research/source intelligence and connect it to the encrypted workspace with source provenance and untrusted-content handling.
5. Continue OpenRouter tool loop/coordinator and endpoint routing with exact model ID, supportsTools metadata, free-only eligibility and route diagnostics; paid routes remain explicitly blocked absent owner approval.
6. Continue trusted tool runtime and agent job execution with a single host reference monitor; workers wake/checkpoint only and cannot approve.
7. Keep Build230 GUI exploration documentation/mockups only until owner chooses a direction. If approved later, create a separately scoped implementation build and preserve the stable chat fallback.
8. Update README, Start Here, master handoff, roadmap, per-build status, changelog and test report on the relevant branch as each feature advances. Follow `docs/NOUS_RESEARCH_STANDARDS.md` in every handoff.

### Owner action / blocker

No owner action is needed for the current CI runs. Owner phone acceptance remains required for device-bound encryption migration, backup restore and the eventual APK upgrade. Do not ask the owner to expose keys or signing secrets. The active Firecrawl cancellation reminder is scheduled for Dec 7 (Eastern); it is a reminder only, not a cancellation.

---



## Latest verified CI build — Build219

- **Version:** NOUS 1.10.173 / versionCode 219.
- **Branch:** `feature/build219-combined-openrouter-notification-hardening`; source commit `6ef49505059be0f8c4c23467e53a4df6ce726d2f`.
- **Workflow:** [Run #584](https://github.com/rjmjr69/Nous/actions/runs/47211205534) — SUCCESS.
- **Tests:** 52 suites / 239 tests; zero failures, errors or skips (JUnit XML aggregated from diagnostics artifact).
- **Checks:** source patch validators, idempotency checks, CodeQL workflow, Android Lint, APK build and artifact uploads succeeded.
- **APK:** 46,028,786 bytes (43.90 MiB), debug APK.
- **APK SHA-256:** `119175a9b81432912eebfcfad0da69e1c3fe9db7aa018ae70fa065856f01c1a1`.
- **Artifacts:** APK [15777691947](https://github.com/rjmjr69/Nous/actions/runs/47211205534/artifacts/15777691947) · diagnostics/JUnit [15778875297](https://github.com/rjmjr69/Nous/actions/runs/47211205534/artifacts/15778875297) · patched source [15778880309](https://github.com/rjmjr69/Nous/actions/runs/47211205534/artifacts/15778880309).
- **Scope:** strict OpenRouter tool-batch rejection and 15-minute owner-approved notification reply expiry, including clock-rollback-safe handle invalidation.
- **Device acceptance:** not yet confirmed. Debug signing; do not uninstall existing NOUS if Android reports a signature conflict.

## Active development — Build220

- **Branch:** `feature/build220-restore-navigation-ux`.
- **Target:** NOUS 1.10.174 / versionCode 220.
- **Scope:** show a discovered locked-backup prompt only once per installed version (first launch after install/update), retain manual Restore access in Settings, and keep the primary bottom navigation visible on Chat unless keyboard or explicit chat-focus mode is active.
- **CI:** branch trigger and Build220 patch/validator are being wired; source patch validation and tests are pending.
- **Owner-reported defect:** Build210/Build219 startup restore/import screen reappears after ordinary app relaunch. Root cause candidate is the unconditional `initialLockedVaultJson != null` dialog initialization combined with locked backup discovery when provider keys remain empty. Build220 version-gates the prompt and persists the version handled.
- **Navigation finding:** current source suppresses bottom navigation on Chat via `selectedTab != "Chat"`; Build220 removes that suppression.

# NOUS current engineering handoff — 2026-12-03

## Latest verified build

- **Latest verified APK:** NOUS 1.10.171 / Build217, versionCode 217.
- **Workflow:** [Build217 integrated run #579](https://github.com/rjmjr69/Nous/actions/runs/47176128966) — success.
- **Tests:** 222 passed; zero failures or skips.
- **Checks:** Build214/215/216/217 patch validation and idempotency, APK compilation, CodeQL, advisory Android Lint and all artifact uploads passed.
- **Lint:** 0 fatal findings, 156 warnings (same warning baseline as Build216 #578).
- **APK:** 46,028,786 bytes (43.90 MiB), debug-signed, not release-signed.
- **SHA-256:** `40a5318f8f72b871cff320be94fb9df4a67f2ec9a2a900906827adab8189dd04`.
- **Artifacts:** [Build217 debug APK](https://github.com/rjmjr69/Nous/actions/runs/47176128966/artifacts/15759678766) · [diagnostics and JUnit reports](https://github.com/rjmjr69/Nous/actions/runs/47176128966/artifacts/15761036534) · [patched source archive](https://github.com/rjmjr69/Nous/actions/runs/47176128966/artifacts/15761401276).
- **Device acceptance:** not yet confirmed. The APK is a debug build and may not upgrade an existing installation if its signing certificate differs. Do not uninstall existing NOUS data to resolve a signature conflict; report it first.

## Preserved branches and safe integration

- **Build215:** `feature/build215-tool-loop-coordinator`, head `b552222319dbdb3c0f01306df85812af3b1adbdf`. Run #568 passed 213 tests, CodeQL, Android Lint and artifact upload.
- **Build216:** `feature/build216-free-only-security-hardening`, head `dea581bff66f51fecdb369131a4361dac7ce9248`. Run #578 passed 216 tests and the explicit IPv6 security regression suite.
- **Original Build217:** `feature/build217-notification-owner-session-hardening`, head `653496d1a959b25da1b5bc35b7e36248839933b3`. Preserved unchanged; its run #575 passed 220 tests but used the older Build216 patcher.
- **Integrated Build217:** `feature/build217-integrated-from-build216`, current head `75fae3b64ad89850c108bc072a9842a43f258540`. It was created from Build216 and selectively carries Build217 notification/heartbeat hardening. Run #579 is the authoritative integrated APK.
- Build215 and Build216 contain identical Build215 coordinator, patcher and validator files; no cherry-pick was necessary. Their workflow files differ only in branch-trigger coverage.
- Build215/216 remain divergent (merge base `5e360a729f262bf54174c48be76e1a36a707f2c2`). Build217 is also divergent; do not merge either original Build217 or Build215 wholesale into the integration line.

## Build215 — OpenRouter tool-loop coordinator

- App-owned read-only tool allowlist, owner/guest/session rechecks, untrusted-source labeling, reasoning transcript preservation, exact model pinning, bounded calls/results and cancellation.
- Run #568 passed 213 unit tests, CodeQL, Android Lint and artifact upload.

## Build216 — Free Only and DNS/IPv6 hardening

- Unknown API account billing is UNKNOWN and blocked by Free Only; no static model-name assumption can silently enable billable Gemini/Mistral/Groq/Cerebras/Pollinations routes.
- Source previews resolve once per redirect hop, reject private and special-purpose addresses, disable proxies and pass the validated address set directly to OkHttp.
- Explicit IPv6 regression coverage rejects `2001:2::/48`, `2001:20::/28` and `2620:4f:8000::/48`; public IPv6 literals are normalized before pinning.
- Run #578 passed 216 tests, CodeQL, Android Lint and artifact upload. APK SHA-256: `9a3da1159e2485d711e6a264801aa9ef1a35cfadce99d2422fa8c2c8e6f1263d`.

## Build217 — notification and owner-session privacy

- Bounded, expiring, one-shot notification reply handles; removal/disconnect cleanup; exact active owner-session recheck at the final PendingIntent send boundary; 24-hour pending approval expiry.
- Scheduled heartbeat skips before reading owner rules or notification previews while locked/guest.
- Run #579 passed 222 tests, CodeQL, Android Lint and artifact upload. This integrated candidate retains the Build216 IPv6 controls.

## Build218 — strict OpenRouter tool-batch handling (active)

- Branch: feature/build218-strict-openrouter-tool-batches.
- Target: NOUS 1.10.172 / versionCode 218.
- CI: run #581; all Build214–218 source validators and patch-idempotency checks passed. CodeQL initialization is running; APK compilation and tests are next.
- The parser rejects malformed, duplicated, over-limit, non-contiguous, wrong-type or non-JSON-object tool-call batches as a whole. It no longer truncates arrays, skips malformed entries, clamps stream indexes or silently drops oversized calls.
- The coordinator independently rejects invalid JSON arguments before any handler runs. Full unit tests and artifact verification remain pending.

## Independent quality and security controls

- **CodeRabbit coverage is limited:** PR #5's completed review selected 11 changed workflow, patcher and documentation files; it did not inspect the Kotlin source extracted from the versioned ZIP. PR #4's final review attempt failed because the documentation-only PR was already closed. No full-repository CodeRabbit review has been completed.
- **CodeRabbit permissions are not verified as read-only.** Its GitHub App can post PR review comments/statuses, and its standard integration documentation requests write permissions. Do not enable Autofix or grant Contents: Read & write. Pause further CodeRabbit reviews until the owner confirms the installed permission screen. Independent read-only source review and CI scanning continue meanwhile.
- CodeRabbit's two major OpenRouter findings (reasoning-details transcript preservation and retaining tool schemas after the call budget) plus the aggregate-output budget issue are addressed in the Build215 coordinator patch and regression tests; Build215 run #568 passed.
- Build214's Android Lint baseline had 3 fatal backup-rule findings and 158 warnings. Build216 run #578 now reports zero fatal findings and 156 warnings; Build215 removed redundant Tink keyset exclusions without adding the keyset to backups and hardened the JavaScript-enabled WebViews. See [Android Lint triage](NOUS_ANDROID_LINT_TRIAGE.md).
- Build215 run #568, Build216 run #578 and integrated Build217 run #579 completed CodeQL analysis against the extracted and patched Kotlin/Android source. The code-scanning alert count is not available through the downloaded artifacts; do not interpret scan success as zero alerts.
- The independent source audit found account-billing uncertainty and a DNS-rebinding/TOCTOU gap; Build216 now fails closed on unknown billing and pins validated DNS answers to the actual connection. IPv6 special-purpose exclusions are tested. Remaining findings are tracked in [Build216 security hardening](NOUS_BUILD216_FREE_ONLY_DNS_HARDENING.md).
- Full plan: [NOUS Quality Engineering & Security Roadmap](NOUS_QUALITY_ENGINEERING_ROADMAP.md) · [Security Review Checklist](NOUS_SECURITY_REVIEW_CHECKLIST.md) · [PR template](../.github/pull_request_template.md).

## Owner assistance

No phone-side action is required for the current CI work. The one unresolved account-security check is CodeRabbit: when convenient, open https://github.com/settings/installations, select CodeRabbit, and send a screenshot of its permission list before any further review is run. If Contents is Read & write, uninstall it for a strict no-write policy. This does not block Build215/216 development. Ask for phone-side installation and acceptance only after a successful APK is verified. Never ask the owner to expose API keys, signing secrets or private session tokens in chat.
---

## Build210 device acceptance update — 2026-12-02

Owner installed Build210 and confirmed the upgrade worked. Two failures remain: provider API keys did not import during System Backup restore, and the correct PIN still required a manual Unlock button press. These are confirmed device defects, despite Build210's passing CI tests.

Build211 branch: `feature/build211-restore-keys-pin-autounlock`.
- Encrypted provider key saves now use synchronous persistence and immediate decrypt/read-back validation.
- Restore flow independently reloads the encrypted vault and checks that all restored nonblank credentials are present before claiming credential success.
- Added tests for exact key-map match, missing/changed credentials and blank values.
- PIN behavior is accepted as-is: one manual first unlock on legacy installations, then automatic unlock on subsequent correct entries. No further PIN work planned.
- CI run #448: https://github.com/rjmjr69/Nous/actions/runs/47008308834 — validation pending at handoff update.

Important: first unlock of a legacy installation with no saved PIN-length metadata can still require manual submission; after a successful verification, subsequent entries should auto-submit. If that does not occur on Build211, inspect Compose field event handling separately.

Next after Build211 CI: finish device-feedback fixes, then continue OpenRouter trusted tool execution wiring and persistent agent jobs. Keep owner permissions, guest isolation, paid-route restrictions and independent verification intact.



## 2026-12-02 — Live verification and Build207 research workspace implementation

### Build205 — verified CI/APK result
- **Version:** NOUS 1.10.159 / versionCode 205.
- **Branch:** `feature/guest-agent-foundation`; commit built: `3dd77f74dd4a9c61a2d18eb1ff7dc8feab1c348c`.
- **Workflow:** [Run #422](https://github.com/rjmjr69/Nous/actions/runs/46962357840) — SUCCESS.
- **Tests:** 38 suites; 158 tests; 0 failures; 0 errors; 0 skipped.
- **APK:** 45,881,418 bytes (43.76 MiB); SHA-256 `8bc54cfd94a964d7f9d530dbb3db7c2aa0568dc2cc6b585b88ad79f8e95b5ac9`.
- **Artifacts:** debug APK ID `15648887369`; patched source ID `15649811417`; diagnostics ID `15648557719`.
- **Signing:** APK v2 certificate fingerprint `2583B6C750F65D4FF7EEDEA07C0393CDB7864EBF17623C26DDE8424E9C113A33`.
- **Scope:** optional screen-lock-only App Lock and keyguard-gated screen-off behavior. The CI patch includes App Lock preference and regression tests.
- **Remaining acceptance:** phone-side restore through Android's document picker, phone lock/unlock with the setting enabled/disabled, app switching and guest expiry.

### Build206 — verified CI/APK result
- **Version:** NOUS 1.10.160 / versionCode 206.
- **Branch:** `feature/build206-capability-manager`; commit built: `6c5e91e13c1b8842f2fd10eac66eda17296368bb`.
- **Workflow:** [Run #423](https://github.com/rjmjr69/Nous/actions/runs/46962457381) — SUCCESS.
- **Tests:** 39 suites; 163 tests; 0 failures; 0 errors; 0 skipped.
- **APK:** 45,897,802 bytes (43.77 MiB); SHA-256 `57ec8499253a7f0237f490cef7d8c9057477e78bf47d5619687fdf6d1a81bee5`.
- **Artifacts:** debug APK ID `15647994438`; patched source ID `15649499035`; diagnostics ID `15650310165`.
- **Signing:** APK v2 certificate fingerprint `2583B6C750F65D4FF7EEDEA07C0393CDB7864EBF17623C26DDE8424E9C113A33`, identical to Build205. This confirms development-signature continuity between those two APKs.
- **Scope limitation:** CapabilityManager is a typed catalog, deterministic gap analyzer and proposal model. It does not install modules, grant permissions, or execute arbitrary tools.
- **Remaining acceptance:** owner/device review of the new capability model and the Build205 App Lock behavior.

### Build207 — Research & Engineering Workspace (implementation in progress)
- **Branch:** `feature/build207-research-workspace`, created from the verified Build206 branch; Build205 and Build206 branches remain unchanged.
- **Target:** NOUS 1.10.161 / versionCode 207.
- Adds an owner-facing Research tab, bounded project/task/source-evidence records, explicit evidence review states, and a prompt handoff into chat.
- Persists project data locally in app-private SharedPreferences and adds that preference file to the existing encrypted System Backup/restore allowlist.
- The workspace warns users not to store passwords, API keys or private tokens; local workspace preferences are not encrypted by this feature.
- The workspace records evidence but does not claim to fetch, validate or independently verify source URLs. It does not execute generated code or activate add-ons.
- Existing `LocalCodeSandbox` was inspected: it supports constrained math, JSON formatting, hashing/encoding and statistics—not arbitrary Kotlin/Python execution. Existing task execution and capability registry remain separate and are not represented as an autonomous research runner.
- Patch script was locally syntax-checked and applied twice to a clean Build206 source snapshot; the second application made no duplicate UI, backup or version edits. This is patcher verification only; Gradle compilation, tests and APK production remain pending CI.


## Immediate Build207 next steps
1. Complete CI integration on `feature/build207-research-workspace`; run the full Gradle compile and unit-test suite.
2. If CI fails, inspect the failing job/log and correct only the Build207 branch; rerun until successful.
3. Inspect JUnit XML, APK metadata, source archive and APK v2 signing certificate; compare with Build205/206 certificate fingerprint.
4. Update Build207 history/changelog/handoff with exact run, test count, APK size, SHA-256 and artifact IDs.
5. Ask the owner only for the required phone-side install and Research/App Lock/backup acceptance tests.
6. Continue the next safe roadmap work while device acceptance is pending; do not merge or overwrite the Build205/206 branches.

**Current repository branch:** `feature/build207-research-workspace`. **Parent:** Build206 commit `6c5e91e13c1b8842f2fd10eac66eda17296368bb`. Build207 CI has not yet run at the time of this handoff update.


### Build207 first CI attempt — run #424 (diagnosis and correction)
- **Run:** [#424](https://github.com/rjmjr69/Nous/actions/runs/46983276163), commit `a1037b4990cc4b843bcf0a9a16042625ad3916ef`.
- **Compilation:** `assembleDebug` succeeded for NOUS 1.10.161 / versionCode 207.
- **APK produced:** 45,946,954 bytes (43.82 MiB); SHA-256 `2ec3e02f31e0b2641b4f57fc3b9d80de1f984dadea94f0abce7d6340ac06d4b1`; artifact ID `15660003698`.
- **Signing:** APK v2 SHA-1 `CF:28:33:3A:F4:82:90:8E:51:61:C6:B9:3B:19:D9:A9:07:9B:2B:C8`; SHA-256 `25:83:B6:C7:50:F6:5D:4F:F7:EE:DE:A0:7C:03:93:CD:B7:86:4E:BF:17:62:3C:26:DD:E8:42:4E:9C:11:3A:33`, matching Build205/206 development signing.
- **Tests:** 170 completed; 169 passed; 1 failed; 0 errors; 0 skipped. The six ResearchWorkspacePolicy tests passed. ResearchWorkspaceStoreTest failed at Robolectric test-class initialization, before its three test methods ran.
- **Exact cause:** Robolectric 4.14.1 supports through API 35, while the app manifest targetSdkVersion is 37: `Package targetSdkVersion=37 > maxSdkVersion=35`. This is a test-runner compatibility problem, not an Android compilation failure or a failing store assertion.
- **Correction:** remove Robolectric from this test and provide a small in-memory implementation of the SharedPreferences interface. This tests the JSON persistence contract without lowering the app target SDK, upgrading a test dependency, or introducing new dependencies.
- **Artifacts:** diagnostics ID `15658629370`; patched source ID `15659783714`; APK ID `15660003698`.
- **Status:** Build207 is not complete. APK exists, but the CI test gate failed. Corrected tests are committed separately and must pass in the next run before the APK is offered for phone installation.


## Immediate action after run #424

The Build207 debug APK exists, but it must not be offered as a verified install because the CI test gate failed. The failure was precisely identified as Robolectric 4.14.1's SDK 35 ceiling versus app targetSdk 37. The new StoreTest uses an in-memory SharedPreferences fake and avoids Robolectric entirely. Run #425 must confirm all 172 expected tests pass, then re-check APK metadata/signature and update this handoff again. No owner action is needed for this test fix.


### Build207 — CI, test suite and debug APK verified (run #425)
- **Version:** NOUS 1.10.161 / versionCode 207.
- **Branch:** feature/build207-research-workspace.
- **Commit built:** `1debccbbfe3fe7a0f177e87ce5b2b2f09efe59e9`.
- **Workflow:** [Run #425](https://github.com/rjmjr69/Nous/actions/runs/46984617793) — SUCCESS.
- **Build:** Android `assembleDebug` succeeded; unit-test task succeeded.
- **Tests:** 41 suites; 172 tests; 0 failures; 0 errors; 0 skipped.
- **APK:** 45,946,954 bytes (43.82 MiB); SHA-256 `2ec3e02f31e0b2641b4f57fc3b9d80de1f984dadea94f0abce7d6340ac06d4b1`.
- **Artifacts:** debug APK ID `15661314113`; patched source ID `15661915608`; diagnostics ID `15662190447`; original source archive ID `15659814056`.
- **Signing:** APK v2 SHA-1 `CF:28:33:3A:F4:82:90:8E:51:61:C6:B9:3B:19:D9:A9:07:9B:2B:C8`; SHA-256 `25:83:B6:C7:50:F6:5D:4F:F7:EE:DE:A0:7C:03:93:CD:B7:86:4E:BF:17:62:3C:26:DD:E8:42:4E:9C:11:3A:33`. Both match Build205 and Build206, so the development signing identity is continuous.
- **Size comparison:** Build206 was 45,897,802 bytes; Build207 is +49,152 bytes (+48 KiB), with no new runtime dependency.
- **Correction history:** Run #424 had a test-only Robolectric initialization mismatch (API 35 maximum vs targetSdk 37). Run #425 replaced that test runner dependency with an in-memory SharedPreferences fake and passed all 172 tests. The app target SDK was not downgraded.
- **Remaining acceptance:** owner phone install and functional checks for Research navigation, create/save/reopen, source links, chat handoff, guest isolation and encrypted backup/restore. CI success is not phone testing.


## Next required owner action

Install the Build207 debug APK from the run #425 artifact and perform the phone acceptance checklist: (1) Research tab visible in owner mode and unavailable in guest mode; (2) create a project, task and source, close/reopen NOUS and confirm persistence; (3) open a saved source and use Continue in chat; (4) export encrypted System Backup and verify research records are restored; (5) verify Build205 App Lock still ignores document-picker/app-switch transitions and only responds to the configured phone-lock behavior. The development certificate matches Build205/206, so Build207 should install as an in-place update over those debug builds.

Do not call Build207 release-ready: this is a debug APK, and no phone test or release-signing step has occurred.


## 2026-12-02 — Current handoff superseding earlier Build207-only status

**Current branch:** `feature/build208-research-source-intelligence`. Build207 remains the last CI-verified APK: NOUS 1.10.161, run #425, 172 tests, APK SHA-256 `2ec3e02f31e0b2641b4f57fc3b9d80de1f984dadea94f0abce7d6340ac06d4b1`. Owner phone acceptance remains pending.

**Build208 target:** NOUS 1.10.162 / code 208. The new Research evidence action fetches a bounded preview only when the owner taps Fetch preview. It stores requested/final URL, retrieval timestamp, excerpt, excerpt SHA-256 and retrieval state. It uses manual redirects with per-hop private/local destination checks, caps response bytes at 1 MiB and preserves the distinction between retrieval and owner review. Existing Build207 JSON records migrate with empty retrieval metadata. No new runtime dependency or background service is introduced.

**Validation:** patcher syntax and two-pass idempotency passed locally against a clean Build207 source archive. The local Gradle wrapper could not fetch Gradle 9.3.1 because `services.gradle.org` DNS/network resolution failed. Therefore Build208 has not yet been compiled, unit-tested or packaged. The new GitHub Actions branch trigger and patch step are included; CI is the next authoritative validation gate.

**New ChatGPT benchmark research:** OpenAI's December 2 Dots announcement highlights persistent responsibilities, proactive monitoring, task activity visibility, connected apps, multiple access channels and delegation. These are product-design references only. The owner's current ChatGPT Free plan is not listed among Dots eligible plans; NOUS remains free-first and must not depend on Dots or paid cloud infrastructure. See `NOUS_CHATGPT_DOTS_RESEARCH.md`.

**Next engineering actions:** inspect Build208 workflow, run CI, inspect failing logs rather than guessing, fix only the Build208 branch, then verify JUnit XML, APK hash/size/signature and source archive. Continue OpenRouter, Gmail/Drive and Android capability tracks in parallel. Do not merge or overwrite Build205/206 branches. Device installation/acceptance remains an owner-only step.


### Build208 live CI status — 2026-12-02

Workflow [run #426](https://github.com/rjmjr69/Nous/actions/runs/46991301735), triggered by source/CI commit `d9130fc1489a1326aaa7ac3b0740b4507ac442f3`, has successfully applied the Build208 patch, recognized NOUS 1.10.162 / code 208 and completed Java/Gradle setup. At the time of this note, `assembleDebug` / unit tests are still running; no result or APK is claimed yet. Later commits on this branch are documentation-only and do not alter the source built by run #426.

A further source audit for the Dots benchmark found that NOUS already has WorkManager 2.12.0 and an opt-in `NousHeartbeatWorker`, but the heartbeat only queues approval drafts. The agent task state machine and approval grants are process-local. See `NOUS_PERSISTENT_AGENT_JOBS_RESEARCH.md`; this informs a later Build209 durable job store/activity center rather than duplicating the existing scheduler.


## Build208 final CI handoff — run #426

**Verified:** NOUS 1.10.162 / versionCode 208, [GitHub Actions run #426](https://github.com/rjmjr69/Nous/actions/runs/46991301735), source commit `d9130fc1489a1326aaa7ac3b0740b4507ac442f3`. Gradle build and unit tests succeeded. JUnit XML independently totals **42 suites / 175 tests / 0 failures / 0 errors / 0 skipped**.

**APK:** 45,963,338 bytes (43.83 MiB), SHA-256 `f4af3226a9bfbcd3c70f8704be45e0c4949e461cb52850142215aa1879409801`. APK v2 certificate SHA-1 `CF:28:33:3A:F4:82:90:8E:51:61:C6:B9:3B:19:D9:A9:07:9B:2B:C8`; SHA-256 `25:83:B6:C7:50:F6:5D:4F:F7:EE:DE:A0:7C:03:93:CD:B7:86:4E:BF:17:62:3C:26:DD:E8:42:4E:9C:11:3A:33`. Both match Build205/206/207. Build208 is +16 KiB versus Build207 and introduces no runtime dependency.

**Artifacts:** APK `15665181032`; patched source `15664607925`; diagnostics/JUnit reports `15664573010`; source archive `15663219106`.

**Device acceptance remains outstanding:** install as an in-place debug update; create a source record; tap Fetch preview; confirm title/excerpt/final URL/retrieval time/excerpt hash; confirm status remains UNREVIEWED; test offline/failure behavior; restart and verify persistence; test backup/restore. This remains a debug build, not release-signed.

**Next engineering milestone:** Build209 Persistent Agent Job Center. Reuse WorkManager 2.12.0 and the existing opt-in heartbeat. Audit confirms the heartbeat queues drafts only; AgentTaskStateMachine is in-memory and approval grants are process-local. Add durable job state/event history, checkpointed bounded steps, fresh approvals after restart, and an activity center. See `NOUS_PERSISTENT_AGENT_JOBS_RESEARCH.md`.


## Build209 active handoff — OpenRouter tool-call protocol

**Branch:** `feature/build209-openrouter-tool-calling`; source commit `61f0190f9e717f917ef83a5d8877372a2e8e0847`; target NOUS 1.10.163 / code 209. GitHub Actions run #427 has started; compile/test/APK result is pending.

Build209 adds provider tool definitions (empty by default), a structured ProviderToolCall representation, bounded parsing of OpenRouter non-stream and SSE tool calls, stream-router propagation including tool-only responses, and model capability detection from fresh `supported_parameters`. Only client-defined function tools are supported; definitions are routed only to OpenRouter models whose catalog advertises tool support. Calls are sequential (`parallel_tool_calls=false`), max 8 per response, max 16 KiB arguments. Non-stream tool requests fail explicitly. No server-hosted OpenRouter tools are enabled, no tools are executed by the app yet, and no UI currently passes tool definitions. This is protocol groundwork, not a claim that NOUS can execute tools end-to-end.

Build209 tests cover message tool-call parsing, SSE delta accumulation, function-schema validation/uniqueness, function-tool payload shape and catalog capability detection. Expected +5 tests over Build208 (175 → 180) if all pass; CI is authoritative.

**Next:** Build210 wires the app-owned typed registry and a constrained read-only tool loop into chat, with proper tool-result message roles, owner-session/guest isolation and approvals for writes. Build211 then persists jobs and adds the activity center using existing WorkManager. See `NOUS_OPENROUTER_TOOL_CALLING_DESIGN.md` and `NOUS_PERSISTENT_AGENT_JOBS_RESEARCH.md`.

## Current handoff — 2026-12-03

### Build211 verified
- NOUS 1.10.165 / versionCode 211; branch `feature/build211-restore-keys-pin-autounlock`.
- GitHub Actions [run #448](https://github.com/rjmjr69/Nous/actions/runs/47008308834) succeeded.
- 45 suites / 185 tests; zero failures, errors or skipped tests.
- APK: 45,979,722 bytes; SHA-256 `12091aaae17a6b502c57f93d93dcb6d0e1607c9d1f424d527b33b4cc839946c5`; artifact 15673432828.
- Download delivered to owner. The API-key restore behavior still requires real-device confirmation. PIN first-unlock behavior is accepted; do not revisit absent a regression.

### Build212 CI/APK verification completed successfully; owner phone restore acceptance remains pending.nch: `feature/build212-credential-restore-roundtrip`; target NOUS 1.10.166 / versionCode 212.
- Adds durable encrypted linked-account credential writes, post-restore linked-account read-back verification, and Robolectric encrypted backup round-trip/wrong-passphrase tests with dummy keys only.
- CI run #451: https://github.com/rjmjr69/Nous/actions/runs/47011134722.

### Next engineering priorities
1. Complete and inspect Build212 CI and its new tests; download and hash the APK only after success.
2. Owner phone retest: restore a copy of a backup containing API keys; verify provider IDs/keys appear without exposing key values. Keep original backup and keys safe.
3. Continue OpenRouter trusted tool execution: wire advertised client tools to the app-owned AgentToolRegistry/AgentTaskExecutor, preserve guest isolation and owner session binding, enforce paid-route/Free Only policy, and require approval for consequential writes.
4. Continue durable Agent Job Center using WorkManager and bounded local JSON state; approval grants remain process-local and must be renewed after restart.

## Current handoff — 2026-12-03 (Build212 verified)

### Latest verified APK
- **NOUS 1.10.166 / Build212 / versionCode 212**.
- Branch: feature/build212-credential-restore-roundtrip.
- Workflow [run #451](https://github.com/rjmjr69/Nous/actions/runs/47011134722) — SUCCESS; source SHA f7e70a8c39cd46c6929164e07ac4d55bac945cb1.
- Tests: 46 suites / 187 tests; zero failures, errors or skipped.
- APK: 45,979,722 bytes; SHA-256 `821c832d18d4526df8f23b5fa002089b7c57c4a3bb51da7125a72127bedff51a`.
- APK artifact 15674259019; diagnostics 15674986310; patched source 15674139199.
- Download: [NOUS Build212 APK](https://github.com/rjmjr69/Nous/actions/runs/47011134722/artifacts/15674259019).

### What Build212 changes
- Provider API-key encrypted storage remains synchronous and read-back verified from Build211.
- Linked-account credentials now use synchronous encrypted persistence and immediate decrypt/read-back verification.
- Restore independently verifies provider API-key values and linked-account IDs before credential success can be reported.
- Added two cryptographic backup regression tests using synthetic test credentials only: successful credential round-trip and incorrect-passphrase rejection.

### Required owner phone test
Install Build212 as an upgrade. Use a COPY of the existing encrypted System Backup, select the API keys/linked accounts category, restore with its passphrase, and check that the configured providers/accounts appear. Do not delete the old backup or manually expose/copy API key values. Report the exact success or error text; a screenshot of the restore result is useful, but must not show any secrets.

### Next engineering priorities
1. Await and record owner device acceptance of Build212 backup restore.
2. Implement Build213 owner-session ID binding and app-owned trusted read-only tool runtime; follow docs/NOUS_OPENROUTER_RUNTIME_WIRING_AUDIT.md.
3. Implement the OpenRouter tool-call transcript loop only after the app-owned tool registry, owner session binding, guest gate and bounded result handling are tested.
4. Continue durable Agent Job Center with WorkManager and bounded local state. Approval grants remain process-local and require fresh owner approval after restart.

## Build213 active engineering handoff — 2026-12-03

- Branch: feature/build213-trusted-tool-runtime; target NOUS 1.10.167 / versionCode 213.
- Current CI run #455: https://github.com/rjmjr69/Nous/actions/runs/47012186423.
- Adds random opaque owner-session IDs bound to the current authenticated session and cleared on lock; strict app-owned function-schema generation; runtime composition of registry, approval manager, plan validator and executor; two read-only tools (bounded public search and safe source preview).
- The runtime is instantiated by MainActivity but is not yet connected to the OpenRouter chat tool-call loop. No model-requested tool is executed in chat yet.
- Build214 is planned for the bounded transcript/tool-result loop, visible progress and cancellation. External writes remain disabled until exact-action owner approval UI is implemented.

### Build213 CI retry update — 2026-12-03

- Run #455 failed one new schema test because the test expected required argument insertion order; production schema intentionally sorts keys. The test now expects deterministic alphabetical order.
- Run #456 was cancelled by CI concurrency while the follow-up workflow file change triggered the newer run.
- Run #457 is currently running: https://github.com/rjmjr69/Nous/actions/runs/47014268348.
- Build212 remains the latest verified APK. Do not install the failed-run Build213 APK artifact.

### Build214 design

The bounded OpenRouter chat tool-call loop is specified in `docs/NOUS_BUILD214_OPENROUTER_CHAT_TOOL_LOOP.md`. Key requirements: backward-compatible ChatMessage transcript roles; proper assistant tool_calls/tool result serialization; exact route supportsTools gating; max two rounds/four calls; strict JSON/size limits; owner-session and guest rechecks immediately before each execution; trusted registry/plan executor; independent provenance-aware result verification; cancellation and visible progress. If no eligible tool-capable model exists, ordinary provider routing must still work. No external writes.

### Build213 final verified result — 2026-12-03

- NOUS 1.10.167 / versionCode 213; CI run #457 SUCCESS: https://github.com/rjmjr69/Nous/actions/runs/47014268348.
- Tested source SHA: `5817f74951f0dda903dd913857fe62989e09de6d`.
- 47 suites / 190 tests; 0 failures/errors/skips.
- APK artifact 15675078572; size 45,996,106 bytes; SHA-256 `fa1461585ea654f416f0b5d9c47c3d7ff1c70661d7f6f1226863e4b2cba0ccc8`.
- Verified APK download available as NOUS-Build213.apk in the current conversation.
- Device acceptance remains pending for the Build212 backup restore and Build213 owner/guest read-only tool controls.

### Build214 current implementation

Branch: `feature/build214-openrouter-chat-tool-loop`. The patch now adds assistant tool-call/tool result transcript serialization, bounded recent-history handling, app-owned read-only call execution via the plan validator/executor, owner-session/guest rechecks, capability preflight and a bounded two-round/four-call chat loop. Run #458 is the first validation attempt; later queued commits tighten four-call parser limits, duplicate IDs and aggregate result size. Do not call Build214 complete until the final queued run passes and its APK is verified.

### Build214 compile correction

Build214 run #458 failed at Kotlin compile because the new transcript/runtime symbols were not imported in MainActivity and NousAgentToolRuntime. The missing imports are now included in the patcher. Additional queued corrections enforce a four-call parser cap, unique per-turn call IDs, aggregate result-output bounds and OpenRouter-only routing after a tool transcript has begun. Latest queued CI run #462: https://github.com/rjmjr69/Nous/actions/runs/47015760111. Build213 remains latest verified APK.


## Current handoff — 2026-12-03 (Build214 CI verified)

### Latest verified APK
- **NOUS 1.10.168 / Build214 / versionCode 214**.
- Branch: `feature/build214-openrouter-chat-tool-loop`.
- Workflow [run #463](https://github.com/rjmjr69/Nous/actions/runs/47036046238) — SUCCESS.
- Tests: 48 suites / 194 tests; zero failures, errors or skipped.
- APK size: 45,996,106 bytes (43.87 MiB).
- APK SHA-256: `92dea4f805e034cf579d9848aac98bf373a19be44c2a4d80b271555fb97d7b89`.
- APK artifact: `15685443730`; diagnostics `15685289122`; patched source `15686094455`.
- APK signing certificate SHA-256: `2583B6C750F65D4FF7EEDEA07C0393CDB7864EBF17623C26DDE8424E9C113A33`, matching Build205–213.
- Download: [NOUS Build214 APK](https://github.com/rjmjr69/Nous/actions/runs/47036046238/artifacts/15685443730).

### Build214 feature boundary
The chat loop now connects OpenRouter client tool calls to NOUS's app-owned runtime. It is limited to two read-only research tools, bounded tool rounds/calls/output, owner-session/guest checks, capability metadata, progress/cancellation and structured transcript messages. It does not enable email, messaging, file writes, purchases, destructive actions or Android device control.

### Required owner phone acceptance
Install the Build214 debug APK as an upgrade and test:
1. OpenRouter model with client tool support: ask a question requiring a public search, then inspect source-preview behavior.
2. Confirm visible progress and actual provider/model attribution.
3. Switch to guest mode and confirm tools are unavailable.
4. Cancel a tool request and confirm it does not resume.
5. Select a model without tool support and confirm normal chat still works.
6. Confirm Free Only / paid-provider settings were not changed.

Do not expose API keys or other secrets in screenshots or messages. Keep the existing backup intact.

### Next engineering priorities — proceed while phone acceptance is pending
1. Add a generated-source sanity check for patcher output and verify patch idempotency on clean source snapshots.
2. Add Android Lint in advisory mode, capture the report, then triage existing warnings before making new high-confidence findings blocking.
3. Prepare CodeQL for actual extracted Kotlin/Java source; do not claim ZIP metadata scanning is source analysis.
4. Add dependency inventory/SBOM and vulnerability scanning after manifests/lockfiles are discoverable to the CI tools.
5. Continue the durable Agent Job Center design/implementation using existing WorkManager and the owner-approved execution model.
6. Evaluate either SonarQube or Qodana first; do not install both or incur recurring costs without explicit owner approval.

## Build221 — planned assistant availability foundation

- The owner approved implementing a reliable, low-battery assistant availability experience.
- Existing WorkManager heartbeat is opt-in and disabled by default; it supports 15–720 minute intervals, skips when the owner session is inactive, and queues approval drafts rather than executing external actions.
- Build221 will focus on durable task resumption, status transparency, event-driven triggers, and narrowly scoped foreground execution only for genuinely long-running owner-started tasks. No permanent always-on foreground service or network polling.
- See [Build221 Assistant Availability](NOUS_BUILD221_ASSISTANT_AVAILABILITY.md).


## Latest verified CI build — Build220 (2026-12-03)

- **Version:** NOUS 1.10.174 / versionCode 220.
- **Branch:** `feature/build220-restore-navigation-ux`; workflow built source SHA `3bacf2545cab317879c300915e0ff6bd6c9fc5c2`.
- **Workflow:** [Run #585](https://github.com/rjmjr69/Nous/actions/runs/47213132649) — SUCCESS.
- **Tests:** 52 suites / 245 tests; 0 failures, 0 errors, 0 skipped.
- **CodeQL:** analysis completed successfully. Do not infer zero alerts from workflow success.
- **Android Lint:** 157 advisory warnings, zero fatal findings.
- **APK:** 46,028,786 bytes (43.90 MiB); SHA-256 `09dd06148013ef94e69e86d9274366766ab8bad3757a2e8becacb90f24193cff`; debug-signed.
- **Artifacts:** APK [15777946993](https://github.com/rjmjr69/Nous/actions/runs/47213132649/artifacts/15777946993) · diagnostics/JUnit/Lint [15778896665](https://github.com/rjmjr69/Nous/actions/runs/47213132649/artifacts/15778896665) · source [15779071591](https://github.com/rjmjr69/Nous/actions/runs/47213132649/artifacts/15779071591).
- **Phone acceptance:** pending. Specifically test restore prompt once on first install/update, no repeat on ordinary relaunch, manual Restore from Settings, and visible Chat navigation. If Android reports a signature conflict, do not uninstall the existing app.
- **Next engineering phase:** Build221 assistant availability and durable task resumption, documented in `NOUS_BUILD221_ASSISTANT_AVAILABILITY.md`. This will preserve safe progress but never persist reusable owner approvals or keep a permanent background service alive.


## Current development branch — Build221

- Branch: `feature/build221-durable-task-checkpoints`, based on verified Build220.
- Target: 1.10.175 / versionCode 221.
- First-stage implementation adds Tink/Android-Keystore-encrypted task checkpoints and records verified step IDs at executor state transitions.
- Process restart converts all active/approval states to `INTERRUPTED_NEEDS_REVIEW`; no auto-resume, no persisted approvals, credentials, owner-session IDs, arguments or tool outputs.
- Patch and static/idempotency validator are integrated into CI; build/test/CodeQL/Lint/APK results are pending.
- Local patch application and validator passed twice against the exact Build220 source archive. Local Gradle execution could not run because this environment cannot resolve `services.gradle.org`; GitHub Actions is the authoritative build/test check.
- Phone acceptance and WorkManager/UI integration remain later steps. Do not call Build221 installable until its artifact is independently inspected.


# Authoritative development handoff — 2026-12-04

This section supersedes earlier historical checkpoints above. Preserve the older sections as build history; use this section for the current working state.

## Latest verified build — Build224

- **Version:** NOUS 1.10.178 / versionCode 224.
- **Branch:** `feature/build224-durable-agent-jobs`; tested source head `9d8fa21882b1c108d31f38c358adc556c46a6c14`.
- **Workflow:** [Run #597](https://github.com/rjmjr69/Nous/actions/runs/47254632197) — SUCCESS.
- **Tests:** 268 passed, zero failures, zero errors, zero skipped.
- **Checks:** CodeQL and Android Lint completed; Lint reported 159 advisory warnings. Workflow success is not proof of zero CodeQL alerts.
- **APK:** 46,077,938 bytes (43.94 MiB); SHA-256 `1cba18e941e986e4d6d91b7fd5b1cb79008b62d43ab33459660817120dcd1d0b`.
- **Artifacts:** APK [15803234150](https://github.com/rjmjr69/Nous/actions/runs/47254632197/artifacts/15803234150) · diagnostics [15803373953](https://github.com/rjmjr69/Nous/actions/runs/47254632197/artifacts/15803373953) · patched source [15802064304](https://github.com/rjmjr69/Nous/actions/runs/47254632197/artifacts/15802064304).
- **Phone acceptance:** still pending. This is a debug APK. Do not uninstall an existing install if Android reports a signature conflict.

## Active follow-on — Build225 job-store integrity

- **Branch:** `feature/build225-agent-job-store-integrity`.
- **Target:** NOUS 1.10.179 / versionCode 225.
- **Defect:** Build224's bounded store silently retained only the newest 20 jobs, which could discard a still-queued or active job.
- **Test-first evidence:** run #598 ([workflow](https://github.com/rjmjr69/Nous/actions/runs/47257129697)) failed exactly the new regression test: 268 tests completed, one failure, `capacityLimitRejectsOverflowWithoutEvictingExistingJobs`. This confirmed the bug.
- **Correction:** Build225 now rejects overflow before writing, preserves all existing records and retains explicit terminal-job deletion. The Build225 patcher and validator passed; the Build224 test asset was restored and the changed test is kept under `ci/build225`.
- **Current CI:** [Run #601](https://github.com/rjmjr69/Nous/actions/runs/47258026844) — SUCCESS. 268 tests passed; CodeQL and Android Lint completed (159 advisory warnings). APK SHA-256: `07057e2fc198cc874404ca07919d8b133bdc8177207ae785aaa35d5426df64e3`. APK, patched source and diagnostics uploads completed to the three Build225 paths in Dropbox. See [NOUS_BUILD225_STATUS.md](NOUS_BUILD225_STATUS.md) for exact artifact IDs, paths and verification.
- Runs #599 and #600 were cancelled by subsequent commits; they are not failed builds.

## Research and next engineering priority — Build226

- Full research memo: [NOUS_AGENT_RESEARCH_FINDINGS_DEC2026.md](NOUS_AGENT_RESEARCH_FINDINGS_DEC2026.md).
- Key security direction: authorization is derived only from owner intent; app content and tool output remain untrusted; read access is not disclosure permission; host-observed effects determine completion; generated add-ons use the same host admission boundary as downloaded add-ons.
- **OpenRouter is the next major feature track.** Build224 already contains a model catalog, usage ledger, tool-call parser/coordinator and actual-provider/model diagnostics. The remaining gap is endpoint-level routing: current Free Only classifies model-level prices and does not send provider-level allowlists or price ceilings. Build226 should use authenticated `/models/user` when available, inspect per-model endpoints, allow only verified zero-priced endpoint tags, send `provider.only`, `allow_fallbacks: false`, `require_parameters: true` and zero `max_price` ceilings in Free Only, and fail closed when pricing is unknown.
- Preserve the separate Build206 capability manager, Build207/208 research workspace/source intelligence, Build209/214/215 OpenRouter protocol/tool-loop, Build210/212 backup/restore, and Build216/217 security-hardening branches. Do not merge or overwrite without branch reconciliation.
- Build225 is now CI-verified; create Build226 from the verified Build225 line. Research Workspace encryption migration and capability-aware task-intake integration remain independent follow-on tracks.

## Research-tool status and reminder

- Firecrawl and Scite are available and have been exercised on primary documentation and research papers. Current Firecrawl balance: 1,026 credits against a 1,000-credit plan allocation.
- Scite reports 238 of 250 trial uses remaining, pay-as-you-go disabled and estimated cost $0; its trial status resets 11 December 2026.
- Superpowers development skills are available and test-first/verification practices are being applied.
- Context7 still reports as not installed in the current connected-tool registry, despite the installation attempt; do not claim it was tested. Firecrawl developer documentation search is being used for current API references.
- Firecrawl cancellation reminder is scheduled for **9 December 2026, 9:00 a.m. Eastern**, ahead of the seven-day deadline.

## Operating requirements

- One active writer per branch. Parallel work uses separate branches.
- Keep source commits and documentation-only commits clearly distinguished; a CI result proves only the exact source head tested.
- Never claim a build, merge, Dropbox upload or device acceptance unless independently confirmed.
- Workers may wake and update job state; they do not approve actions or act as owner.
- Paid provider usage requires explicit owner authorization. Free Only must be enforced at provider-endpoint level, not only by model labels.

## Build227 continuation — December 4, 2026

- New independent branch: feature/build227-action-provenance-envelope, based on verified Build225 rather than unfinished Build226.
- Target: NOUS 1.10.181 / versionCode 227.
- Feature: host-generated Action Provenance and Authorization Envelope, verified-output provenance ledger, exact approval binding, owner/guest/paid-use policy checks and task-finally cleanup.
- 31 targeted local regression tests passed; patch SHA-256 is 788847483acd4bf8c81890976a02ba4db867c6b8710c75f9033f523a7edaff3d; zero-fuzz apply, idempotency and static validator passed.
- Full Android CI has not yet been confirmed. Build227 is not yet CI-verified or phone-tested.
- Known limitations: no new external-write handler or approval screen; provenance covers selected verified tool outputs only; exact-value matching does not detect every paraphrase; this is not an OS-enforced executable add-on sandbox.
- Required next: trigger/inspect full CI, fix compile/test issues, archive APK/source/diagnostics to Dropbox, then build a host-owned approval review UI and broaden provenance coverage.
- Mandatory persistent research protocol: docs/NOUS_RESEARCH_STANDARDS.md. Research report: docs/NOUS_RESEARCH_REPORT_MOBILE_AGENT_SECURITY_2026-12-03.md.


## Persistent research standard and December 4 findings

Every future chat must read the canonical project-wide research standard: https://github.com/rjmjr69/Nous/blob/main/docs/NOUS_RESEARCH_STANDARDS.md. New primary research on mobile agent permission over-granting, accessibility-layer injection, screen-perception attacks, ADB shell injection and trajectory verification is documented at https://github.com/rjmjr69/Nous/blob/main/docs/NOUS_RESEARCH_REPORT_AGENT_SECURITY_AND_DEVICE_TRUST_2026-12-04.md. The report includes source limitations and community/field evidence.


## Build229 continuation

Branch feature/build229-intent-observation-boundary was created from the CI-verified Build227 source. Target 1.10.183 / code 229. It is design-only; no runtime source changes or APK are claimed. First audit the actual Build227 source for task-intake/plan lifecycle, provenance ledger, action envelope and command/shell entry points. Then write failing tests before implementation. Scope: immutable host-owned task intent, untrusted observation provenance, exact action binding and production no-shell static guard. See docs/NOUS_BUILD229_INTENT_OBSERVATION_BOUNDARY_DESIGN.md and BUILD229_TEST_PLAN.md. Read the canonical research standard and report on main before code work.


Security architecture references on the canonical main branch: docs/NOUS_ADDON_SECURITY_MODEL.md, docs/NOUS_AGENT_EXECUTION_DESIGN.md and docs/NOUS_SECURITY_REVIEW_CHECKLIST.md. These include the December 4 requirements for untrusted observations, immutable task intent, permission necessity, no model-facing shell and trajectory verification.

## Build229 trusted intent continuation — December 4, 2026

- Branch: feature/build229-intent-observation-boundary.
- Target: NOUS 1.10.183 / versionCode 229; baseline verified Build227.
- Host-created intent lock binds original user request, host task ID and owner session. Goal drift is blocked before tool execution.
- Latest user turn is carried through the OpenRouter chat tool loop into the trusted runtime.
- Observation ledger stores source metadata, hashes and parent lineage only; external sources default to untrusted; model summaries cannot upgrade trust.
- Run #639 failed compile due missing observation ledger property and escaped newline. Patcher corrected at 4be88ec80b7252f6d22fdc74451a468852c90ae3. Run #653 pending.
- No CI/device verification claim until all gates pass.
- Mandatory research protocol: docs/NOUS_RESEARCH_STANDARDS.md.

## 9. AndroidX API and dependency compatibility check — December 4

Context7 retrieved current AndroidX Compose reference documentation; Firecrawl read the official Compose Material3 Adaptive release notes and BOM mapping.

**Current app baseline:** the verified Build233 source uses Compose BOM 2024.12.01 and Material3. The app does not currently declare the separate Material3 Adaptive artifacts.

**Current adaptive API facts:**
- androidx.compose.material3.adaptive:adaptive 1.3.0 is stable (released August 12, 2026); the release page was updated October 7, 2026.
- currentWindowAdaptiveInfoV2() is the current API and supports large/extra-large window classes by default. The old currentWindowAdaptiveInfo() is deprecated in 1.3.0.
- ListDetailPaneScaffold, SupportingPaneScaffold and navigable variants provide ready-made multi-pane behavior and predictive-back integration.
- Material3 Adaptive 1.3.0 is mapped to current Compose BOM 2026.11.01. The existing app BOM is 2024.12.01, so adding 1.3.0 is not a safe drop-in dependency. It would require a deliberate Compose/Material3 compatibility upgrade and regression test pass.
- The adaptive APIs are valuable for future tablet/foldable layouts, but NOUS's immediate target is a phone-first, single-column chat shell. A multi-pane library would add unnecessary dependency and migration risk for the present mockup.

**Implementation recommendation:**
1. Keep the existing Material3 dependency set for the first phone-first GUI iteration; build the contextual action shelf and owner-controlled adaptation state using existing Compose primitives.
2. Preserve a stable chat/composer region and stable semantics IDs; do not add a multi-pane dependency just to animate shortcuts.
3. Before tablet/foldable support, upgrade Compose BOM and Material3 in a dedicated branch, add the stable Adaptive 1.3.x artifacts, then use currentWindowAdaptiveInfoV2 and pane scaffolds with full accessibility/navigation tests.
4. Use Android launcher dynamic shortcuts only for a small number of stable, high-value owner actions (Android guidance typically recommends up to four). In-app contextual actions are a separate feature; do not flood the launcher with every adaptive suggestion.
5. Do not update an existing launcher shortcut if its meaning changes. Use a new shortcut when the semantic action changes.

Official references:
- Compose Material3 Adaptive release notes: https://developer.android.com/jetpack/androidx/releases/compose-material3-adaptive
- Compose BOM mapping: https://developer.android.com/develop/ui/compose/bom/bom-mapping
- currentWindowAdaptiveInfoV2: https://developer.android.com/reference/kotlin/androidx/compose/material3/adaptive/currentWindowAdaptiveInfoV2.composable
- SupportingPaneScaffold: https://developer.android.com/reference/kotlin/androidx/compose/material3/adaptive/layout/SupportingPaneScaffold.composable
- Android app shortcut best practices: https://developer.android.com/develop/ui/compose/system/shortcuts/best-practices

No dependency was added and no production Compose code was modified in this research pass.


### Firecrawl feedback ledger — December 4
A separate official AndroidX release-note search returned no web hits and consumed 0 credits. I submitted an honest BAD feedback record describing the missing official release-note/BOM results; the service confirmed 0 credits refunded for that search (no credit had been consumed). No results were fabricated or repeatedly down-rated. The current Firecrawl balance remains 777/1,000.
