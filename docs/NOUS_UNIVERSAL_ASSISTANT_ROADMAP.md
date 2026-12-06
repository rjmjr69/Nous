# Live status — December 6, 2026
**Current integration branch:** `chore/github-ci-foundation` (PR #6 open, not merged)
**Current feature candidate:** `feature/build277-adaptive-accessibility-router-security`
**Design track:** `design/build279-living-interface-prototype`
**Repository safety:** GitHub branch metadata reports `main` protected; detailed protection settings are unreadable through the connected integration (403).
**Source-of-truth repair:** Recovered Gradle project is committed at `AetherAI/` on the integration branch, not yet on `main`.
**Build276:** run #1071 passed Full/Lite tests and APK assembly, Android Lint, and diagnostics upload. Debug APKs only; device/release acceptance remains separate.
**Build277:** run #1125 failed because Compose UI test assertions were missing from the unit-test classpath. Commit `a8d5f5ea` adds explicit `androidx.compose.ui:ui-test`; run #1129 is queued/pending. Run #1126 was in progress at last check. Do not mark Build277 green yet.
**PR #6:** latest head `f74ea865c5d1f7a747ea11c5a7452db068d0d4ae`; two Actions checks passed, but CodeRabbit PMD timed out after 180 seconds and the PR remains blocked/open.
**Continuity:** Read the Dropbox Paper **NOUS Project Control Center — Must-Do, Must-Read & Progress Log** in `/NOUS` at every new NOUS chat.
**Detailed current handoff:** [NOUS_STATUS_2026-12-06_BUILD277.md](NOUS_STATUS_2026-12-06_BUILD277.md).

> Historical sections below retain the build state as it was recorded at the time. Do not treat their older "current" labels or branch names as live status.

---

# NOUS — Current Development Status
**Updated:** December 4, 2026, 18:45 EST  
**Active integration branch:** [Build241 — Secure OpenRouter Unified](https://github.com/rjmjr69/Nous/tree/feature/build241-secure-openrouter-unified)  
**Latest CI:** [Run #838](https://github.com/rjmjr69/Nous/actions/runs/47449222005) — pending; final validator corrections are included.

## Verified parallel build matrix

| Build | Focus | CI | Tests | APK evidence |
|---:|---|---|---:|---|
| 236 | Exact-scope permissions + authenticated backup v4 + transactional restore | #804 passed | 313 / 61 suites | 46,143,474 B |
| 237 | OpenRouter universal endpoint routing + BYOK attestation | #808 passed | 306 / 64 suites | 46,127,090 B |
| 238 | Optional local runtime; Full/Lite variants | #816 passed | 307 Full + 307 Lite | 46,127,466 B Full; 22,051,034 B Lite |
| 239 | OpenRouter account quota intelligence | #827 passed | 316 / 66 suites | 46,143,474 B |
| 240 | Attempted Build239-to-Build236 security port | #829–832 failed at integration gates | No APK/test acceptance | Superseded; not a candidate |
| 241 | Build236 security/backup base + Build237/239 OpenRouter | #838 pending | Pending | Pending |

Successful tests have zero failures, errors and skips. All listed APKs are debug builds; CI success does not establish physical-device acceptance or production signing.

### Verified APK SHA-256
- Build236: `60e1b4dcfeba566a03ec8ca0cc045a25a5a38cb5ff073d646819f652d9738a37`
- Build237: `2690d4f5161db95695753cd0ac1d43bb35ae75a26bbe1c4d943207fd081dafad`
- Build238 Full: `4edd9c49862b404709463cfd6b6b4a388b5f90708a519cbe4cdaa31ced7fc098`
- Build238 Lite: `08c0dfa04afdc0f0fae795a3eb4c5ad591f77f7048ea687f4405bb373dcf0771`
- Build239: `8d28a750d5bcfb60ae85e75ccfb29537884c669aec4adfd782915bfc8dc22950`

## Parallel workstream boundaries
- Build236: secure workspace/backup/restore and exact-scope permissions.
- Build237 + Build239: OpenRouter provider routing and quota protection.
- Build238: optional local runtime and Full/Lite packaging.
- Build241: isolated combined candidate.
- Build240: retained failed experiment only. Its Build239 base lacked Build231 encrypted ResearchWorkspace restore APIs; Build241 uses the correct Build236 base.
- No automatic merging or overwriting of feature branches.

## Next actions
1. Complete Build241 CI run #838.
2. Correct only evidence-backed failures and rerun on Build241.
3. Inspect test XML, APK metadata/hash, source ZIP, CodeQL and Android Lint.
4. After Build241 passes, prepare Build242 to port Build238's optional local-runtime Full/Lite distribution onto the secure OpenRouter line.
5. Keep device acceptance, release signing and merge approval as separate owner gates.

---
## Roadmap reconciliation
The older Build236 'not started' section below is historical. Build236 is now a verified independent candidate. Build241 is the current secure OpenRouter integration branch. Build238 remains a separate Full/Lite local-runtime candidate.


## Build236 integration plan prepared — awaiting owner direction

A detailed no-code proposal is saved at docs/superpowers/plans/2026-12-04-build236-integrated-security-backup-capability.md. It recommends a new isolated branch based on Build231, then porting Build233 authenticated backup v4 and transactional restore hardening, Build235 capability planning, and Build230 exact-scope owner grants. It preserves existing branches and keeps capability grants, exact-action approvals and paid-use authorization separate. No Build236 branch or source code has been created.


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


## December 4 research addendum

New Scite/Firecrawl report: docs/NOUS_RESEARCH_REPORT_LEAST_PRIVILEGE_AGENT_AUTHORIZATION_2026-12-04.md. It covers AuthBench, ToolPrivBench, Elastic Least Privilege and Context-to-Execution Integrity. Main implementation consequence: model-selected tool/permission scopes are proposals only; the host must enforce sufficiency, exact scope, cost, provenance, invocation binding, expiry and revocation. A transient failure must never silently escalate to a broader or paid tool.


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
- Research usage snapshot: Firecrawl 777/1,000 remaining; Scite 150/250 used (100 remaining); MagicPath 46/50 used (4 remaining).
- Proposed Build236 follow-on: explicit required-effect/authority scopes, sufficiency-first then tightness selection, and no privilege escalation after transient failures. It is a proposal, not Build235 implementation.
- Main branch run #749 failed on legacy Build178 source archive because MainActivity Compose generated method exceeded the JVM method-size limit; this does not invalidate independently verified feature branches.
- All debug APKs remain unsigned for production and not device-tested. Do not merge feature branches without explicit review.


## Latest parallel development snapshot — December 4, 2026

### Verified builds
- **Build226 OpenRouter endpoint routing:** full CI passed run #739. APK/source/diagnostics are verified in Dropbox under /NOUS/Builds. Debug only; device test pending.
- **Build227 action provenance:** previously recorded full CI pass; integration remains branch-isolated.
- **Build228 encrypted Research Workspace:** full CI passed run #623; device migration/Keystore invalidation tests remain pending.
- **Build231 portable Research Workspace backup:** full CI passed run #716; 58 suites / 290 tests, zero failures/errors, CodeQL and Android Lint passed. Debug APK 46,110,706 bytes; SHA-256 8f08d99e90ffb3d1a66038b47e07031ca323412f4077a9305d0c6a4ec8e2879f. APK/source/diagnostics verified in Dropbox.
- **Build234 Capability Explorer:** full CI passed run #741. Debug APK/source/diagnostics verified in Dropbox.
- **Build233 portable backup v4 follow-on:** run #747 has passed Android build and unit tests; CodeQL passed and Android Lint is running. Final artifact verification pending.
- **Build235 capability-aware task planning:** run #751 is active in Android build/unit tests. No full CI pass yet.

### GUI research and concept lab
MagicPath board: https://www.magicpath.ai/files/479465882926596096
Five concept directions: Quiet Core, Context Appears, Quiet Signal, Adaptive Presence States and Owner-Led Adaptation. The fifth direction adds a reasoned suggestion, preview, pin/hide/not-now controls and undo. These are mockups only; no production UI code was changed.
Research report: docs/NOUS_RESEARCH_REPORT_ADAPTIVE_GUI_2026-12-04.md. New Scite/Firecrawl findings cover user-led adaptation, personalized GUI-agent reliability, accessibility, stable semantic IDs and AndroidX reuse.

### New least-privilege research
Scite and Firecrawl full-text research added AuthBench, ToolPrivBench, Elastic Least Privilege and Context-to-Execution Integrity findings to the mobile-agent security report and Build235 design. Proposed Build236 follow-on: explicit effect/authority scopes, sufficiency-first then tightness selection, no escalation to broader tools after transient failures, and exact manifest-bound approval. This is not silently included in Build235.

### Research tool balances (refreshed)
- Firecrawl: 777 / 1,000 credits remaining.
- Scite: 150 / 250 used; 100 remaining; trial reset December 11.
- MagicPath: 45 / 50 calls used; 5 remaining; weekly reset December 11.
- Four earlier Firecrawl feedback submissions were attempted honestly; individual refunds were not confirmed.
- Firecrawl trial cancellation reminder is active for December 7, approximately 11:10 p.m. Eastern; verify the account's actual billing deadline.

### CI caveat on main
Main-branch workflow run #749 failed because the only root source archive selected was legacy NOUS-v1.10.132-Build178.zip. Its old MainActivity Compose method exceeds the JVM method-size limit. This is a legacy main-archive issue and does not invalidate the separately verified Build226/231/234 feature builds or the active Build233/235 runs. Do not use the old main ZIP as a current release baseline.

### Working rules
Keep feature branches isolated; do not merge simply because parallel CI passes. Debug APKs are not release-signed or device-tested. Paid provider use remains owner-authorized only. AI-generated add-ons cannot self-approve or acquire owner credentials.

# NOUS Universal Assistant Roadmap

**Last updated:** December 4, 2026  
**Product direction:** Everything a personal assistant should be able to understand, coordinate or safely execute—"think big in a small package." Keep the Android app lightweight, free-first/local-first and owner-controlled.

## Product pillars

1. **Universal assistant:** one conversational entry point for research, planning, communication, device workflows and task execution.
2. **Real task execution:** typed tools, durable jobs, observable outcomes, retries and recovery—not just text that claims work was done.
3. **Modular add-ons:** declarative, permission-scoped integrations and workflows; AI may propose them but cannot approve or privilege itself.
4. **Persistent knowledge:** encrypted Research Workspace, provenance-aware sources, project memory and recoverable owner-controlled backups.
5. **Universal routing:** provider-neutral catalog, free-only routing, explicit paid authorization, tool calling and transparent provider/model diagnostics.
6. **Trust and safety:** immutable user intent, untrusted observation provenance, least privilege, exact approval, trajectory verification and audit records.
7. **Efficiency:** small APK, minimal dependencies, local capabilities first, bounded storage/network/battery use and no paid provider use without explicit consent.

## Verified build baseline and current branches

| Build | Branch | Version | State |
|---|---|---|---|
| 225 | feature/build225-agent-job-store-integrity | 1.10.179 / code 225 | Verified baseline; 268 tests passed; CodeQL and Android Lint completed |
| 226 | feature/build226-openrouter-endpoint-routing | 1.10.180 / code 226 | Blocked: compressed patch trailer/ISIZE mismatch; no source patch safely applied |
| 227 | feature/build227-action-provenance-envelope | 1.10.181 / code 227 | Full CI passed; APK generated; physical-device acceptance pending |
| 228 | feature/build228-encrypted-research-workspace | 1.10.182 / code 228 | Full CI passed; APK generated; real-device migration and portable export/import pending |

Build227 APK SHA-256: b224f30315f1397443972ea538def0e583b2d3390876b1bae578b1f536a644cb.  
Build228 APK SHA-256: d837f77e652f09815be980cbe911d790346e0f0545531dfed69b7752b751933b.

Dropbox archival of the latest Build227/228 artifacts remains pending. CI verification is not physical-device acceptance.

## Near-term build sequence

### Build226 — OpenRouter endpoint-aware Free Only routing

**Status:** Blocked by malformed compressed patch metadata. The decoder reaches the DEFLATE end marker but the stored uncompressed-size trailer does not match the decoded payload. The recovery path correctly fails closed; do not weaken CRC/ISIZE checks to force application.

Next:
- Regenerate the source patch from a clean verified baseline.
- Add a pinned SHA-256 for the uncompressed patch, zero-fuzz application and source validator.
- Enforce provider endpoint allowlists, no paid fallback, max_price zero and explicit paid-use authorization.
- Fail closed when no eligible free endpoint exists.

### Build229 — Trusted Intent Lock and Observation Trust Boundary

**Next priority; design grounded in the December 4 device-agent security research.**

- Freeze the original user request in host-owned task state before model planning.
- Bind plans, jobs, tools and approvals to the immutable task-intent identifier/hash.
- Classify accessibility nodes, screenshots/OCR, notifications, clipboard, app content, web pages and tool outputs as untrusted observations by default.
- Record source app/package, UI surface, visibility, timestamp, content hash and sensitivity.
- Prevent observed content or model-generated summaries from silently changing the task goal.
- Keep shell execution out of model-facing production tools; add static guards against arbitrary ADB/OS command sinks.
- Add negative tests for task-goal drift, multi-turn escalation, low-salience instructions and poisoned UI/tool observations.

### Build230 — Permission Necessity Broker

- Bind permission requests to the exact task step, package, capability, data type, scope and duration.
- Distinguish required from optional permissions.
- Model may explain/recommend but cannot grant permissions or authorize itself.
- Owner confirmation remains authoritative; changed scope invalidates approval.
- Add over-granting and false-refusal metrics.

### Build231 — Trajectory Verifier and Outcome Taxonomy

- Deterministic host checks for package identity, target, recipient, permission scope, approval binding and final state.
- Contextual judge only for ambiguous cases; never an authority.
- Track exposed/unexposed, executed, partial, defended, stalled, run failed and unverified outcomes.
- Record unauthorized side effects independently of task completion.
- Verify the actual final state before reporting success.

### Build232 — Multi-turn and Screen-Perception Red-Team Suite

- Four-turn escalation and low-salience prompt injection.
- Accessibility-tree metadata, hidden text, screenshot overlays and TOCTOU swaps.
- Notifications, messages, calendar/contact records, webpages and tool-output injection.
- Cross-app data transfer via typing, clipboard, share sheet and URI grants.
- Permission over-granting and nested-workflow scope expansion.
- Repeat runs and condition results on whether the malicious content was actually observed.

### Build233 — Portable encrypted Research Workspace backup/restore

- Owner-authorized encrypted export/import.
- Passphrase or separately protected recovery key; no silent cloud key export.
- Validate integrity, version migration and rollback behavior.
- Test device replacement, Keystore invalidation and restore failure.
- Never erase unreadable ciphertext automatically.

### Build234 — Device-control command boundary audit

- No model-facing arbitrary shell execution.
- Typed Android APIs and narrow host operations only.
- Static scans for Runtime.exec, ProcessBuilder, adb shell and unsafe command construction.
- Negative tests for argument injection and tool capability escalation.
- Development-only shell access must not enter production APK registration.

## Parallel workstreams to preserve

- Build206 capability-aware task intake and capability-gap integration.
- Build207/208 Research Workspace and source intelligence.
- Build209/214/215 OpenRouter provider-neutral catalog, tool loop and diagnostics.
- Build210/212 encrypted backup/restore.
- Build216/217 free-only and security hardening.
- Build223 Agent Task Center.
- Build224 durable agent jobs and WorkManager wake/reconciliation.
- Build225 job-store integrity.
- Build226 endpoint routing.
- Build227 action provenance.
- Build228 encrypted Research Workspace.

Do not let one hardening task freeze feature work. Use independent branches, one writer per branch, and integrate only after base/head comparison and CI.

## Research and development rules

Every chat and branch must read docs/NOUS_RESEARCH_STANDARDS.md before research or code changes. The standard requires:
- primary standards, official docs, peer-reviewed papers, preprints, university labs, source code, issues/PRs, industry/manufacturer material and practitioner/community posts;
- reading linked source material and relevant comments, not only search snippets;
- preserving low-profile and contradictory evidence as leads and verifying it;
- explicit evidence classes, limitations and confidence;
- tests and implementation consequences for material findings.

Current research reports:
- docs/NOUS_RESEARCH_REPORT_MOBILE_AGENT_EXFILTRATION_AND_TRAJECTORY_TESTING_2026-12-04.md
- docs/NOUS_RESEARCH_REPORT_AGENT_SECURITY_AND_DEVICE_TRUST_2026-12-04.md

## Release gates

1. Source validator and patch integrity.
2. Kotlin/Android compilation.
3. Complete unit test task and targeted security regression tests.
4. CodeQL and Android Lint.
5. APK versionCode/versionName, size and SHA-256 verified.
6. Source and diagnostics archives stored with provenance.
7. Physical-device acceptance for permissions, lifecycle, encryption migration, background jobs and actual UI behavior.
8. Release signing only after owner-approved key custody and protected CI secrets.


## Build229 opened

Branch feature/build229-intent-observation-boundary is now created from the verified Build227 baseline, target 1.10.183 / code 229. This is a design-only step; no runtime source changes or APK are claimed. The design and test plan are in that branch. Next: audit actual Build227 source, write failing tests, implement the intent lock and observation provenance boundary, then run full CI.


## Repository engineering priority override — December 6, 2026
**P0: GitHub source-of-truth migration.** Main currently builds only the old Build178 root ZIP. PR #6 is being changed to make main quiet on push, require committed AetherAI source for manual builds, preserve Build178 on archive/build178-snapshot-2026-12-06, and remove the root ZIP from the migration branch. This must pass latest-head PR CI and owner review before merge. Once merged, verify direct-source Full/Lite tests, lint and APK packaging from main.

**P1: Build277 adaptive UI, router and owner-security.** Continue test/CI validation of adaptive navigation, model-specific OpenRouter image eligibility and active-owner tool execution gating.

**P2: Port Build278 security work.** Build278's ZIP/patcher pipeline is not canonical and its last known CI had six test failures. Port individual reviewed changes onto AetherAI source and test them; do not merge the branch as-is.

**P3: OpenRouter tool-loop PR #5.** Address CodeRabbit changes-requested findings before integration.

**P4: GUI progression.** Convert Signal Loom desktop and phone designs into implementation-ready adaptive Compose components; phone navigation must use at least 48dp touch targets and proper selected semantics.
