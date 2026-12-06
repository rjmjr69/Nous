> **December 6, 2026 — current development:** Build296 is the GUI welcome-dashboard candidate; Build297 hardens Pollinations credential redirects; Build298 wires the Work Center into adaptive navigation. Their exact-head CI is in progress. PR #22 merged Build285 and PR #24 merged Build294 to main (1.10.281 / code 294). Source migration run #1563 passed: 533 Full + 533 Lite tests (92 suites each), Full/Lite lint and debug APK assembly.  
> **Restart documents:** [Master Handoff](docs/NOUS_MASTER_HANDOFF_2026-12-06_BUILD296.md) · [Full Roadmap](docs/NOUS_PROJECT_ROADMAP_2026-12-06.md) · [GUI Direction](docs/NOUS_GUI_DIRECTION_BUILD296.md) · [Branch Inventory](docs/NOUS_BRANCH_INVENTORY_2026-12-06_BUILD296.md).  
> **Current PRs:** [Build295 Work Center #32](https://github.com/rjmjr69/Nous/pull/32) · [Build296 GUI #28](https://github.com/rjmjr69/Nous/pull/28) · [Build297 Pollinations security #29](https://github.com/rjmjr69/Nous/pull/29) · [Trusted-intent test #33](https://github.com/rjmjr69/Nous/pull/33) · [Build298 Work Center navigation #34](https://github.com/rjmjr69/Nous/pull/34). Source migration PR #7 is merged to main; feature-branch merges are not automatically mainline merges.  
> 
> **Current canonical status — December 6, 2026 (Build296 in progress)**  
> The active GUI candidate is [Build296](https://github.com/rjmjr69/Nous/tree/feature/build296-welcome-workspace-dashboard), based on Build294's OpenRouter/privacy/approved-notes feature line. It adds Research, Plan, Create and Tools welcome actions plus a Free-first / Owner-controlled cue. These cards only prefill the composer or open existing tools; they do not execute actions. Exact-head CI and phone acceptance are pending.  
> **Restart first:** [Master Handoff Build296](docs/NOUS_MASTER_HANDOFF_2026-12-06_BUILD296.md) → [Start Here](docs/NOUS_START_HERE.md) → [Full Project Roadmap](docs/NOUS_PROJECT_ROADMAP_2026-12-06.md) → [GUI Direction](docs/NOUS_GUI_DIRECTION_BUILD296.md).  
> PR #7 source migration is merged to main. Build293/294 feature merges are on the OpenRouter feature line, not automatically main. Do not merge Build296 to main before source-line convergence and exact-head validation.  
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
[NOUS Build History and Parallel Branch Matrix](docs/NOUS_BUILD_HISTORY.md)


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

# nouse
Making AI Easy

## NOUS development

- Start with [docs/NOUS_START_HERE.md](docs/NOUS_START_HERE.md).
- Every development chat and branch must follow [docs/NOUS_RESEARCH_STANDARDS.md](docs/NOUS_RESEARCH_STANDARDS.md).
- The active development handoff and roadmap are maintained on the current feature branch; see Start Here for direct links.


## December 4, 2026 — Mobile-agent cross-app security research

New primary-paper research report: [MobiBound and MobileProbe](docs/NOUS_RESEARCH_REPORT_MOBILE_AGENT_EXFILTRATION_AND_TRAJECTORY_TESTING_2026-12-04.md).

Key consequences:
- Read access is not disclosure permission. Sending data to a second app, recipient or service is a distinct action requiring destination-aware authorization.
- Prompt-only constraints and task classifiers are not security boundaries. MobiBound measured residual cross-app exfiltration under every evaluated external defense.
- Security testing must verify whether data reached a receiving app independently of task completion.
- Environmental injection tests must be trajectory-aware: if a malicious surface was not encountered, classify the run as unexposed rather than resistant.
- Extend Build227 with typed provenance references, transformation-aware lineage, host-owned approval UI, destination-aware disclosure gates and cross-app outcome-oracle tests.
- Keep unknown provenance fail-closed for external destinations. Test clipboard, share sheets, URI grants, accessibility, notifications, OCR and semantic reconstruction as separate pathways.
- Context7 is now part of the persistent research protocol for version-sensitive library/API work; WorkManager scheduling delays define earliest eligibility, not exact execution time.

The report distinguishes arXiv evidence, Scite metadata-only coverage, secondary discovery results and NOUS-specific hypotheses. Do not claim complete defense until relevant adversarial tests pass.


## December 4, 2026 — New device-agent security findings

A second research report covers permission over-granting, Android accessibility-layer prompt injection, invisible screen content, screenshot races, authenticated ADB shell injection and trajectory-aware safety evaluation: [Mobile Agent Trust Boundaries and Device-Control Attacks](docs/NOUS_RESEARCH_REPORT_AGENT_SECURITY_AND_DEVICE_TRUST_2026-12-04.md).

Current build state:
- Build227 / 1.10.181: full CI passed; APK SHA-256 b224f30315f1397443972ea538def0e583b2d3390876b1bae578b1f536a644cb.
- Build228 / 1.10.182: full CI passed; APK SHA-256 d837f77e652f09815be980cbe911d790346e0f0545531dfed69b7752b751933b.
- Build226 / 1.10.180: OpenRouter endpoint-routing branch remains blocked by a malformed compressed patch trailer; no APK produced by the current run.

Build229 is planned from the verified Build227 baseline: host-owned task-intent lock and untrusted-observation provenance. See Start Here for branch links and the persistent research standard.


Build229 design branch is now open: https://github.com/rjmjr69/Nous/tree/feature/build229-intent-observation-boundary. It is based on verified Build227 and is currently design-only; no runtime source changes or APK are claimed. The focus is immutable host-owned task intent, untrusted observation provenance and a production no-shell guard.


Security architecture references: [Add-on Security Model](docs/NOUS_ADDON_SECURITY_MODEL.md), [Agent Execution Design](docs/NOUS_AGENT_EXECUTION_DESIGN.md), and [Security Review Checklist](docs/NOUS_SECURITY_REVIEW_CHECKLIST.md). These now include the December 4 mobile-agent observation, permission and no-shell requirements.
