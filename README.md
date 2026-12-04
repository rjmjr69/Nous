[NOUS Build History and Parallel Branch Matrix](docs/NOUS_BUILD_HISTORY.md)

## Build235 run #753 — FULL CI PASSED

- Build227 provenance, Build229 trusted-intent and Build235 capability-planning patchers/validators passed.
- Android compilation and unit tests passed: **59 suites / 288 tests, zero failures, zero errors**.
- CodeQL passed.
- Android Lint passed (advisory findings remain subject to baseline review).
- Debug APK: **46,110,706 bytes**.
- APK SHA-256: `c70812953ebf26778f282f8f7a1c060279b49a796473cdac4bf02cc96c88de8b` (verified against extracted APK).
- APK, patched source and diagnostics uploaded and verified in Dropbox:
  - `/NOUS/Builds/APK/Build235-debug-APK-run753.zip`
  - `/NOUS/Builds/Source/Build235-patched-source-run753.zip`
  - `/NOUS/Builds/Diagnostics/Build235-diagnostics-run753.zip`
- This is a CI-generated debug APK, not release-signed or device-tested.

---


## Parallel development refresh — December 4, 2026

- **Build233 portable Research Workspace v4:** full CI passed run #747; 56 suites / 289 tests, zero failures/errors; CodeQL and Android Lint passed. APK size 46,094,322 bytes; SHA-256 2d638efa58576176f035be97eb5dd9fd7c4a5ab173b5d36f43acf5dceccf84e9. APK/source/diagnostics verified in Dropbox under /NOUS/Builds/. Debug only; device acceptance pending.
- **Build231 portable workspace:** full CI passed run #716; 58 suites / 290 tests; CodeQL and Android Lint passed. Debug APK/source/diagnostics verified in Dropbox.
- **Build235 capability-aware task planning:** run #751 is in Android compilation/unit tests; CodeQL and Lint pending. No full pass yet.
- **Build226 OpenRouter routing:** full CI passed run #739; artifacts verified in Dropbox.
- **Build234 Capability Explorer:** full CI passed run #741; artifacts verified in Dropbox.
- **Build228 encrypted Research Workspace:** full CI passed run #623; device migration/Keystore invalidation tests remain pending.
- **Build230 adaptive GUI:** research/mockup branch only; MagicPath now has five concept directions, including Owner-Led Adaptation. No production UI code was changed.
- Research usage snapshot: Firecrawl 777/1,000 remaining; Scite 150/250 used (100 remaining); MagicPath 46/50 used (4 remaining).
- Proposed Build236 follow-on: explicit required-effect/authority scopes, sufficiency-first then tightness selection, and no privilege escalation after transient failures. It is a proposal, not Build235 implementation.
- Main branch run #749 failed on legacy Build178 source archive because MainActivity Compose generated method exceeded the JVM method-size limit; this does not invalidate independently verified feature branches.
- All debug APKs remain unsigned for production and not device-tested. Do not merge feature branches without explicit review.


## Research-driven Build236 follow-on proposal — least-privilege capability routing

Scite and Firecrawl full-text research added to the mobile-agent security report and Build235 design. Four 2026 preprints were reviewed: AuthBench (permission-boundary inference), ToolPrivBench (over-privileged tool selection, including escalation after transient failure), Elastic Least Privilege (short-lived scoped authority), and Context-to-Execution Integrity (field/effect/invocation binding).

Build235 remains scoped to capability catalog integration, deterministic readiness/gap explanations and fail-closed PAID/UNKNOWN-cost handling. A follow-on Build236 should add explicit required-effect/authority-scope metadata and a two-stage resolver: first verify a candidate is sufficient for the task, then choose the narrowest sufficient route. Do not rank by READ_ONLY alone because that can select an incapable tool for a write task. Add regression tests for transient-failure escalation, equivalent free-vs-paid alternatives, read-vs-write sufficiency, exact-argument approval binding, retry/batch/delegation replay and short-lived grant expiry. This is a design proposal only; it is not part of the currently running Build235 source patch.



## Current development status — 2026-12-03

- **Latest verified APK:** NOUS 1.10.168 / Build214, CI run #463; 48 suites / 194 tests, zero failures/errors/skips. Debug APK SHA-256: `92dea4f805e034cf579d9848aac98bf373a19be44c2a4d80b271555fb97d7b89`. Phone acceptance remains pending.
- **Build215:** branch `feature/build215-tool-loop-coordinator`, target 1.10.169 / code 215. Run #568 completed successfully: source validation, APK compilation, 213 unit tests, CodeQL and advisory Android Lint passed.
- **Build216:** branch `feature/build216-free-only-security-hardening`, target 1.10.170 / code 216. Run #578 passed source validation, APK compilation, 216 unit tests, CodeQL, advisory Android Lint and artifact upload. Debug APK SHA-256 `9a3da1159e2485d711e6a264801aa9ef1a35cfadce99d2422fa8c2c8e6f1263d`.
- **CodeRabbit:** completed PR #5 review covered 11 changed workflow/patcher/docs files, not the extracted Kotlin source. PR #4's review attempt failed after the docs-only PR closed. GitHub App permissions are not confirmed read-only; no Autofix or Contents write is authorized.
- The Android source is assembled from a versioned ZIP by the CI patch pipeline. Build-specific patch scripts and regression tests live under `ci/`.
- Project continuity and decisions are indexed in [docs/NOUS_START_HERE.md](docs/NOUS_START_HERE.md), [Master Handoff](docs/NOUS_MASTER_HANDOFF.md), and [Build History](docs/NOUS_BUILD_HISTORY.md).

## Latest verified Build207 result

NOUS 1.10.161 / Build207 passed GitHub Actions run #425: 41 suites, 172 tests, zero failures/errors/skips. Debug APK: 45,946,954 bytes; SHA-256 `2ec3e02f31e0b2641b4f57fc3b9d80de1f984dadea94f0abce7d6340ac06d4b1`. The APK artifact is attached to [run #425](https://github.com/rjmjr69/Nous/actions/runs/46984617793). Owner phone testing is still pending; it is not a release build.


## Build208 status — CI verified

NOUS 1.10.162 / Build208 passed [GitHub Actions run #426](https://github.com/rjmjr69/Nous/actions/runs/46991301735): 42 suites, 175 tests, zero failures/errors/skips. Debug APK: 45,963,338 bytes (43.83 MiB), SHA-256 `f4af3226a9bfbcd3c70f8704be45e0c4949e461cb52850142215aa1879409801`. Its development signing certificate matches Build205–207. Owner phone acceptance is pending; this is not a release build.

Build208 adds an owner-triggered, bounded Research source preview with requested/final URL, retrieval time, excerpt, excerpt hash and separate review status. No background crawling or new runtime dependency was added.


Build208 (NOUS 1.10.162 / code 208) stages an owner-triggered source preview in the Research workspace. It reuses existing HTML extraction, records requested/final URL, retrieval time, bounded excerpt and excerpt SHA-256, and keeps retrieval state separate from owner review. Redirects are manually limited and every hop is checked against local/private destinations; response size is capped at 1 MiB. Existing Build207 records migrate from schema v1. The patcher passed local syntax and two-pass idempotency checks. Local Gradle could not download Gradle 9.3.1 because DNS/network access to services.gradle.org was unavailable. GitHub Actions is the authoritative next compile/test/APK gate; Build208 is not yet verified.


## Build209 development status

Build209 (NOUS 1.10.163 / code 209) is implementing the OpenRouter client tool-calling protocol: model capability detection, bounded structured tool-call parsing and router event propagation. This is protocol groundwork only; no model-requested function is executed yet. Build210 will connect app-owned tools and approvals; Build211 will add persistent jobs using existing WorkManager. GitHub Actions [run #427](https://github.com/rjmjr69/Nous/actions/runs/46992784375) is running. Build208 remains the latest verified APK until Build209 passes CI.

## Current development status — 2026-12-03

- Latest verified APK: **Build211 / NOUS 1.10.165**. GitHub Actions [run #448](https://github.com/rjmjr69/Nous/actions/runs/47008308834) passed 45 suites / 185 tests with zero failures/errors/skips. APK SHA-256: `12091aaae17a6b502c57f93d93dcb6d0e1607c9d1f424d527b33b4cc839946c5`.
- Build211's phone-side API-key restore acceptance is pending. Do not treat automated CI as proof of a successful device restore.
- Active development: `feature/build212-credential-restore-roundtrip`, target Build212 / NOUS 1.10.166. Run #449 adds linked-account persistence/read-back checks and encrypted backup credential round-trip tests; currently in progress.
- PIN behavior is accepted: legacy installs may require one manual first unlock; subsequent correct PIN entries auto-unlock.
- See [Build History](docs/NOUS_BUILD_HISTORY.md), [Master Handoff](docs/NOUS_MASTER_HANDOFF.md), and [Universal Assistant Roadmap](docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md) for current status and acceptance boundaries.

## Latest verified development build — 2026-12-03

**NOUS 1.10.166 / Build212** passed [GitHub Actions run #451](https://github.com/rjmjr69/Nous/actions/runs/47011134722): 46 suites / 187 tests, zero failures/errors/skips. Debug APK size 45,979,722 bytes; SHA-256 `821c832d18d4526df8f23b5fa002089b7c57c4a3bb51da7125a72127bedff51a`. APK artifact 15674259019.

Build212 adds synchronous encrypted linked-account persistence and restore read-back verification, alongside provider API-key checks. The encrypted backup round-trip and wrong-passphrase tests pass. Real-device restore acceptance is still pending; this is not a release-signed APK.

Next milestone: Build213 owner-session binding and trusted read-only tool runtime foundations. See [OpenRouter Runtime Wiring Audit](docs/NOUS_OPENROUTER_RUNTIME_WIRING_AUDIT.md) and [Master Handoff](docs/NOUS_MASTER_HANDOFF.md).

## Active development — Build213

Build212 / NOUS 1.10.166 is the latest verified CI APK (run #451, 46 suites / 187 tests). Owner phone restore acceptance is pending.

Build213 / NOUS 1.10.167 is under development on feature/build213-trusted-tool-runtime. It adds owner-session-bound trusted runtime foundations and two read-only research tools. It is not yet an end-to-end chat tool executor; that is the next Build214 milestone. Current CI run: [#455](https://github.com/rjmjr69/Nous/actions/runs/47012186423).

## Latest verified development build — Build213

NOUS 1.10.167 / versionCode 213 passed [GitHub Actions run #457](https://github.com/rjmjr69/Nous/actions/runs/47014268348): 47 suites / 190 tests, zero failures/errors/skips. APK size 45,996,106 bytes; SHA-256 `fa1461585ea654f416f0b5d9c47c3d7ff1c70661d7f6f1226863e4b2cba0ccc8`; artifact 15675078572.

Build213 establishes owner-session-bound trusted runtime foundations and two read-only tools. The bounded end-to-end OpenRouter chat tool loop is planned for Build214; see [design](docs/NOUS_BUILD214_OPENROUTER_CHAT_TOOL_LOOP.md).

- **Build217 integration:** branch `feature/build217-integrated-from-build216` adds notification reply and heartbeat owner-session hardening on top of Build216. Run #579 completed successfully: all source validators, APK compilation, 222 unit tests, CodeQL, Android Lint and artifact uploads passed. Debug APK SHA-256 `40a5318f8f72b871cff320be94fb9df4a67f2ec9a2a900906827adab8189dd04`.

- **Build218 active:** `feature/build218-strict-openrouter-tool-batches`, target 1.10.172 / versionCode 218. Run #581 passed all source validators and patch idempotency; CodeQL initialization succeeded, APK compilation and tests remain pending.

## Build227 — Action Provenance and Authorization Envelope

- Target NOUS 1.10.181 / versionCode 227 on branch feature/build227-action-provenance-envelope.
- Adds task-scoped provenance, host-generated action envelopes and exact approval binding.
- 31 targeted local regression tests passed; full Android CI run #613 passed compilation, unit tests, CodeQL, Android Lint and APK generation. Device acceptance and Dropbox archival remain pending. APK SHA-256: `b224f30315f1397443972ea538def0e583b2d3390876b1bae578b1f536a644cb`.
- See [Build227 status](docs/NOUS_BUILD227_STATUS.md), [design](docs/NOUS_BUILD227_ACTION_PROVENANCE_DESIGN.md), [changelog](BUILD227_CHANGELOG.md) and [test report](BUILD227_TEST_REPORT.md).
- All future development chats must follow [NOUS_RESEARCH_STANDARDS.md](docs/NOUS_RESEARCH_STANDARDS.md).


## Persistent research standard and December 4 findings

Every future chat must read the canonical project-wide research standard: https://github.com/rjmjr69/Nous/blob/main/docs/NOUS_RESEARCH_STANDARDS.md. New primary research on mobile agent permission over-granting, accessibility-layer injection, screen-perception attacks, ADB shell injection and trajectory verification is documented at https://github.com/rjmjr69/Nous/blob/main/docs/NOUS_RESEARCH_REPORT_AGENT_SECURITY_AND_DEVICE_TRUST_2026-12-04.md. The report includes source limitations and community/field evidence.


## Build229 — Trusted Intent and Observation Boundary (design stage)

New branch feature/build229-intent-observation-boundary is based on the verified Build227 source. It is design-only: no runtime source change or APK is claimed yet. The scope is a host-owned immutable task intent, untrusted observation provenance for app/UI content, exact action binding and a production no-shell guard. See docs/NOUS_BUILD229_INTENT_OBSERVATION_BOUNDARY_DESIGN.md and BUILD229_TEST_PLAN.md.

Mandatory research standard and December 4 report are canonical on main: https://github.com/rjmjr69/Nous/blob/main/docs/NOUS_RESEARCH_STANDARDS.md and https://github.com/rjmjr69/Nous/blob/main/docs/NOUS_RESEARCH_REPORT_AGENT_SECURITY_AND_DEVICE_TRUST_2026-12-04.md.


## 2026-12-04 — Build235 capability-aware task planning
- Branch `feature/build235-capability-aware-task-intake`, target NOUS 1.10.189 / code235, based on verified Build229. [CI run #672](https://github.com/rjmjr69/Nous/actions/runs/47272714550) is in progress.
- Integrates Build206 capability-gap resolution with Build229 trusted task planning. The host registry derives readiness from actual handler registration; the plan validator reports specific missing connection/permission/implementation, blocked route or paid-use explanation.
- Paid-use resolution consults the host-owned callback and defaults to deny. No capability grant or module activation is added.
- [Build235 design](docs/NOUS_BUILD235_CAPABILITY_AWARE_TASK_PLANNING_DESIGN.md) · [status](docs/NOUS_BUILD235_STATUS.md).


## Full development handoff — December 4, 2026
For the complete branch inventory, verified builds, active CI run IDs, experimental branch warnings, GUI design direction, research sources, Dropbox archive status and next-chat instructions, read [NOUS_DEVELOPMENT_HANDOFF_2026-12-04.md](docs/NOUS_DEVELOPMENT_HANDOFF_2026-12-04.md).


The Figma study now has five editable screens, including owner-controlled adaptive preferences with Suggest/Adaptive/Manual learning modes, reversible shortcut controls, curated palettes, NOUS indicator choices and pause/reset learning controls. Design-only.


## CI run #751 — latest Build235 attempt

- Run ID 47296238514 / run #751 is active on the latest Build235 branch commit.
- The workflow has entered the cumulative source patch sequence and is applying Build217 notification owner-session hardening. Build229 trusted-intent and Build235 capability-planning patchers/validators still need to complete in this run.
- The previous run #750 was cancelled by the branch concurrency rule when the follow-up workflow-file commit arrived; it is not a product test failure.
- The Build235 validator now explicitly checks that the registry blocks both PAID and UNKNOWN cost before a handler can run unless the host authorization check passes.
- Build235 remains unverified until Android compilation, unit tests, CodeQL, Android Lint and artifact checks all pass.


## Run #751 — source validation complete; Android build running

The cumulative Build227 provenance patcher/validator, Build229 trusted-intent patcher/validator and Build235 capability-aware planning patcher/validator have all passed. Java/Gradle setup, dependency/runtime resolution and Kotlin compatibility repair also passed. Android compilation and unit tests are currently running. CodeQL and Android Lint remain pending. No Build235 full CI pass or APK verification yet.


## Run #751 failure diagnosis and run #753 correction

Run #751 compiled the APK but failed 14 of 288 unit tests. Inspection of the JUnit XML and generated Kotlin source identified the common cause: legacy test-only AgentToolSpec fixtures omitted the new cost field. Build235 correctly defaults an unpriced tool to UNKNOWN and blocks it before handler execution; the fixtures were therefore rejected. This was not a trusted-intent regression and the production default must not be weakened.

The Build235 patcher now explicitly marks the fake tools in AgentTaskCheckpointStoreTest, AgentTaskExecutorTest, AgentTaskPlanValidatorTest and AgentToolRegistryTest as CapabilityCost.FREE. The validator checks every AgentToolSpec in those fixtures has an explicit FREE declaration. The separate capability integration tests still exercise UNKNOWN/PAID default-deny behavior.

- Patcher fix: 709cb0afc0557963faaafe9463a7f4773bd5185e
- Validator fix: c13fa599a8fd2fb1053b14999cf3beb2d25ed77e
- Run #752 was cancelled by concurrency when the validator commit arrived.
- Run #753 (47297757047) is the active verification run. Android compilation/unit tests, CodeQL, Lint and artifact checks are pending.


## Run #753 — Android build and unit tests passed

The corrected Build235 patcher now explicitly labels the legacy fake tools in four agent test classes as FREE, while leaving production UNKNOWN-cost defaults fail-closed. The validator also confirms every AgentToolSpec in those test fixtures has an explicit FREE declaration. The patcher, validator and Android build/unit-test task have all passed in run #753. CodeQL, Android Lint and final artifact uploads are still pending. Test-count details and APK metadata will be added from the diagnostics artifact when the workflow finishes.
