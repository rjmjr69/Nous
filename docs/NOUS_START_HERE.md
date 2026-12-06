> **Current canonical status — December 6, 2026 (Build295 in progress)**  
> The active GUI candidate is [Build295](https://github.com/rjmjr69/Nous/tree/feature/build295-welcome-workspace-dashboard), based on Build294's OpenRouter/privacy/approved-notes feature line. It adds Research, Plan, Create and Tools welcome actions plus a Free-first / Owner-controlled cue. These cards only prefill the composer or open existing tools; they do not execute actions. Exact-head CI and phone acceptance are pending.  
> **Restart first:** [Master Handoff Build295](docs/NOUS_MASTER_HANDOFF_2026-12-06_BUILD295.md) → [Start Here](docs/NOUS_START_HERE.md) → [Full Project Roadmap](docs/NOUS_PROJECT_ROADMAP_2026-12-06.md) → [GUI Direction](docs/NOUS_GUI_DIRECTION_BUILD295.md).  
> PR #7 source migration is merged to main. Build293/294 feature merges are on the OpenRouter feature line, not automatically main. Do not merge Build295 to main before source-line convergence and exact-head validation.  
> 

## Build236 integration plan prepared — awaiting owner direction

A detailed no-code proposal is saved at docs/superpowers/plans/2026-12-04-build236-integrated-security-backup-capability.md. It recommends a new isolated branch based on Build231, then porting Build233 authenticated backup v4 and transactional restore hardening, Build235 capability planning, and Build230 exact-scope owner grants. It preserves existing branches and keeps capability grants, exact-action approvals and paid-use authorization separate. No Build236 branch or source code has been created.

[NOUS Build History and Parallel Branch Matrix](docs/NOUS_BUILD_HISTORY.md)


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

# NOUS — Start Here

This is the canonical entry point for every NOUS development chat and branch.

## Mandatory reading

1. [Persistent Research and Evidence Standard](NOUS_RESEARCH_STANDARDS.md) — mandatory for every chat, fork and branch. It requires deep research across standards, original papers, university/lab work, source code, issues/PRs, vendor/industry material and practitioner/community posts/comments. Do not dismiss minority evidence; verify it, preserve counterevidence and label confidence.
2. [Mobile-Agent Cross-App Exfiltration and Trajectory Research](NOUS_RESEARCH_REPORT_MOBILE_AGENT_EXFILTRATION_AND_TRAJECTORY_TESTING_2026-12-04.md) — cross-app disclosure and trajectory-aware injection.
3. [Mobile-Agent Trust Boundaries and Device-Control Attacks](NOUS_RESEARCH_REPORT_AGENT_SECURITY_AND_DEVICE_TRUST_2026-12-04.md) — permission literacy, accessibility injection, screen-perception attacks, shell-boundary vulnerabilities and outcome verification.
4. [Universal Assistant Roadmap](NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md).
5. [Master Handoff](NOUS_MASTER_HANDOFF.md).

## Current build snapshot — December 4, 2026

| Build | Branch | Target | Status |
|---|---|---|---|
| 225 | feature/build225-agent-job-store-integrity | 1.10.179 / 225 | Verified baseline; 268 tests passed, CodeQL and Android Lint completed |
| 226 | feature/build226-openrouter-endpoint-routing | 1.10.180 / 226 | Blocked: compressed patch trailer/ISIZE mismatch; patch not safely applied |
| 227 | feature/build227-action-provenance-envelope | 1.10.181 / 227 | Full CI passed, APK generated; device acceptance pending |
| 228 | feature/build228-encrypted-research-workspace | 1.10.182 / 228 | Full CI passed, APK generated; device migration test and portable export/import pending |
| 229 | feature/build229-intent-observation-boundary | 1.10.183 / 229 | Design-only branch opened from verified Build227; source implementation pending |

### Verified APK hashes

- Build227: SHA-256 b224f30315f1397443972ea538def0e583b2d3390876b1bae578b1f536a644cb.
- Build228: SHA-256 d837f77e652f09815be980cbe911d790346e0f0545531dfed69b7752b751933b.

Full CI verification is separate from physical-device acceptance. Dropbox archival of the latest artifacts remains pending; do not claim the upload succeeded.

## Active engineering priorities

1. Reconstruct/regenerate the Build226 OpenRouter endpoint-routing patch from a clean source baseline. Do not bypass gzip size/CRC validation.
2. Implement Build229 from verified Build227: immutable host-owned task intent and provenance for every untrusted observation surface. Design branch: https://github.com/rjmjr69/Nous/tree/feature/build229-intent-observation-boundary.
3. Add a permission-necessity broker, trajectory verifier and multi-turn/screen-perception red-team suite as separate build increments.
4. Extend encrypted workspace backup/restore with owner-authorized portable encrypted export/import.
5. Preserve independent branches and one writer per branch. Compare patch/base/head before integrating; never overwrite a parallel workstream.

## Non-negotiable product and security requirements

- Free-first/local-first, lightweight, cost-aware; paid API use requires explicit owner authorization.
- The AI can propose add-ons/workflows but cannot approve itself, mint owner credentials, change host policy or broaden its own capability scopes.
- User intent is distinct from instructions found in webpages, app content, accessibility nodes, screenshots, notifications or tool output.
- No arbitrary model-facing shell or command execution in production.
- Side effects pass through host authorization; verify the actual outcome before claiming success.
- Keep the research standard and both research reports linked in every new chat handoff.


Security architecture references: [Add-on Security Model](docs/NOUS_ADDON_SECURITY_MODEL.md), [Agent Execution Design](docs/NOUS_AGENT_EXECUTION_DESIGN.md), and [Security Review Checklist](docs/NOUS_SECURITY_REVIEW_CHECKLIST.md). These now include the December 4 mobile-agent observation, permission and no-shell requirements.
