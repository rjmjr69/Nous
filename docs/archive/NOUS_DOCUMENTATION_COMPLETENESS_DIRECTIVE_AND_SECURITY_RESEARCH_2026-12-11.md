# NOUS Documentation Completeness Directive and Security Research
**Record date:** 2026-12-11 (UTC)  
**Documentation-only milestone:** Build362  
**Branch:** `docs/build362-documentation-completeness-directive`  
**Base main commit:** `534470ebc6f253c9699d3583b7a9c34a3493cb03`  
**Requested by:** Project owner  
**Recorded by:** ChatGPT / NOUS engineering assistant

## 1. Permanent directive: documentation completeness

Every change to NOUS source code, build configuration, dependency declarations, runtime policy, agent behavior, prompts/directives, security controls, UI behavior, CI workflows, or release packaging MUST be accompanied by current documentation.

At minimum, every change record must state:
- Date/time (UTC), build/milestone number, branch, commit SHA, and author/requester.
- What changed, why it changed, and the affected modules/files.
- The governing owner directive or requirement.
- Tests and exact-head CI run IDs, including pass/fail results.
- Whether the result is implemented, compiled, unit-tested, CI-verified, integrated, or physically device-verified. These states must never be conflated.
- Security/privacy implications, permissions, network/provider behavior, and any remaining risk.
- Dependency/library name, old and new versions, compatibility evidence, and rollback path when applicable.
- Artifact identity and checksums when APKs or archives are produced.

Update the relevant project records in the same work session: README/current checkpoint, roadmap, project map/workstream tracker, engineering change log/build history, and continuation/master handoff. Keep the records consistent. If one canonical document is unavailable, record the limitation and update the accessible canonical source; do not silently omit the change.

No code/directive change is complete until its documentation is committed alongside the change or in a clearly linked documentation commit. Documentation must use the actual build number, branch and commit; never infer a build number from a PR number. Documentation-only milestones must be labelled documentation-only and must not imply a new APK or source build.

## 2. Current repository truth (verified 2026-12-11)

- Main README identifies mainline as **Build334**, version **1.10.321**, versionCode **334**, at merge commit `534470ebc6f253c9699d3583b7a9c34a3493cb03`.
- Open development has progressed through **Build361**; therefore Build361 is the highest observed feature milestone, not the mainline build.
- Build361 PR #133, branch `security/build361-agent-job-owner-read-gate`, head `9a0afa2cca33094e0f229fd132a801bdcf182e67`: exact-head PR CI run **48878055542 passed**. The owner-session gate is validated by CI but PR is draft/unmerged.
- Build360 PR #132, branch `security/build360-process-death-clean-mainline`, head `e3735a7ca60c5283ede920320d09f0728ecbfe80`: exact-head Android CI **48877454869 passed** and force-stop/no-replay process-death workflow **48877454855 passed**. PR is draft/unmerged.
- Build359 PR #131 AppFunctions/KSP compatibility: CI **48877051146 passed**; draft/unmerged.
- Build358 PR #130 OpenRouter invalid paid-budget state guard: CI **48876643958 passed**; draft/unmerged.
- Build357 PR #129 minimal conversation-first GUI: CI **48876506675 passed**; draft/unmerged.
- Build356 PR #128 Tink/R8 keep-rule narrowing: CI **48876251240 passed**; draft/unmerged.
- Build355 PR #127 Ktor 3.6.2 clean-mainline update: CI **48876228217 passed**; draft/unmerged.
- Build354 PR #126 Activity Compose/Core KTX update: CI **48876090263 passed**; draft/unmerged.
- Build353 PR #125 Compose BOM update: CI **48877233999 failed** at “Record APK metadata”; do not mark complete until diagnosed and exact-head CI passes.
- Build352 PR #124 Lifecycle 2.11.1: CI **48876899763 passed**; draft/unmerged.
- Build351 PR #123 owner-request attention priority: CI **48875569481 passed**; draft/unmerged.
- Build350 PR #122 AppFunctions safe-exposure policy: CI **48877674273 passed**; draft/unmerged.
- Build349 PR #121 compact-height owner attention: CI **48875296602 passed**.
- Build348 PR #120 minimal adaptive conversation UI: CI **48874261969 passed**.
- Build345 PR #117 and Build346 PR #118 are open, non-draft PRs with CI passes, but are not merged.
- Earlier PRs #112 and #102 are open, non-draft process-death/current-mainline validation efforts; do not treat PR-open as integrated.

**Integration rule:** Do not merge based solely on a passing run. Recheck exact head SHA, base freshness, review comments, dependency order, conflicts, security gates, and device acceptance. Owner direction authorizes merging completed validated branches in dependency order, not bypassing these gates.

## 3. Adaptive GUI research and implementation direction

Owner feedback: the current UI is too busy. The target is a minimal, sleek, modern, adaptive, conversation-first experience. The chat surface is primary; secondary capabilities should appear contextually rather than as a permanent wall of controls.

Research findings:
- Android's adaptive guidance treats window size as dynamic during rotation, fold/unfold, multi-window and resizing. Layout decisions should react to the app window's current size class, not a fixed device model.
- Compact phones should default to one conversation pane and a minimal navigation affordance. Medium/expanded widths can progressively expose a rail or supporting/list-detail pane only when useful.
- Preserve a single source of truth for navigation and pane state; avoid duplicating navigation logic between compact and expanded layouts.
- Test compact, medium and expanded widths, compact height/landscape, split-screen, font scaling, keyboard visibility, display cutouts and accessibility services.
- The Material 3 Adaptive stable release documented by AndroidX is 1.3.0 (2026-08-12); 1.4.0-alpha03 is not a production default. Because previous NOUS work rejected an adaptive dependency over APK-size concerns, first measure method count, DEX/APK delta, dependency graph and Lite impact before adopting it. A lightweight window-size abstraction using existing Compose/window APIs remains a valid alternative.
- Build348/349/357 are the latest minimal conversation-first GUI and compact-height owner-attention workstreams. CI passes do not constitute owner visual approval or device acceptance.

Design acceptance criteria:
1. Idle state: one clear prompt and unobtrusive navigation; no dashboard clutter.
2. Active conversation: messages and composer dominate; secondary tools remain discoverable but collapsed.
3. Contextual reveal: show approvals, task status, diagnostics and capability controls only when relevant.
4. Adaptive layout: compact one-pane; medium/expanded progressively reveal navigation/supporting panes without overwhelming the phone.
5. Accessibility: dynamic type, TalkBack semantics, touch target sizing, contrast, reduced motion and keyboard navigation.
6. Owner control: no autonomous task execution or permission expansion hidden behind UI adaptation.

## 4. Security research and non-negotiable model

“Hack-proof” cannot be honestly guaranteed for any general-purpose Android application. NOUS should instead pursue defense in depth, explicit threat modelling, measurable verification, secure defaults, containment and rapid recovery. Do not advertise absolute immunity.

Use OWASP MASVS as the mobile security verification baseline, covering storage, cryptography, authentication, network, platform interaction, code, resilience and privacy. Map requirements to testable controls and record justified exceptions.

Priority controls:
- **Owner identity/session:** central owner-session gate for all private data, job decryption, credential access, connector use and privileged actions. Guest mode must not read owner-only state. Fail closed when owner state is missing, expired, corrupt or ambiguous.
- **At-rest secrets:** Android Keystore non-exportable keys; prefer StrongBox where available, verify actual security level and provide a documented fallback. Encrypt sensitive databases/backups with authenticated encryption; bind keys and payload identity to manifests; test corruption, rollback and restore.
- **Authentication:** require fresh owner authentication for high-risk key use and sensitive approvals; use bounded session lifetime, explicit revocation and process-death invalidation where required. Never treat a UI-hidden control as authorization.
- **Authorization:** capability-based, least-privilege grants with narrow scopes, expiry, provenance, replay protection and explicit user approval. Separate read, write, external-send, purchase/payment, install and destructive capabilities. No silent privilege escalation.
- **Agent execution:** signed/validated action envelopes, strict tool schemas, idempotency keys, bounded retries, cancellation propagation, durable checkpoints and replay defenses. Treat model output, webpages, documents and connector responses as untrusted data—not instructions that override policy.
- **Network/provider:** TLS with platform trust validation; no permissive trust-all clients; redact credentials and sensitive prompts from logs; bound response size/time; validate endpoint allowlists and redirect behavior; keep paid providers disabled unless explicitly approved. Fail closed on invalid budget/quota state.
- **Backup/restore:** authenticated manifest and payload consistency, preflight before overwrite, anti-rollback/version checks, owner identity binding, and no restoration of owner credentials that bypasses re-authentication.
- **Supply chain/build:** pin and review dependencies, generate CycloneDX SBOM, verify artifact checksums, scan secrets and runner-local paths, protect signing keys outside CI logs/artifacts, and use reproducible/traceable builds where feasible. Never distribute debug/unsigned artifacts as release-secure.
- **Resilience:** obfuscation and tamper signals are defense-in-depth only; they do not replace server/device trust, authorization or secure storage. Avoid destructive anti-tamper behavior that locks out the owner.
- **Verification:** static analysis, dependency vulnerability review, unit/property tests, malformed-input fuzzing, backup corruption tests, process-death/replay tests, owner/guest matrix, network error/redirect tests, and manual review of high-risk crypto/auth code.

### Device trust limits

Android Keystore makes key extraction harder and may keep key material inside a TEE or StrongBox; a compromised OS/process may still invoke a key on-device unless authorizations constrain use. Hardware-backed status must be checked, not assumed. Key attestation verification must validate the certificate chain, trusted root and revocation status. Attestation can be unavailable or vendor-specific on some devices; degrade safely without falsely claiming hardware assurance.

### Security release gates

No release/security-complete label until:
- Every MASVS-relevant control is mapped to implementation and evidence.
- Owner/guest and session-expiry tests pass.
- Process death, cancellation, replay and corruption tests pass.
- Secret scan and SBOM review pass.
- Exact release artifact signature and checksum are verified.
- No unresolved critical/high security finding remains without explicit owner-approved risk acceptance.
- Device verification is separately recorded.

## 5. Current security priorities

1. Build361 owner-session gate for agent-job decryption (CI pass; draft PR #133).
2. Build360 force-stop/process-death replay proof (CI and dedicated recovery run pass; draft PR #132).
3. Build358 fail-closed paid-budget state guard (CI pass; draft PR #130).
4. Build356 Tink/R8 keep-rule narrowing (CI pass; draft PR #128).
5. Diagnose Build353 APK metadata workflow failure (run #48877233999).
6. Continue AppFunctions safe-exposure and tool/agent authorization review (Build350/359).
7. Keep security review independent from GUI and dependency work; do not block all parallel work on one unresolved issue.

## 6. Sources consulted (2026-12-11)

- Android app security best practices: https://source.android.com/docs/security/best-practices/app
- Android Keystore: https://developer.android.com/privacy-and-security/keystore
- Hardware-backed key attestation: https://developer.android.com/privacy-and-security/security-key-attestation
- Adaptive window size classes: https://developer.android.com/develop/adaptive-apps/guides/use-window-size-classes
- Adaptive apps overview: https://developer.android.com/develop/adaptive-apps/guides/get-started-with-adaptive-apps
- Compose Material 3 Adaptive release notes: https://developer.android.com/jetpack/androidx/releases/compose-material3-adaptive
- OWASP MASVS: https://mas.owasp.org/MASTG/ and https://mas.owasp.org/MASVS/

## 7. Build362 record and remaining work

Build362 is a documentation-only milestone on this branch. It does not change application source, dependencies, runtime behavior, APK versionCode, signing, or release status.

Next implementation work should continue independently:
- Security: continue from Build361/360/358; inspect exact source diffs and test coverage before integration.
- GUI: review Build357/348/349 patches for actual phone clutter reduction and contextual navigation; request owner visual acceptance only after a usable APK is built.
- Dependencies: diagnose Build353 metadata failure and verify the Ktor/Compose/Activity/Lifecycle updates as isolated changes.
- Integration: preserve current mainline Build334 until approved branches are cleanly integrated; don't describe PR builds as mainline.
- Documentation: append every subsequent source/directive/dependency change to this directive's change ledger and keep roadmap, map, build history and handoff synchronized.
