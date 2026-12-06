> **Current canonical status — December 6, 2026 (Build295 in progress)**  
> The active GUI candidate is [Build295](https://github.com/rjmjr69/Nous/tree/feature/build295-welcome-workspace-dashboard), based on Build294's OpenRouter/privacy/approved-notes feature line. It adds Research, Plan, Create and Tools welcome actions plus a Free-first / Owner-controlled cue. These cards only prefill the composer or open existing tools; they do not execute actions. Exact-head CI and phone acceptance are pending.  
> **Restart first:** [Master Handoff Build295](docs/NOUS_MASTER_HANDOFF_2026-12-06_BUILD295.md) → [Start Here](docs/NOUS_START_HERE.md) → [Full Project Roadmap](docs/NOUS_PROJECT_ROADMAP_2026-12-06.md) → [GUI Direction](docs/NOUS_GUI_DIRECTION_BUILD295.md).  
> PR #7 source migration is merged to main. Build293/294 feature merges are on the OpenRouter feature line, not automatically main. Do not merge Build295 to main before source-line convergence and exact-head validation.  
> 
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
## Current handoff rules
- Preserve one writer per feature branch; do not merge parallel work automatically.
- Read the branch's own status, roadmap and research before editing.
- Free Only remains default; paid use requires explicit owner authorization.
- Capability grants, exact action approvals and paid-use authorization are separate.
- Model tool calls are untrusted proposals; only app-owned handlers execute.
- CI debug APKs are not production-signed or device-accepted.
- Continue research, implementation and verification autonomously; request physical device access or approval only when genuinely required.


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

# NOUS Master Handoff — December 4, 2026

This is the canonical project handoff for the next NOUS development chat.

## Mandatory persistent research instructions

Read docs/NOUS_RESEARCH_STANDARDS.md before researching or editing. It is project-wide and applies to every branch and future chat. The owner explicitly requires broad, deep research: university/lab papers, standards, original source code, vendor/manufacturer material, issue threads, community posts and comments. Do not dismiss low-profile evidence because of source prestige or popularity. Follow links, read the original material as far as possible, preserve contradictory evidence, classify confidence and translate findings into tests.

Current research reports:
- docs/NOUS_RESEARCH_REPORT_MOBILE_AGENT_EXFILTRATION_AND_TRAJECTORY_TESTING_2026-12-04.md
- docs/NOUS_RESEARCH_REPORT_AGENT_SECURITY_AND_DEVICE_TRUST_2026-12-04.md

## Product direction

Build a universal personal assistant: everything a personal assistant should understand, coordinate or safely execute—think big in a small package. NOUS should remain lightweight, free-first/local-first, cost-aware and owner-controlled. Paid APIs require explicit authorization. AI-generated add-ons are untrusted proposals and cannot approve themselves, access owner credentials, change host policy or broaden capabilities.

## Verified builds

- Build225: NOUS 1.10.179 / code 225; 268 tests passed, CodeQL and Android Lint completed. Verified baseline.
- Build227: NOUS 1.10.181 / code 227; GitHub Actions run #613 passed full compilation/unit-test task, CodeQL, Android Lint and APK generation. APK SHA-256 b224f30315f1397443972ea538def0e583b2d3390876b1bae578b1f536a644cb. Not phone-tested.
- Build228: NOUS 1.10.182 / code 228; GitHub Actions run #623 passed full compilation/unit-test task, CodeQL, Android Lint and APK generation. APK SHA-256 d837f77e652f09815be980cbe911d790346e0f0545531dfed69b7752b751933b. Not phone-tested.

Dropbox archival for latest Build227/228 artifacts remains pending. Do not claim transfer success. The artifact links and CI runs are in the respective build branches and GitHub Actions.

## Active branches

### Build226 — OpenRouter endpoint routing
Branch: feature/build226-openrouter-endpoint-routing  
Target: 1.10.180 / code 226  
State: current CI run failed before applying source patch because the compressed patch trailer's uncompressed-size field did not match the decoded DEFLATE payload. Recovery correctly fails closed. No Build226 APK is verified. Regenerate patch from a clean baseline; do not weaken gzip integrity checks.

### Build227 — Action Provenance and Authorization Envelope
Branch: feature/build227-action-provenance-envelope  
State: full CI passed. Adds task-scoped provenance, exact action binding, verified-output lineage and owner/guest/paid-use gates. Remaining: physical-device tests, host-owned approval UI, broader provenance for all observation surfaces and external-write integrations.

### Build228 — Encrypted Research Workspace
Branch: feature/build228-encrypted-research-workspace  
State: full CI passed. Adds device-bound Android Keystore-backed encryption and atomic migration from the old plaintext workspace key. Corrupt/blank encrypted records fail closed; migration failure retains legacy data; UI does not claim a save if encrypted commit fails. Remaining: physical-device migration/key-invalidation tests and portable encrypted export/import through backup/restore.

## Immediate next engineering work

1. Repair Build226 by regenerating a clean OpenRouter endpoint-routing patch. Enforce provider endpoint allowlists, max_price zero, disabled paid fallbacks and explicit paid-use authorization.
2. Start Build229 from the verified Build227 source: host-owned immutable task intent plus untrusted-observation provenance for accessibility nodes, screenshots/OCR, notifications, clipboard, app content and tool outputs.
3. Add Build230 permission-necessity broker, Build231 trajectory verifier/outcome taxonomy and Build232 multi-turn/screen-perception red-team tests.
4. Extend Build210/212 backup/restore with owner-authorized encrypted workspace export/import (Build233).
5. Add production no-shell policy guard and source scan (Build234).

## Important research findings

- Permission-literacy research shows task-completion pressure can lead to over-granting; prompts alone are inconsistent.
- MobileWorldSafety distinguishes executed, partial, defended, stalled and run-failed outcomes and evaluates actual environmental injection.
- OS-Sentinel's hybrid deterministic/contextual validation is a useful design pattern, but a contextual model is not an authorization authority.
- CORA-style risk scoring may recommend confirm/reflect/abort; it cannot grant permission.
- AXIS shows multi-turn escalation can erode single-turn guardrails.
- Not an A11y demonstrates accessibility-layer injection and context drift in tested Android agent frameworks.
- (A)I Sees What You Don't documents screen-perception and misused-channel attacks, including screenshot races and host command injection in evaluated frameworks.
- GitHub advisory GHSA-6ppj-5886-4f26 / CVE-2026-105788 documents a separate high-severity authenticated ADB shell injection issue in Microsoft UFO Mobile MCP. It is not a NOUS vulnerability, but establishes a strict no-model-facing-shell requirement.

## Tool and plugin status

- Firecrawl: connected and working for developer research and paper retrieval. A search-feedback action refunded one Firecrawl usage credit; this is a usage credit, not money or a cash refund.
- Scite: connected and working for literature search, citation context and claim checking.
- Context7: plugin registry reports installed and user-enabled, but its documentation actions are not exposed to this chat session. Treat as partially available; use official docs and Firecrawl until actions surface.
- Superpowers: skills are available and being used for systematic debugging, test-first development and verification.
- CodeRabbit: review skill is available, but CLI was not installed and the install host was unreachable from the build environment; no CodeRabbit review is claimed.
- Dropbox: connected, but latest artifact transfer has not completed. Do not claim Dropbox upload success.
- Additional add-ons: do not add another cloud analytics or telemetry service to the core app now. PostHog may be considered later for opt-in beta analytics/feature flags, but privacy and cost tradeoffs must be reviewed first. Keep GitHub as source of truth.

## Build and release honesty

Distinguish designed, implemented, local-test-passed, CI-verified, APK-generated, phone-tested and released. Never invent test totals, build success, artifact transfer, merge or device acceptance. One writer per branch. Preserve branch history and do not overwrite concurrent work.


## Build229 branch opened — December 4, 2026

Branch feature/build229-intent-observation-boundary is now open from the verified Build227 baseline, target NOUS 1.10.183 / code 229. It is design-only; no runtime source changes or APK are claimed. Read docs/NOUS_BUILD229_INTENT_OBSERVATION_BOUNDARY_DESIGN.md and BUILD229_TEST_PLAN.md in that branch. Before coding, audit the actual Build227 source and write failing tests. The goal is a host-owned immutable task intent, untrusted observation provenance and production no-shell guard.


Security architecture references on the canonical main branch: docs/NOUS_ADDON_SECURITY_MODEL.md, docs/NOUS_AGENT_EXECUTION_DESIGN.md and docs/NOUS_SECURITY_REVIEW_CHECKLIST.md. These include the December 4 requirements for untrusted observations, immutable task intent, permission necessity, no model-facing shell and trajectory verification.


### Firecrawl feedback ledger — December 4
A separate official AndroidX release-note search returned no web hits and consumed 0 credits. I submitted an honest BAD feedback record describing the missing official release-note/BOM results; the service confirmed 0 credits refunded for that search (no credit had been consumed). No results were fabricated or repeatedly down-rated. The current Firecrawl balance remains 777/1,000.
