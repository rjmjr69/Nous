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
