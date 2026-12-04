## Build226 run #739 — FULL CI PASSED

- Android compilation and all unit tests passed.
- CodeQL passed.
- Android Lint completed successfully (findings are advisory pending baseline review).
- Debug APK generated: 46,094,322 bytes.
- APK SHA-256: `340e32129d9dbbd9fb6993e0f9eb3c59ef5a43e701fd6ad3f2e66fbebd707b78`.
- Patched source archive, diagnostics and APK ZIP are archived in Dropbox and verified:
  - `/NOUS/Builds/APK/Build226-debug-APK-run739.zip`
  - `/NOUS/Builds/Source/Build226-patched-source-run739.zip`
  - `/NOUS/Builds/Diagnostics/Build226-diagnostics-run739.zip`
- This is a CI-generated debug APK, not a release-signed production APK and not yet device-tested.

---

## Build226 verification update — 2026-12-04

Build226 / NOUS 1.10.180 / code 226 passed [CI run #677](https://github.com/rjmjr69/Nous/actions/runs/47272899688). The source validator, Kotlin/Android APK build, 281 unit tests (59 suites, 0 failures/errors/skips), CodeQL, Android Lint and artifact uploads passed. Debug APK: 46,094,322 bytes; SHA-256 `340e32129d9dbbd9fb6993e0f9eb3c59ef5a43e701fd6ad3f2e66fbebd707b78`. Dropbox archive paths are recorded in `docs/NOUS_BUILD226_STATUS.md`. Device acceptance remains pending.

## Build226 current verification — December 4, 2026

- Run #656 passed compressed patch integrity, source application and endpoint policy validation but failed Kotlin compilation because generated `OpenRouterModelCatalog.kt` contained duplicate `allModels()` declarations.
- Run #661 failed in the first normalization attempt due an over-escaped regex in the patcher. This was corrected in commit `413867d9ed618d290f8d7df2ad3e5ae8cc7f483e`.
- Run #666 (https://github.com/rjmjr69/Nous/actions/runs/47271689778) is pending. No Build226 APK is verified yet.
- Preserve gzip integrity checks, zero-fuzz patch application and Free Only endpoint policy.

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

## Current project status — 2026-12-03 addendum

- **Latest verified:** Build225 / NOUS 1.10.179 / code 225; run #601, 268 tests passed, CodeQL and Android Lint completed (159 advisory warnings). Phone acceptance remains pending. See [Build225 status](docs/NOUS_BUILD225_STATUS.md).
- **Active:** Build226 endpoint-aware OpenRouter routing, branch `feature/build226-openrouter-endpoint-routing`, target 1.10.180 / code 226. Implementation patch and validator prepared; full CI verification pending. See [Build226 status](docs/NOUS_BUILD226_STATUS.md).
- **Mandatory research standard for every chat/branch/fork:** [docs/NOUS_RESEARCH_STANDARDS.md](docs/NOUS_RESEARCH_STANDARDS.md). New research findings: [mobile-agent security report](docs/NOUS_RESEARCH_REPORT_MOBILE_AGENT_SECURITY_2026-12-03.md).
- Research policy: investigate standards, official docs, peer-reviewed papers, preprints, university/lab work, original source code, issues/PRs, vendor/industry engineering and practitioner/community reports; follow links, read full text where available, preserve minority leads, seek counterevidence and distinguish evidence from inference. Do not treat search snippets or abstracts as full-paper reading.
- Context7 is currently not installed in the active plugin registry; its OAuth connection still needs to be completed. Firecrawl, Scite and Superpowers are available.

See [Start Here](docs/NOUS_START_HERE.md) and [Master Handoff](docs/NOUS_MASTER_HANDOFF.md) for the current branch map and continuation instructions.


## December 4, 2026 build and research update

Build226 is still blocked: run #628 rejected a gzip patch whose decoded size and stored ISIZE trailer disagree. The patch was not applied; no APK is verified. Do not weaken integrity checks. Regenerate the patch from a clean source baseline.

Build227 / 1.10.181 passed full CI (run #613), APK SHA-256 b224f30315f1397443972ea538def0e583b2d3390876b1bae578b1f536a644cb. Build228 / 1.10.182 passed full CI (run #623), APK SHA-256 d837f77e652f09815be980cbe911d790346e0f0545531dfed69b7752b751933b. Both await physical-device acceptance and Dropbox archival.

Persistent research standard: https://github.com/rjmjr69/Nous/blob/main/docs/NOUS_RESEARCH_STANDARDS.md. December 4 research report: https://github.com/rjmjr69/Nous/blob/main/docs/NOUS_RESEARCH_REPORT_AGENT_SECURITY_AND_DEVICE_TRUST_2026-12-04.md.


## Build229 continuation branch

The next security feature now has its own branch, feature/build229-intent-observation-boundary, based on the CI-verified Build227 source. Target NOUS 1.10.183 / code 229. It is design-only at this stage; no runtime source changes or APK are claimed. Scope: host-owned immutable task intent, provenance for untrusted UI/app observations, exact action binding and a production no-shell guard. Design and test plan are in that branch.

Current run #739 (`47274907710`): patch integrity, routing patch and validator passed; Android build/unit tests are running. Full CI/APK not yet verified.
