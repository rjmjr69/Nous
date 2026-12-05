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
- Add Android Lint with a reviewed baseline; the first run found three fatal backup-rule configuration findings and 158 warnings. Build215 removes the redundant Tink keyset exclusions without adding the keyset to backups, and hardens both JavaScript-enabled WebViews. Track remaining warnings separately.
- Add Gradle dependency insight/reporting and dependency-update visibility.
- Add deterministic patch-script validation: Python syntax checks, clean-archive application, second-pass idempotency, and explicit anchor failure rather than silent partial edits.
- Add tests for routing consent, secret redaction, guest/owner separation, tool schema validation, approval expiry/replay, restore boundaries, cancellation, provider transcript integrity, signed/encrypted OpenRouter reasoning preservation, exact-model pinning and bounded tool-output envelopes.
- Keep a device acceptance checklist for install/update signature continuity, startup, chat, image generation, provider routing, backup/restore and owner/guest behavior.

### Layer 2 — CodeRabbit (connected; permission scope not verified as read-only)

- CodeRabbit completed a changed-file review of PR #5, selecting 11 workflow, patcher and documentation files. It did not review the Kotlin source extracted from the versioned ZIP.
- A later full-review attempt on PR #4 failed because the documentation-only pull request was already closed; it produced no completed code review.
- CodeRabbit's GitHub App permissions have not been verified as read-only. The bot can post PR review comments/statuses, and its standard integration documentation requests write permissions. Do not enable Autofix or grant Contents: Read & write. Pause further CodeRabbit runs until the owner confirms the installed permission screen; continue independent read-only review and CI analysis meanwhile.
- Treat bot output as review evidence, not authority. A human/project-owner review remains required.

### Layer 3 — GitHub CodeQL (advisory CI integration added)

- The Build215/216 workflow initializes CodeQL for `java-kotlin` after the versioned ZIP has been extracted and all source patches have been applied; it analyzes the same Gradle-built source tree used for the APK. Build216 run #569 passed APK compilation, 213 unit tests, CodeQL and Android Lint. Follow-up #578 adds explicit IANA IPv6 special-purpose tests and passed APK compilation, 216 unit tests, CodeQL, advisory Android Lint and artifact upload. The code-scanning alert count is not exposed through the downloaded artifacts, so do not claim zero alerts.
- The first rollout is non-blocking while extractor compatibility and findings are verified. Do not treat a failed/unavailable CodeQL upload as a clean scan. The current build workflow remains push-only because it can access private development-signing secrets; a separate secretless PR-scanning workflow is a follow-up before making CodeQL a required PR gate.
- Use manual build mode so CodeQL observes the actual Gradle compilation. The repository ZIP itself is not the scan target.
- The latest published CodeQL support note found during rollout lists Kotlin 2.4.20 support; NOUS uses Compose plugin 2.4.21. Successful initialization is encouraging but does not prove the Kotlin extractor works; the first completed analysis must confirm compatibility before this becomes a required gate.
- Review workflow permissions, avoid exposing secrets to untrusted pull-request code, and pin third-party actions to immutable SHAs where practical.

**Current review coverage note — 2026-12-03:** CodeRabbit's PR #5 review covered only 11 changed workflow/patcher/docs files, not the Kotlin source embedded in the versioned ZIP. Independent review identified account-billing and DNS-rebinding risks; Build216 implements fail-closed Free Only classification and DNS pinning. Run #552 exposed five unit-test failures; fixes passed in #569. Run #578 adds explicit IANA IPv6 special-purpose tests and has passed source validation, APK compilation, 216 unit tests, CodeQL, advisory Android Lint and artifact upload. Do not claim a complete repository review: CodeRabbit did not inspect the Kotlin source ZIP, CodeQL alert counts are not exposed here, and targeted manual review remains ongoing.

### Layer 4 — Dependency and supply-chain checks

- **Dependabot:** weekly GitHub Actions update PRs are now enabled through `.github/dependabot.yml`. Gradle dependency alerts/update PRs remain deferred because the Gradle manifests are inside the source ZIP and are not visible as normal tracked manifests. Dependabot PRs need a separate secretless validation workflow before automatic merge decisions are considered.
- **OSV-Scanner or equivalent free scanner:** evaluate Gradle dependency lockfiles/SBOMs and report known vulnerable versions.
- Generate an SBOM for release candidates; record dependency versions and license metadata.
- Review transitive dependencies before adding libraries. Prefer platform APIs and existing project utilities when they meet the need.
- Never auto-merge dependency updates that alter security-sensitive behavior or Android toolchain versions.

### Layer 5 — Independent code-quality analysis (select one after trial)

Evaluate **SonarQube/SonarCloud** and **JetBrains Qodana** against the same representative Kotlin source and test report. Select at most one as the primary maintainability analyzer initially; avoid overlapping subscriptions, duplicate warnings and unnecessary CI minutes. Prefer free/self-hosted options only if their maintenance cost is lower than their value.

### Layer 6 — Optional external security review

Evaluate **Snyk** only if its free allowance and data-sharing terms are acceptable. Do not upload private user data, production credentials, signing keys or proprietary artifacts. It is optional and must not block progress if account setup, billing or permissions require owner action.

## Artifact provenance and dependency integrity — research update, 2026-12-03

The next supply-chain improvement should bind the APK digest to the exact source commit and GitHub Actions workflow using GitHub artifact attestations, then verify the attestation before long-term archival or release. GitHub documents attestations as signed provenance claims containing repository, workflow, commit and triggering-event context; SBOMs can be associated with the attestation when a trustworthy dependency inventory is available.

Research findings:
- GitHub's current `actions/attest` replaces the older `actions/attest-build-provenance` and `actions/attest-sbom` wrappers. It uses short-lived Sigstore certificates and requires narrowly scoped `id-token: write`, `attestations: write`, and `artifact-metadata: write` permissions for the attestation job.
- The repository is public, so the documented public-repository availability path applies; verify actual repository plan/feature availability in CI rather than assuming success.
- Do not grant these permissions to every job. Prefer a separate post-build attestation job with only the required permissions, downloading the exact APK artifact from the same run.
- Pin the attestation action to a verified full commit SHA (or a verified immutable release reference) after checking the upstream release and its transitive workflow dependencies. Mutable tags alone are not sufficient supply-chain protection.
- A checksum proves byte identity but not builder identity. Attestation adds provenance; verification must still compare the expected subject digest and repository/workflow identity before archival.
- Gradle dependency verification and dependency locking solve different problems: verification checks downloaded artifact checksums/signatures; lockfiles stabilize resolved versions. Bootstrapping verification metadata trusts the dependencies currently resolved, so generated entries must be reviewed against independent official sources before enforcement.
- Do not add a CycloneDX/SBOM plugin blindly. First retrieve the exact Build222 source archive, inspect Gradle manifests and dependency resolution, then select a generator that works with the actual Gradle/AGP versions without introducing unnecessary runtime dependencies. A build-time plugin is preferable to an app runtime dependency only after compatibility and supply-chain review.

Sources:
- GitHub artifact attestations: https://docs.github.com/en/actions/concepts/security/artifact-attestations
- GitHub attest action: https://github.com/actions/attest
- GitHub secure use of Actions: https://docs.github.com/en/actions/reference/security/secure-use
- OWASP DevSecOps repository hardening: https://owasp.github.io/DevSecOpsGuideline/
- Gradle dependency verification: https://docs.gradle.org/current/userguide/dependency_verification.html
- Gradle dependency locking: https://docs.gradle.org/current/userguide/dependency_locking.html

Status: research/design only. No attestation permissions, third-party actions, SBOM tooling or new dependencies have been added yet. This work should be implemented as a least-privilege CI-only milestone after the corrected retention workflow passes and the Build222 artifact transfer is complete.

## Repository enforcement added

- `.github/pull_request_template.md` requires a security/owner-control checklist, verification results and documentation status for each pull request.
- [NOUS Security Review Checklist](NOUS_SECURITY_REVIEW_CHECKLIST.md) covers paid-provider consent, secrets, tool execution and approvals, memory/restore, WebView/network boundaries, Android reliability and CI evidence.

## Rollout sequence

### Phase A — Stabilize the current Build215 work

1. Keep the last successful Build214 APK as the verified baseline while Build215's expanded tool-loop, reasoning-transcript, WebView and backup-rule changes pass compile and test gates.
2. Resolve failures from the actual CI log and patch script; do not install an artifact from a failed run.
3. Re-run the full workflow and inspect the APK artifact, checksum, test counts, Android Lint report, CodeQL result and signing certificate.
4. Ask the owner only for phone-side acceptance that cannot be automated.

### Phase B — Establish the quality gate

1. Add this document to the active project index and keep build history current.
2. Add a machine-readable CI quality checklist and Android Lint report.
3. Add source/patch idempotency and secret-scanning checks.
4. Verify the advisory CodeQL run against the post-patch Kotlin/Android source; then enforce reviewed high-confidence findings.
5. Keep Dependabot GitHub Actions updates enabled; add Gradle dependency alerts and an SBOM when Gradle manifests/lockfiles become directly discoverable.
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

## Build216 security review and active work

- The independent Build214 source audit found that static model-level flags do not prove account billing tier. Gemini, Mistral, Groq, Cerebras and Pollinations must fail closed under Free Only until the exact API account/key has a verified no-cost entitlement. OpenRouter remains governed by fresh live model pricing; local models remain eligible.
- The source-preview fetcher validated DNS before the HTTP client performed a second lookup. Build216 pins the validated address set to the connection and repeats validation for every redirect.
- Further confirmed review candidates are notification-reply handle cleanup/expiry, background heartbeat access to notification previews while owner-locked, encryption of owner memory/conversations at rest, SMS permission release compliance, and strict rejection of over-limit OpenRouter tool-call batches.
- Scope note: the current audit is a targeted first-pass review of extracted source and high-risk modules, not a line-by-line certification of every source file. CodeQL and Android Lint reports are required evidence, not substitutes for manual review.

## Current repository constraint

The current repository default branch is still a Build178 ZIP baseline. The active Build215 development branch contains the current CI patch sequence and project documentation, but Android source is still extracted from an archive and modified by ordered Python patch scripts in CI. CodeQL therefore runs only after extraction and patching. Dependabot currently monitors GitHub Actions only; Gradle dependency automation must wait until the source tree/manifests are made visible to GitHub. Quality tools must target the actual post-patch source tree. Repository structure and branch state must be rechecked before each implementation step.

**Build217 integration:** `feature/build217-integrated-from-build216` carries notification privacy changes on top of the latest Build216 IPv6 hardening. Run #579 passed all four source-patch validators and idempotency checks; APK build and tests are running.

**Build217 integrated build:** run #579 passed Build214/215/216/217 source validation, APK compilation, 222 unit tests, CodeQL, advisory Android Lint and artifact upload. It is the authoritative candidate because it includes the latest IPv6 hardening. APK SHA-256: `40a5318f8f72b871cff320be94fb9df4a67f2ec9a2a900906827adab8189dd04`.

**Build218 run #581:** all source patch validators and idempotency checks passed; CodeQL initialization succeeded. The Gradle build, 11 new strict parser/coordinator regression tests, full unit suite, CodeQL analysis, Android Lint and artifact verification are pending.


## Build220 — restore and navigation usability

- Make restore discovery a one-time-per-version prompt, not a launch-time recurring modal. Preserve owner-invoked restore from Settings. A locked backup must remain available for manual restore even when the startup prompt has already been handled.
- Keep the main destinations reachable from the chat surface through persistent bottom navigation; hide only when the keyboard is open, guest mode is active, or the owner explicitly selects chat-focus mode.
- Add lifecycle regression tests and validate on a physical Android device, including fresh install, update, ordinary relaunch, manual restore and navigation from Chat.

## Build221 — assistant availability and durable task resumption

- Owner approved an always-available *experience*, not an unrestricted always-running process. Use event-driven Android APIs, WorkManager for deferrable durable work, and foreground execution only for specific owner-started tasks that truly require it.
- Existing source already includes an opt-in WorkManager heartbeat (disabled by default, 15–720 minute interval), owner-session checks and approval-draft queueing. Build221 should improve transparency, task resumption and policy enforcement rather than duplicate this foundation.
- Never keep the app alive by continuous polling, hidden services or unnecessary wake locks. Respect Doze, Battery Saver, background-start restrictions and foreground-service types.
- Revalidate owner session, guest isolation, Free Only/provider billing, task expiry and fresh single-use approvals after every process restart. Persist task progress, not reusable approval grants.
- See [Build221 Assistant Availability](NOUS_BUILD221_ASSISTANT_AVAILABILITY.md) for phased implementation and acceptance tests.


## Build220 verification — 2026-12-03

- Run #585 succeeded on `feature/build220-restore-navigation-ux`; the post-patch source compiled and all 245 unit tests passed (52 suites, no failures/errors/skips).
- CodeQL analysis completed successfully. Alert count is not asserted from workflow status alone.
- Android Lint report contained 157 Warning-severity issues and no fatal findings; retain the report and triage incrementally rather than mechanically rewriting all warnings.
- APK artifact was downloaded and inspected: 46,028,786 bytes; SHA-256 `09dd06148013ef94e69e86d9274366766ab8bad3757a2e8becacb90f24193cff`.
- Restore/navigation policy tests passed, but physical-device lifecycle and layout acceptance remain outstanding.


## Build221 first-stage checkpoint implementation

- Added encrypted checkpoint persistence using the existing Tink/Android Keystore vault with purpose-specific associated data.
- Checkpoints are bounded (20 tasks, seven-day TTL, 128 KiB plaintext, bounded goal/summary/step metadata) and record only verified step identifiers.
- Process-death recovery moves all nonterminal work to `INTERRUPTED_NEEDS_REVIEW`; approvals, owner-session identity, credentials, tool arguments and tool outputs are excluded.
- Executor transition recording is optional and backwards-compatible at the constructor boundary.
- Static validation and patch idempotency passed locally against the exact Build220 source archive. Gradle could not be run locally because Gradle distribution DNS resolution is unavailable; GitHub Actions verification is pending.
- Remaining: CI compilation/tests, device Keystore test, review UI and WorkManager integration. No automatic resume or always-on foreground service is included.


## Build222 — production checkpoint integration and owner review

- Wire the existing encrypted checkpoint recorder into the production agent runtime; tests must exercise the real executor-to-recorder path.
- Run process recovery once per app process, not once per Activity instance. Complete recovery before the first new task executes.
- Gate recovery visibility and dismissal behind a live owner session; guest sessions receive no owner task data.
- Show only interrupted goal, safe progress summary, and verified-step count. Dismissal removes the recovery note only.
- Never persist or restore approval grants, owner-session identifiers, credentials, tool arguments or tool outputs. Never auto-resume/replay interrupted tasks.
- Build222 CI must compile the Android app, execute unit tests, run CodeQL and Android Lint, and archive the source/APK/diagnostics. Physical-device acceptance of Keystore behavior and Activity/process recreation remains separate.
- WorkManager scheduling, user-visible long-running work and device testing remain a later phase; no always-on service is introduced here.


### Build222 implementation refinement — storage thread policy
- Run checkpoint recovery, encryption/decryption and synchronous persistence off the main thread using `Dispatchers.IO`.
- Static validation now asserts that both process recovery and executor/checkpoint recording are dispatched to IO.


## Build archive retention and legacy recovery
- Archive every 50-versionCode milestone starting at 201.
- Keep the latest 10 milestone sets and permanently preserve every x01 anchor (201, 301, 401, 501, ...).
- Preserve selected useful stable/security/major-feature builds as additional fallback exceptions.
- Archive only APK, canonical matching source, compact build metadata/checksums and essential diagnostics; exclude caches, duplicates and secrets.
- GitHub artifacts: 30-day ordinary staging; 90-day staging for milestone builds. Dropbox is the durable archive.
- Before rotation, inventory exact paths/hashes and never delete x01 anchors or designated useful fallbacks.
- Full policy: `docs/NOUS_BUILD_ARCHIVE_RETENTION.md`.


## OpenSSF Scorecard — Build254 CI-only workstream (2026-12-04)

A new isolated branch, feature/build254-openssf-scorecard, adds .github/workflows/scorecard.yml using the official OSSF Scorecard GitHub Action. The action is free for public repositories. It measures repository/supply-chain controls that complement CodeQL and Android Lint: pinned dependencies, dangerous workflows, token permissions, dependency-update automation, branch protection, security policy and other Scorecard checks.

The workflow has no PR trigger because upstream describes PR triggers as experimental and several checks are default-branch-only. It runs on default-branch pushes, weekly schedule and branch-protection changes. Workflow-level permissions are empty; only the single job receives contents: read, security-events: write and id-token: write. No PAT, app secret, paid API or runtime dependency is introduced.

Version note: v2.6.0 was not adopted because the upstream issue tracker reported a GHCR image-manifest 404. The branch pins the v2.5.0 action source by full SHA and records the remaining internal versioned-image-tag limitation. See docs/NOUS_RESEARCH_REPORT_BUILD254_OPENSSF_SCORECARD_2026-12-04.md.

**Status:** feature branch only. No score or findings are claimed until the owner approves integration and the default-branch workflow completes. Scorecard is diagnostic; findings require risk-based triage, not automatic mass changes.


## Penpot MCP connector security gates — Build256 research (2026-12-05)

A future NOUS Penpot integration must treat the official remote MCP server as an untrusted external tool provider and preserve NOUS as the reference monitor. Penpot 2.20 OAuth uses PKCE and explicit owner consent; credentials must be stored with Android Keystore/Tink protection, never logged or placed in source/diagnostics. The connector must fail closed on invalid issuer/state/callback/token/session metadata.

Penpot exposes execute_code, which executes JavaScript in the live design plugin context and can mutate the user's file. The model must never receive this raw tool. NOUS will expose only host-authored typed allowlisted operations. Writes require explicit owner approval bound to exact arguments, file/session, single-use nonce and short expiry. Use scratch files, named save versions, one-operation steps, validation and visual export checkpoints. Design content/tool results are untrusted and cannot grant permissions or change policy.

Implementation is staged: Build256 read-only transport/discovery and size measurement; Build257 OAuth/credential lifecycle; Build258 allowlisted host gateway and approval tests. No paid service, VPS, local MCP server or paid inference is required. See docs/NOUS_PENPOT_MCP_CLIENT_ARCHITECTURE_2026-12-05.md.
