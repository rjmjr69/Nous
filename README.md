## Build234 run #741 — FULL CI PASSED

- Build206 capability integration patcher passed.
- Build234 Capability Explorer patcher and validator passed.
- Android compilation and all unit tests passed.
- CodeQL passed.
- Android Lint completed successfully (advisory findings remain subject to baseline review).
- Debug APK generated: 46,127,090 bytes.
- APK SHA-256: `01c8aa0a6751769c71882e454f11cfdf55930f3bf3fc6dd5e18ab12dd08df367`.
- APK, patched source and diagnostics are uploaded to Dropbox and verified:
  - `/NOUS/Builds/APK/Build234-debug-APK-run741.zip`
  - `/NOUS/Builds/Source/Build234-patched-source-run741.zip`
  - `/NOUS/Builds/Diagnostics/Build234-diagnostics-run741.zip`
- This is a CI-generated debug APK, not release-signed and not yet device-tested.

---

## Build234 — Capability Explorer

Branch: `feature/build234-capability-explorer` · target NOUS 1.10.188 / versionCode 234 · based on Build229.

Build234 brings the integrated Build206 capability catalog into the Build229 trusted-intent source chain and adds a read-only, owner-only Capability Explorer inside the existing Explore screen. It shows readiness, risk, cost and prerequisites. Its research shortcut creates a chat draft only; it cannot install, activate, grant permissions, invoke paid APIs or execute tools.

Design: `docs/NOUS_BUILD234_CAPABILITY_EXPLORER_DESIGN.md` · Status: `docs/NOUS_BUILD234_STATUS.md` · Test report: `BUILD234_TEST_REPORT.md`.

CI run #670 / 47272576757 failed at Build227 patch application because Build206 registry integration was applied too early. The patch order is corrected; no successful retry or Build234 APK is claimed yet. UNKNOWN cost is fail-closed and paid/unknown capabilities require owner decision.

---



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

## Build229 — Trusted Intent and Observation Boundary

Build229 (1.10.183 / code 229) adds a host-created task-intent lock tied to the original user request, task ID and owner session; it blocks planner goal drift before tool execution and adds metadata-only observation lineage that cannot be upgraded by model summaries. The OpenRouter tool loop now forwards the latest user-authored turn into the trusted runtime. CI run #653 is pending after correcting the compile issues from run #639. This build is not yet CI-verified or device-tested. See [Build229 status](docs/NOUS_BUILD229_STATUS.md), [changelog](BUILD229_CHANGELOG.md), [test report](BUILD229_TEST_REPORT.md) and [research standard](docs/NOUS_RESEARCH_STANDARDS.md).


## Current development update — December 4, 2026

Build229 (NOUS 1.10.183 / code 229) passed full GitHub Actions verification in run #653, including source validators, Kotlin/Android compilation, unit tests, CodeQL, Android Lint and artifact upload. APK SHA-256: `867b1cc1b077b4e32902371411d8db8d75e2e1303871a3142d79a8ba53792171`. CI verification is not physical-device acceptance or a release. Build226 endpoint-aware OpenRouter routing is being repaired and rerun on its own branch; run #656 is in progress.

The owner has requested a sleek minimalist adaptive GUI. The current Figma concept study is [here](https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP/NOUS-GUI-Concept-Studies-Non-Production), with research in [docs/NOUS_RESEARCH_REPORT_ADAPTIVE_GUI_2026-12-04.md](docs/NOUS_RESEARCH_REPORT_ADAPTIVE_GUI_2026-12-04.md). This is a design-only exploration; no production GUI implementation is included.


## Authoritative continuation — 2026-12-04
- **Build229 CI/APK verified:** NOUS 1.10.183 / code 229, run #653, source commit `4be88ec80b7252f6d22fdc74451a468852c90ae3`. APK 46,110,710 bytes; SHA-256 `867b1cc1b077b4e32902371411d8db8d75e2e1303871a3142d79a8ba53792171`. Artifacts: APK 15810718164; diagnostics 15810552033; source 15810437118. Phone acceptance remains pending.
- Adaptive minimalist GUI research and editable concepts: [research/design](docs/NOUS_ADAPTIVE_INTERFACE_RESEARCH_2026-12-04.md) · [Figma](https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP/NOUS-%E2%80%94-GUI-Concept-Studies-%28Non-Production%29). Design-only; no production UI code changed.
- Build226 OpenRouter endpoint routing and encrypted workspace export/import continue as separate workstreams. See Start Here, Master Handoff and Roadmap.
undefined

Latest CI run #738 completed the capability integration and UI patchers but failed a validator test-path check. Corrected in `1ed15b760d61fb2e1a2f8c1fa37ca84a76a6556c`; fresh CI pending. No APK or full CI pass is claimed.


Current run #741 (`47275160963`): integration patcher, Build234 UI patcher and validator passed; Android build/unit tests are running. No full CI/APK claim yet.
