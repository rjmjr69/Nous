## December 5, 2026 — Build261 acceptance and Build262 gates

### Build261 CI #928 — passed
- Full Debug: 414 tests; Lite Debug: 414 tests; 0 failures, 0 errors, 0 skipped.
- CodeQL successful; Android Lint 176 advisory warnings / 0 errors.
- No Lint findings in Build261 metadata discovery, Build260 Penpot session registry or Build259 OAuth coordinator files.
- Full APK: 48,807,037 bytes; SHA-256 `b4cc1701461ae111e1f49f82b882dd9dab92142f16fbf119c8c79217818441cf`.
- Lite APK: 25,993,135 bytes; SHA-256 `129c5a805af0963e960f95dd8b315c8e53d04f2009fce9bf3812e30167eddbdd`.
- Workflow: https://github.com/rjmjr69/Nous/actions/runs/47537928310.

### Build262 security and acceptance gates
- Build262 adds owner-triggered Penpot OAuth, separate reverse-domain callback, RFC9207 issuer/state validation, bounded public-client token exchange, purpose-separated Keystore/Tink encrypted pending and token envelopes, read-back verification and local disconnect.
- Preserve the OpenRouter callback exactly; test both callback routes independently.
- Guest/locked owner gate must prevent starting and completing Penpot authorization.
- Verify the pending envelope is one-use, expires within 10 minutes and is removed before callback validation.
- Verify no token/client secret enters logs, model context, URLs, diagnostics or plaintext preferences.
- Build262 workflow #945 passed patcher, validator, compilation and unit tests, and CodeQL; Android Lint is the remaining active stage. Build263 workflow #950 passed patcher and validator; Gradle build/tests are running. No Build263 APK acceptance is claimed yet.
- Physical-device gate: owner starts Custom Tabs, reviews Penpot consent, returns through `com.aetherai.app://oauth/callback`, token exchange succeeds, encrypted token can be read back, and OpenRouter OAuth remains unchanged.
- Token authorization is not MCP session connection. Build263 must test the bearer-authenticated Streamable HTTP connection and explicit Penpot design-tab selection. Penpot exposes no public `list_sessions` MCP tool: the owner copies a tab ID from its MCP menu, NOUS verifies it with a fixed host-authored read-only probe using that exact ID, then requires a separate owner tap to select it. A no-ID routed call can auto-select the sole session and is therefore prohibited. Official session IDs are 10 lowercase Base32 characters; workspace metadata is `fileId`, `fileName`, and `workspaceState` (`none`, `loading`, `ready`). Research note is on `penpot-cimd-v3`.

---

## December 5, 2026 — Build260 verified; Build261 security acceptance pending

### Build260 verified artifact evidence
- Commit: `91e4b217e2a2c1dc198bba7239a82ae2ccb2ad6d`; NOUS 1.10.214 / versionCode 260.
- Full and Lite: 402 tests each, 0 failures, 0 errors, 0 skipped.
- Full APK 48,790,653 bytes; SHA-256 `68c65456a780ff33511f9ac976472e028ef45897369f394a288fbf3fd376cfb8`.
- Lite APK 25,993,135 bytes; SHA-256 `daca3e5bc9ee4470f91a468751abedd9297fd0c12d1ca21575a5db761a3001bd`.
- Lint 176 advisory warnings / 0 errors. No findings in new Penpot session-registry code.
- CI remains distinct from device acceptance and live Penpot integration.

### Build261 acceptance scope
- Adds bounded unauthenticated metadata retrieval, exact resource/issuer binding, same-origin-only redirect handling, 64 KiB response cap, JSON MIME validation, PKCE S256 and public-client capability checks.
- Updates registration policy: pre-registration, then CIMD; deprecated DCR requires explicit compatibility opt-in.
- Live Penpot SaaS metadata was verified via an unauthenticated MCP initialize challenge. It advertises PKCE S256, `none` public-client auth, CIMD and RFC9207 `iss`.
- Build261 workflow #922 exposed a stale Build259 validator test-name expectation; the validator was corrected. Workflow #927 passed Build259/260/261 patchers and validators but was superseded before Gradle. Latest workflow #928 is running the Gradle build/tests; do not count it as accepted until all stages complete.
- Penpot's source requires a reverse-domain native redirect scheme. Existing `aetherai://oauth/callback` is incompatible; Build262 must add a separate `com.aetherai.app://oauth/callback` flow without breaking OpenRouter.
- CIMD hosting research found raw GitHub `text/plain` and unavailable GitHub Pages unsuitable; jsDelivr returns `application/json` for the static public NOUS client document. Details in `docs/NOUS_PENPOT_CIMD_HOSTING_RESEARCH_2026-12-05.md` on branch `penpot-cimd-hosting`.

---

## December 5, 2026 — Quality gate status against Build259 / Build260

The quality roadmap's original assumption that CodeQL was still blocked on ZIP-only source visibility is now superseded by the active CI workflow: CI extracts the source ZIP, applies the ordered patch stack, and analyzes the resulting Kotlin/Android source tree.

### Verified evidence
- Build259 workflow #920 completed successfully on `feature/build259-mcp-oauth-coordinator-foundation`.
- Kotlin/Android CodeQL analysis completed in that run.
- Android Lint completed for both Full and Lite variants; findings remain advisory pending baseline review.
- Android build/unit tests and Full/Lite debug APK packaging completed.
- Workflow evidence: https://github.com/rjmjr69/Nous/actions/runs/47499247401

### Revised status
- CodeQL is now integrated and executing against the extracted, patched Kotlin/Android source. The remaining task is to inspect SARIF findings and tune/enforce only reviewed high-confidence findings; successful analysis does not mean zero findings.
- Android Lint is integrated in advisory mode. Capture a reviewed baseline and decide which new high-confidence findings should block CI.
- Build260 workflow #921 completed successfully: 402 Full Debug and 402 Lite Debug tests passed (0 failures/errors/skips); CodeQL completed; Full/Lite debug APKs packaged; Android Lint reported 176 advisory warnings and 0 errors. New Penpot session-registry files had no Lint findings. [Workflow #921](https://github.com/rjmjr69/Nous/actions/runs/47531700731).
- Keep the source archive hash, source commit, patch sequence, APK hashes, test counts, signing certificate, CodeQL result and Lint report linked per build.
- The release-only attestation design remains deferred until a signed release candidate exists. Do not attest routine debug builds.

### Remaining quality work
1. Inspect CodeQL SARIF for Build259 and triage any findings; record the result without assuming a clean scan.
2. Extract Android Lint counts and establish the first reviewed baseline for Full/Lite.
3. Add deterministic patcher second-pass idempotency checks for Build257–Build260 and fail on ambiguous anchors.
4. Add secret scanning for the extracted source and packaged diagnostics, ensuring it cannot print secret values.
5. Add dependency inventory/SBOM from Gradle's resolved dependency graph when practical; do not infer dependencies from ZIP names.
6. Keep device acceptance distinct from CI: install/update signature continuity, owner/guest isolation, encrypted restore, OAuth browser callback and real Penpot session behavior require physical-device checks.

---

# NOUS Quality Engineering & Security Roadmap

Date: 2026-12-03
Status: Approved roadmap; staged implementation. No third-party paid service is authorized by this document.

## Purpose

Build a repeatable, independent quality and security system around NOUS. The objective is to catch defects before an APK reaches the owner, protect owner-controlled execution and privacy, and keep development sustainable on free tiers wherever possible.

This roadmap supplements the feature roadmap; it does not replace build-specific acceptance criteria or physical-device testing.

## Non-negotiable product invariants

Every automated check and code review must evaluate these NOUS-specific rules:

1. **Paid-use consent:** Free-only remains the default. A paid provider, paid model, paid hosted tool or billable external integration must never be activated without explicit, informed owner authorization for that use.
2. **Credential protection:** Never commit API keys, OAuth tokens, passwords, keystores, private signing material, owner-session IDs or approval tokens. Never expose secrets in logs, diagnostics, crash reports, prompts or model-visible tool output.
3. **Owner authority:** Model-generated tool calls are untrusted proposals. Only app-owned, registered handlers may execute. Validate schemas, arguments, permissions, owner session and guest state immediately before execution.
4. **Approval before consequences:** Any consequential external action (sending, writing, deleting, sharing, purchasing, account changes, device changes) requires a clear approval screen showing the exact action and target. Approval must be scoped, short-lived and single-use.
5. **Guest isolation:** Guest sessions cannot access owner memory, credentials, private research, linked accounts or owner-only tools. Re-check session state at the execution boundary.
6. **Memory and privacy:** Persist only necessary information; provide transparent controls and safe export/restore. Do not silently promote retrieved content to verified facts.
7. **Safe routing:** Provider failover must honor free/paid authorization, model capabilities and user-selected routing. Never retry a partial tool transcript on another provider without resetting to a safe protocol state.
8. **Reliability and transparency:** Show actual provider/model and execution outcome. A successful compile is not a successful test suite; a generated APK is not physical-device acceptance.

## Independent review and analysis layers

### Layer 1 — Existing CI and native checks (first priority; no new service cost)

- Keep Kotlin compilation, unit tests, archive validation, APK assembly, test reports and diagnostics as mandatory build evidence.
- Add Android Lint with a reviewed baseline; fail on new high-confidence errors while tracking pre-existing warnings separately.
- Add Gradle dependency insight/reporting and dependency-update visibility.
- Add deterministic patch-script validation: Python syntax checks, clean-archive application, second-pass idempotency, and explicit anchor failure rather than silent partial edits.
- Add tests for routing consent, secret redaction, guest/owner separation, tool schema validation, approval expiry/replay, restore boundaries, cancellation, and provider transcript integrity.
- Keep a device acceptance checklist for install/update signature continuity, startup, chat, image generation, provider routing, backup/restore and owner/guest behavior.

### Layer 2 — CodeRabbit (already connected and verified)

- Use CodeRabbit on real, focused pull requests; its repository integration was verified with the isolated documentation probe PR #3.
- Require review of changed code, security implications, test gaps and unintended behavior.
- Treat bot output as review evidence, not authority. A human/project-owner review remains required.
- Do not create further artificial test PRs unless the integration breaks.

### Layer 3 — GitHub CodeQL (planned; enable only when source is analyzable)

- Run Kotlin/Java security analysis on the actual extracted Android source.
- Start in a non-blocking evaluation mode, inspect findings, tune false positives, then make actionable high-confidence findings blocking.
- Do not point CodeQL at the repository's ZIP archive and claim source coverage. The current repository stores the Android project inside a versioned ZIP and applies CI patch scripts; establish a reliable source extraction/build step or migrate to a conventional source tree first.
- Review workflow permissions, pin third-party actions to immutable SHAs where practical, and avoid exposing secrets to untrusted pull-request code.

### Layer 4 — Dependency and supply-chain checks

- **Dependabot:** enable/update Gradle dependency alerts and update PRs once Gradle manifests/lockfiles are visible to GitHub. ZIP-only manifests are not automatically equivalent to normal repository dependency manifests.
- **OSV-Scanner or equivalent free scanner:** evaluate Gradle dependency lockfiles/SBOMs and report known vulnerable versions.
- Generate an SBOM for release candidates; record dependency versions and license metadata.
- Review transitive dependencies before adding libraries. Prefer platform APIs and existing project utilities when they meet the need.
- Never auto-merge dependency updates that alter security-sensitive behavior or Android toolchain versions.

### Layer 5 — Independent code-quality analysis (select one after trial)

Evaluate **SonarQube/SonarCloud** and **JetBrains Qodana** against the same representative Kotlin source and test report. Select at most one as the primary maintainability analyzer initially; avoid overlapping subscriptions, duplicate warnings and unnecessary CI minutes. Prefer free/self-hosted options only if their maintenance cost is lower than their value.

### Layer 6 — Optional external security review

Evaluate **Snyk** only if its free allowance and data-sharing terms are acceptable. Do not upload private user data, production credentials, signing keys or proprietary artifacts. It is optional and must not block progress if account setup, billing or permissions require owner action.

## Rollout sequence

### Phase A — Stabilize the current Build214 work

1. Keep Build213 as the latest verified baseline until Build214 passes all compile and test gates.
2. Resolve the Build214 Kotlin compilation failure using the actual CI log and patch script; do not install an artifact from a failed run.
3. Re-run the full workflow and inspect the APK artifact, checksum, test counts and signing certificate.
4. Ask the owner only for phone-side acceptance that cannot be automated.

### Phase B — Establish the quality gate

1. Add this document to the active project index and keep build history current.
2. Add a machine-readable CI quality checklist and Android Lint report.
3. Add source/patch idempotency and secret-scanning checks.
4. Add CodeQL after source extraction is reliable; start advisory, then enforce reviewed high-confidence results.
5. Add dependency alerting/SBOM once Gradle manifests and lockfiles are discoverable to the scanner.
6. Use CodeRabbit on every substantive PR; request an independent second review for security-sensitive changes.

### Phase C — Improve repository structure

- Move toward a conventional, reviewable Android source tree while preserving a reproducible, versioned source archive if that packaging workflow remains useful.
- Make source-of-truth explicit: identify the exact source commit/archive and patch sequence used for every APK.
- Avoid duplicated or stale build instructions and version claims across README, changelog, blueprint, handoff and build history.
- Keep build workflows least-privileged and separate untrusted PR validation from signing/release workflows.

### Phase D — Release readiness

- Verify development-signing continuity and separately confirm the intended production signing key before any official release.
- Run clean-install and in-place-update tests on a physical device.
- Verify backup/restore, credential redaction, guest isolation, paid-provider consent and tool approval behavior.
- Publish checksums, version/build metadata, SBOM and release notes with the APK.
- Never expose signing secrets to pull-request builds or diagnostic artifacts.

## Definition of done for the quality system

- Each APK maps to a specific source commit, source archive hash and patch set.
- Build, unit tests and Android Lint produce retained reports.
- Security scanning runs on the actual Kotlin/Java source, not just repository documentation or ZIP metadata.
- Dependencies are inventoried and known high-severity vulnerabilities are triaged before release.
- CodeRabbit review and independent review are recorded for security-sensitive changes.
- All eight NOUS-specific invariants above have automated regression tests where technically testable.
- Owner-only physical-device checks are clearly listed and never misrepresented as CI-verified.

## Cost, privacy and approval policy

Prefer GitHub-native and open-source tooling. No paid plan, external subscription, private repository conversion, new secret, third-party data upload or paid API use is authorized merely by inclusion in this roadmap. Before enabling an optional service, verify its current free-tier limits, permissions, data retention and privacy terms. Ask the owner only when their account-level action or an explicit cost/privacy decision is required.

## Current repository constraint

The current repository default branch is still a Build178 ZIP baseline. The active Build214 development branch contains the more recent CI patch sequence and project documentation, but Android source is still extracted from an archive and modified by ordered Python patch scripts in CI. Quality tools must target the actual post-patch source tree. Repository structure and branch state must be rechecked before each implementation step.

## 2026-12-04 — Release-only artifact provenance research completed

Research and design are recorded in [NOUS_RELEASE_ARTIFACT_PROVENANCE_DESIGN.md](NOUS_RELEASE_ARTIFACT_PROVENANCE_DESIGN.md).

Primary-source findings:
- GitHub artifact attestations bind a binary digest to repository, workflow, commit and event provenance using Sigstore.
- Public repositories use the Sigstore public-good instance and immutable transparency log.
- GitHub documents standalone attestations as SLSA v1.0 Build Level 2, not Level 3.
- GitHub explicitly advises against attesting frequent automated test builds; NOUS should attest release candidates intended for distribution, then verify them before archiving.
- `actions/attest` v4.2.2 was checked against the upstream GitHub API. The v4 ref resolves to commit `1e69f48acb82d1966a394da916b4c1698aa569d6`; use a full immutable SHA pin after rechecking upstream at implementation time.
- OIDC, attestation-write and artifact-metadata-write permissions belong only in a dedicated post-build job. The Android compile/test job must not receive them.
- Generate an SPDX or CycloneDX SBOM from the actual Gradle dependency graph, not by guessing from APK contents.

**Implementation intentionally deferred:** current Build223/224 artifacts are debug/test builds. Do not add attestations to every CI run. Implement the narrow release-only job after release signing is configured and a release candidate exists. No paid service or signing secret is required for the research/design phase.

### Build259 detailed diagnostics (artifact inspection)

The Build259 diagnostics artifact from run #920 was downloaded and inspected independently:
- Full-variant Gradle test report: **393 tests, 0 failures, 0 skipped**.
- Android Lint XML: **176 warnings, 0 errors** for Full Debug. The same report was emitted for Lite Debug. The most frequent warning source is existing `MainActivity.kt` (53 findings); the new Build259 MCP OAuth coordinator files produced no Lint findings in the inspected report.
- Full APK SHA-256: `906cfb6a9c3bc273a1a4635205ea3bbd38c78aa1ae8eecdcb22405bcdf8fafe5`; size 48,790,653 bytes (46.53 MiB).
- Lite APK SHA-256: `5411bc8acb90ccad70186f6f2730a218f892db1758eea79a6822e3198738e054`; size 25,976,755 bytes (24.77 MiB).
- Lite is 22,813,898 bytes smaller than Full (native LiteRT library is omitted/reduced in Lite).
- Lint warnings remain advisory; no warning suppression or blanket baseline acceptance is implied. Review warning categories and prioritize correctness/security-relevant items rather than mechanically fixing all style/performance notices.
- Diagnostics artifact: `NOUS-v1.10.213-Build259-source-run-920` and `nous-diagnostics-run-920`, available until 2027-01-04.



## Build262 final CI evidence — workflow #945 passed

- Full and Lite: 426 tests each; 0 failures, 0 errors, 0 skipped.
- CodeQL completed successfully; no SARIF artifact was present in the diagnostics bundle, so do not infer zero findings.
- Android Lint: 186 warnings, 0 errors. Nine new findings are in `PenpotOAuthEncryptedStore` (three `ApplySharedPref`, six `UseKtx`). They are caused by intentional synchronous `commit()` calls used to guarantee pending-state consumption and verify encrypted writes before browser/token progression. Keep the synchronous behavior; consider a narrow documented Lint suppression rather than changing to asynchronous `apply()`.
- Full APK: 48,823,465 bytes; SHA-256 `bcfd4da9ea3ede2df025206fc5fb81981073c44d9790673c1a258ceeab6d1cba`.
- Lite APK: 26,025,963 bytes; SHA-256 `806d76709a9ab2183cd0da2017602faea19fcaa1dc1303366461f155b0791607`.
- Workflow: https://github.com/rjmjr69/Nous/actions/runs/47539529477.

## Build263 current quality gate

- Workflow #950 passed Build263 patcher and validator; Gradle build and tests are running.
- The first run #949 stopped at the validator because it checked a Path object rather than the file text. This was a validator defect, not an application compile/test failure; corrected validator passed in #950.
- The new registry uses actual Penpot-generated 10-character lowercase Base32 IDs and models nullable file metadata plus `none/loading/ready` workspace states.
- The fixed metadata probe uses an explicit owner-pasted session ID; the app never sends a routed no-ID call, never auto-selects a sole tab, and never exposes raw `execute_code` to the model. The same `OwnerDataAccessGate` is checked at the UI, session-verification method, MCP query client and skill-pack execution boundary; background trigger paths without the shared owner gate fail closed. Owner lock/guest transition clears in-memory Penpot sessions and local UI state, with rechecks before token access, metadata registration and routed tool calls. A verified tab changing its `fileId` invalidates the previous owner selection, requiring a fresh tap before design reads.
- Build263 also closes the generic GET/token path for the official Penpot host and loads the bearer token only from the purpose-bound OAuth vault.
- Device gate remains: owner-authorized Custom Tabs consent, callback, encrypted token read-back, paste/verify/select a live tab, and prove guest/locked mode cannot view or manage Penpot account/session state.
