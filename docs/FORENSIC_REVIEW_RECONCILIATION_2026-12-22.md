# NOUS Forensic Review Reconciliation — 2026-12-22

## Source and limits

Independent report: `nous_forensic_review.pdf`, titled **NOUS: Forensic Code Review**, reviewed 2026-12-22 against `main` at `40a2357c6`. The reviewer describes a targeted static review only: no Android build, device run, emulator test, dependency scan, line-by-line MainActivity or agent/vault/provider review, and not a penetration test. Do not treat its static findings as runtime validation.

This reconciliation checks the report against current repository files on `main` and the active Jarvis branch `feature/jarvis-connected-agent-ui-20261221`. Product fixes below remain branch-only until merged and exact-main validation succeeds.

## Findings and current disposition

| ID | Severity | Finding | Reconciliation / disposition |
|---|---|---|---|
| F1 | High | Published APKs are debug variants | CONFIRMED on main and Jarvis branch. Root release workflow downloads Full/Lite debug APK artifacts and explicitly labels published assets debug-variant previews. Main CI currently assembles debug APKs while running release R8 minification separately. This is not a production release pipeline. Replace publication input with signed, minified Full/Lite release APKs; fail if APK manifest reports debuggable. |
| F2 | High | Signing falls back to debug key | CONFIRMED. Root release workflow explicitly permits all four `NOUS_DEV_SIGNING_*` secrets to be absent and then publishes debug-signed previews. Whether secrets are configured cannot be inspected here. Fail closed when signing identity is absent or incomplete. Record expected certificate SHA-256 and verify both Full/Lite APKs against it. Do not rotate the key or ask the owner to reinstall until the Build380 signing certificate has been identified and continuity proven. |
| F3 | Medium | Updater cannot see prereleases | CONFIRMED. `AppUpdateManager.normalizeManifestOrGithubUrl` converts GitHub release URLs to `/releases/latest`; the release workflow publishes prereleases. Select a release explicitly by opt-in/channel and build number, or change publication policy only after preview/stable semantics are decided. Do not silently expose prereleases as stable updates. |
| F4 | Medium | Custom manifest reports updates incorrectly | CONFIRMED in pre-fix source: the final `else -> true` advertised an update when version information was absent or equal. FIXED on this branch in updater commit `7f5ba593a56baaa42a6b7afed9736fbd19c134b1` and tests commit `9bd744fc58894e477c1dbae6e7261d66cfe2f709`. Equal/missing/older versions now return false; name-only updates require a strictly newer numeric dotted version. Await exact-head CI. |
| F5 | Medium | Update digest is not independent authentication | CONFIRMED concern. The SHA-256 digest is delivered by the same manifest/release API response as the APK URL. Download has no explicit size cap; after digest/ZIP checks it launches the package installer without prechecking package ID, versionCode and signing-certificate fingerprint. Add bounded manifest/download sizes and inspect APK metadata/signing certificate before installer launch. Preserve Android signature continuity; never treat a response-supplied digest as an independent trust anchor. |
| F6 | Medium | Very broad device privilege | PERMISSIONS CONFIRMED in manifest (SMS read/receive/send, direct calling, fine location, camera, microphone, install packages, and accessibility service). However, this is an intentional part of the sideload-first phone-assistant capability roadmap. Do not remove capabilities wholesale. Audit actual use, enforce owner approval for every sensitive action, default special access off, and consider separate opt-in capability groups/flavors only with product and regression review. |
| F7 | Medium | Oversized MainActivity | Report states 12,109 lines / about 30% of main Kotlin source. Not independently remeasured in this targeted reconciliation. Track extraction by feature; prioritize updater, OAuth, and tool execution boundaries. Avoid a broad refactor during Jarvis integration. |
| F8 | Low | Broad exception handling | Report states 388 matching lines. Not independently enumerated in this pass. Audit credential, journal and action-execution paths first; always rethrow coroutine CancellationException and surface actionable errors. |
| F9 | Low | Broad R8 keep rule | ALREADY CORRECTED in current main and Jarvis branch: `proguard-rules.pro` no longer blanket-keeps `com.aetherai.app.data.**`; it documents narrow reflection/serialization retention and keeps R8 usage evidence. Close as stale finding unless later source reintroduces it. |
| F10 | Low | Stale workflow and missing license | NESTED WORKFLOW CONFIRMED at `AetherAI/.github/workflows/build.yml`; it uses floating action tags and duplicates the root workflow. Root LICENSE absence is reported by reviewer but was not independently checked here. Remove nested workflow only after checking for any external caller/dependency; decide and document license/rights statement. |
| F11 | Low | Wider file sharing and web surface than needed | FILE PATHS CONFIRMED: `file_paths.xml` exposes cache root and entire external cache. Narrow to dedicated purpose-specific subdirectories after locating all FileProvider URI consumers. Social WebView subframe policy remains to be inspected. |

## Ordered engineering actions

### Gate 0 — Release safety before distributing another public APK

1. Preserve owner-tested Build380 and identify its installed signing certificate fingerprint.
2. Change release workflow to build and publish minified Full/Lite release variants, not debug variants.
3. Require a complete persistent owner signing identity; no debug-key fallback.
4. Verify APK is not debuggable, package IDs, version codes, SHA-256 and expected certificate fingerprint. Fail publication on any mismatch.
5. Ensure the build workflow produces the exact release artifacts and supply-chain evidence consumed by publication.
6. Do not rotate signing keys or require uninstall/reinstall without explicit owner approval and a verified data-preservation plan.

### Gate 1 — Updater integrity

1. Fix F4 (implemented on Jarvis branch; await CI).
2. Resolve F3 with explicit preview/stable channel semantics.
3. Add size limits for manifests and APK downloads.
4. Verify package ID, versionCode, signing certificate and digest before launching Android installer.
5. Add tests for prerelease selection, stable selection, wrong package, wrong version, certificate mismatch, oversize download and digest mismatch.

### Gate 2 — Least privilege and code review

1. Audit actual use of SMS, calling, install packages and accessibility capabilities; keep intentional Jarvis capabilities behind explicit opt-in and per-action approval.
2. Narrow FileProvider exposure after mapping every consumer.
3. Inspect social WebView subframes, navigation and external-intent behavior.
4. Extract MainActivity incrementally, not as a risky rewrite.
5. Audit cancellation and exception handling in credentials, journal and tool-execution paths.
6. Resolve nested workflow/license governance.

### Gate 3 — Evidence required

- Fresh exact-head Full/Lite unit tests, lint, R8 and release APK assembly.
- APK manifest debuggable flag, package/version metadata, SHA-256 and certificate fingerprint evidence.
- Dependency vulnerability scan (the independent review says its OSV attempt was blocked/incomplete).
- Process-death/no-replay validation.
- Independent review of final source and physical-device acceptance.
- Exact-main CI after merge.

## Safety / integration policy

- Keep Jarvis/A2A product work moving; do not let the audit trigger a broad rewrite.
- Do not merge validation-only PRs (#295/#296).
- Do not call a branch-only repair integrated.
- Preserve Build380; no replacement APK is approved by this review.
- Report only verified commit, exact-head CI, artifact, signing, and review evidence.

## Current branch-only repair

F4 repair is in:
- `7f5ba593a56baaa42a6b7afed9736fbd19c134b1` — updater logic
- `9bd744fc58894e477c1dbae6e7261d66cfe2f709` — regression tests

Both are on `feature/jarvis-connected-agent-ui-20261221`, stacked on PR #283. They are not merged and do not yet constitute a verified build.


## Repair update — 2026-12-24

The previous 2026-12-22 repair paragraph overstated release-workflow completion. A fresh review of the current `.github/workflows/release.yml` confirms that **F1/F2 remain unresolved**:
- When signing secrets are absent, the workflow still succeeds with debug-signed preview APKs.
- APK selection still targets debug Full/Lite variants rather than dedicated minified release APKs.
- The workflow prints signer certificates but does not compare them with a required owner-approved expected fingerprint.
- The workflow publishes GitHub releases with `--prerelease`; therefore **F3 publication-channel alignment also remains unresolved** while the updater maps general GitHub release URLs to `/releases/latest`.

Do not describe stable publication, persistent owner signing enforcement, expected-certificate verification or the absence of debug fallback as implemented. The earlier F1/F2/F3 statements above are superseded by this correction. Keep the release gate closed until workflow source, exact artifacts, signing identity and channel behavior are actually repaired and verified.

Other branch-only findings:
- **F4:** updater version-comparison repair and regression tests remain on this branch; exact-head validation is pending.
- **F5:** the updater integrity improvements remain subject to exact source review and tests; do not treat a manifest-supplied digest as an independent trust anchor.
- **F11:** FileProvider now has purpose-specific cache paths for exports, updates and camera captures. Camera output is created under `cacheDir/camera/`; the matching provider path was added in the 2026-12-24 GUI follow-up.
- **F10:** inactive nested workflow removal remains branch-only and requires exact-head validation; license/rights decision remains open.

The connected-agent branch is synchronized with PR #210 at `cbb20173f8920db4d3103808d3611cc1e2ebfa6b` by two-parent merge commit `2101628666e330b9038c82ad892cd82671c3e779`. Fresh A2A review findings (journal transaction races, wall-clock rollback, cancellation-safe receipt persistence, recovery guard ordering and related UI/consent issues) remain open. No merge, stable release, owner signing verification or Galaxy S23 acceptance is claimed.

### F6 permission/approval audit — 2026-12-22

Targeted source trace confirms `PhoneCommandExecutor.execute` first requires an active owner session and calls `NousDeepControlGuard.authorizeAndRecord` for phone actions. Screen read and UI automation additionally require timed arming; `NousAccessibilityControlService` independently checks armed state and foreground package allowlisting, with financial/credential app keyword blocks. The guard defaults to accessibility locked OFF and per-action confirmation enabled. Phone call/SMS outcomes are staged for explicit confirmation rather than sending/placing immediately. These safeguards were present; the weakness was missing focused regression coverage, not absence of all controls.

Added `AetherAI/app/src/test/java/com/aetherai/app/data/NousDeepControlGuardTest.kt` with tests for locked defaults, expiry, financial/credential package blocks, explicit allowlisting, and blank/unknown foreground packages. Commit: `d0f8b6e08a78c13958142d24204b19a4a5ff8170`. This is branch-only until exact-head Android CI passes. Further audit remains necessary for confirmation UI wiring and every capability's permission request/use path; do not remove intended Jarvis permissions wholesale.
