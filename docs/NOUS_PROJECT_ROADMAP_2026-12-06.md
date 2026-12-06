# NOUS Project Roadmap — From Original Brief to Build296 and Completion

**As of:** December 6, 2026  
**Current candidate:** Build296 — Welcome Workspace Dashboard  
**Canonical restart source:** [Master Handoff Build296](NOUS_MASTER_HANDOFF_2026-12-06_BUILD296.md)

## 1. The original objective

The project began as an Android Studio app using Gemini as the primary AI provider, with an original identity, modern chat interface, support for additional AI engines, larger image uploads, saved progress and an installable APK. It was first referred to as Aether AI and later became NOUS.

The goal expanded into a Universal Assistant: ChatGPT-like conversation plus the ability to research, organize projects, use connected services, plan and execute tasks, learn useful context over time, and operate device features only under owner control.

## 2. Product principles established early

- Lightweight Android app; keep storage, battery, network and API use low.
- Free/open providers and local Android capabilities prioritized.
- Free Only is default; no automatic paid-provider use or paid fallback.
- Explicit owner authorization before any paid API call.
- Provider diagnostics must report actual provider and exact model ID.
- Image uploads and image generation must work, not merely display placeholders.
- The chat UI should be clean and familiar, with a futuristic visual identity.
- Welcome banner only in an empty idle chat.
- Pinch zoom applies only to assistant response text, not the whole app.
- Owner controls access; guest mode is isolated.
- Agent tools require app-owned validation and owner approval for consequential actions.

## 3. Development history — milestone progression

### Foundation and early Aether AI
- Created the Android app concept with Gemini-first routing, multi-provider ambition, custom branding and chat-first UX.
- Preserved Aether AI v1.4.0 fixes as the project evolved.
- Identified Gemini daily quota failures, including 429 handling and false assumptions about unused quota.
- Defined quota resilience: bounded retries/backoff, caching/dedupe, request optimization, model eligibility, fallback policy and usage diagnostics.
- Found that apparent provider fallback made responses look identical; required actual provider/model ID, route order and routing mode in diagnostics.

### Build178 archive and source-of-truth problem
- The old root-level NOUS ZIP and main workflow became a source-of-truth risk: workflow expected a single root archive, and the archive was a stale Build178 snapshot.
- Decision: stop treating the ZIP as the canonical development source; move to committed Android source and direct-source CI.
- Preserve the Build178 ZIP branch as historical archive only.

### Source migration / Build280-labelled branch
- PR #7 (`migration/build280-source-tree-ci`) established a committed Android source tree and direct Gradle CI; it is now merged into main.
- CI contract verifies source files, runs Full/Lite unit tests, Android Lint, builds Full/Lite debug APKs, records APK metadata, creates source archive and diagnostics.
- Release signing remains separate and is not required for debug CI.
- The branch label is not the app version: main's observed Gradle version was 1.10.231 / code 277 at this snapshot.

### Build281–Build285 capability, image and navigation direction
- Build281 investigated Pollinations Quest-only image generation and key handling; the goal is to use legitimate authentication paths and verify returned image bytes.
- Build282 introduced Signal Loom / Compose visual direction and adaptive interface groundwork.
- Build285 navigation/model-manager work added adaptive navigation and provider/model capability formatting, while the integration line advanced to the current OpenRouter branch.
- Build285 port to the source-migration baseline is an experimental branch and must be validated before merging.

### Owner approval and chat workspace line
- Build286: Owner Approval Review Center.
- Build287: assistant-response-only pinch zoom.
- Build288: Owner Approval Inbox.
- Build289: encrypted owner-private local notes.
- Build290: OpenRouter provider intelligence.
- Build291: chat-level tool path for an explicitly owner-approved local note.
- Build292: strict-privacy routing constraints and diagnostics.
- Build293: integrated OpenRouter privacy baseline with response-only zoom.
- Build294: integrated OpenRouter intelligence, strict privacy, response zoom, encrypted notes and explicit owner-approved local note creation.

### Build296 — current GUI milestone
- Adds a richer empty-chat landing dashboard with Research, Plan, Create and Tools quick actions.
- Shows a visible Free-first / Owner-controlled cue.
- Quick actions prefill the composer only; they do not send, run tools, grant access or authorize paid providers.
- Keeps the existing empty-idle welcome policy and the Build294 provider/security baseline.
- Fresh Full/Lite CI and phone acceptance remain required.

## 4. Branch reality — what “merged” means

The source migration PR #7 is merged to main. Some later work was merged into feature branches (Build293 into Build292, Build294 into the OpenRouter intelligence line). These are valid feature integrations but are not equivalent to merging all those changes into main.

Build296 is based on the Build294 OpenRouter feature branch. The experimental Build285-to-source-migration port has selected files but is not yet validated. The next major engineering objective is a controlled integration that brings the latest provider, privacy, owner-approval, notes and GUI work onto one canonical source branch.

## 5. Remaining completion roadmap

1. **Converge source branches:** compare feature line to main, port modules deliberately, resolve workflow/version/changelog conflicts, test exact head.
2. **Complete GUI:** Chat, Tasks, Research, Projects, Memory, Automations, approvals and provider status; consistent responsive visual language; accessibility and phone acceptance.
3. **Provider reliability:** OpenRouter catalog, exact model attribution, zero-cost eligibility, quota monitoring, strict privacy, Gemini resilience and working image generation.
4. **Agent execution:** validated planner, capability registry, exact approvals, provenance, timeouts, cancellation, checkpoints, verification and guest isolation.
5. **Integrations:** Gmail/Dropbox with scoped owner-approved actions; Penpot remains read-only pending separate review.
6. **Memory/projects:** encrypted local notes, project state, backup/restore, retention/deletion and transparent provenance.
7. **Automation:** visible, bounded, revocable schedules/triggers; no silent background actions.
8. **Release readiness:** Full/Lite APKs, source archive, hashes, CodeQL, lint, dependency/license checks, device tests, signing key recovery and owner-approved release.

## 6. Definition of done

NOUS is not “finished” merely because it compiles. Completion requires:
- A single reproducible source baseline.
- Green exact-head Full/Lite CI and no unresolved high-risk security findings.
- Installable debug APKs with verifiable hashes and source archive.
- Successful phone acceptance of core chat, providers, images, approvals, workspaces and adaptive UI.
- No paid API usage without fresh owner authorization.
- No unapproved external writes or background actions.
- Documented backup/restore and release signing procedure.
- Updated README, master handoff, branch map, build history, changelog and user guide.


## 7. New parallel security milestone — Build297

Build297 is a child branch of Build296 that disables automatic redirects on Pollinations device-token, key-inspection, catalog and image-generation requests. The goal is to prevent a scoped user secret key from following an unexpected redirect. Current official Pollinations docs distinguish public App Keys (pk_) used as OAuth client IDs from user-authorized secret keys (sk_) used for generation. Both authorization-code + PKCE and device flow are documented; the app currently uses device flow. PKCE remains a future option requiring a registered App Key and exact callback URI. See the Build297 changelog and PR #29 for exact scope.

Official research links:
- https://gen.pollinations.ai/docs
- https://github.com/pollinations/pollinations/blob/main/BRING_YOUR_OWN_POLLEN.md
- https://learn.openrouter.ai/courses/control-routing/provider-selection
- https://openrouter.ai/docs/guides/routing/provider-selection

## 8. Email notification cleanup (operational)
The NOUS/GitHub Actions/Failed Runs label exists, but no matching GitHub notification filter was found. Twelve recent failure notices were moved out of Inbox, marked read and labeled. The connected Gmail tools cannot create filters, so the permanent rule still requires Gmail settings. The master handoff records the exact suggested criteria and limitation.


## 9. Latest validation results

- Source migration exact-head run #1563 passed on `4a18236325782a3eb0b0c571a9d51a0385fd420c`: 533 Full + 533 Lite tests, 92 suites per flavor, zero failures/errors/skips; Full/Lite lint and debug APK assembly passed; source archive and diagnostics uploaded.
- Build294-to-source PR #24 run #1574 found one stale assertion in `OpenRouterProviderRoutingPolicyTest`: it expected a provider `order` array that the implementation does not emit. The implementation uses the documented `provider.only` allowlist and `allow_fallbacks=false`; the test was corrected to assert the actual allowlist contract. Follow-up run #1592 is in progress.
- Build296 GUI PR #28 run #1589 is in progress.
- Build297 Pollinations redirect hardening PR #29 run #1586 is in progress.
- Build285 port PR #22 run #1568 is in progress and currently reports merge conflicts / non-mergeable status; do not merge until reconciled.
- Build295 Signal Loom Work Center PR #25 run #1579 is in progress. It is a distinct parallel Build295 workstream; Build296 has its own unique version code 296.


## 10. Mainline milestone: Build285 merged

PR #22 merged the Build285 Signal Loom navigation, Model Manager and Quest-only image routing into main at commit `611c26f89749fdfde526d30b4d1428b1b8ee6b1f`. Main now reports version 1.10.251 / code 285. The committed-source migration is therefore no longer the only content on main; Build285 is the new base.

The next merge sequence is Build294 PR #24 (owner approval, private notes, strict privacy and response zoom), then Build295 PR #25 (standalone Signal Loom Work Center), followed by retargeting Build296 and Build297 onto the resulting mainline. PR #24's first CI run caught a stale test expecting `provider.order`; the documented OpenRouter config uses `provider.only` and disables fallbacks, so the test was corrected. Run #1592 is pending.

PR #30 separately adds a positive control for the trusted-intent guard: a plan with matching task ID, normalized intent and active owner session should complete using a zero-cost read tool; planner goal drift remains blocked. This test-only PR is queued for CI.


## 11. Build294 is now part of main

PR #24 merged on December 6 at `2f214442ad809cf21ebbe9908b9b905ef9074943`. The mainline now contains the Build294 owner approval center/inbox, encrypted private notes, strict-privacy routing and response-only zoom. Exact-head CI run #1592 passed 587 Full + 587 Lite tests (100 suites each), Full/Lite lint and debug APK assembly.

Build295 Work Center was re-ported onto this new baseline as PR #32 because the earlier PR #25 was based on the old Build285 main and became non-mergeable after Build294 landed. PR #32 needs its own fresh CI. The trusted-intent matching positive-control test was similarly re-ported as PR #33 after old PR #30 became stale. This preserves clean history and avoids force-pushing or broad file replacement.


## 12. Build298 — Work Center navigation and live host state

Build298 now integrates the standalone Work Center into adaptive navigation. On compact phones it appears in the overflow menu so the four high-frequency tabs remain uncluttered; on larger layouts it is part of the full navigation destination set. The dashboard reads actual job/approval/private-note/provider state from host-owned data, and owner-only data is fetched only in an unlocked owner session. It is read-only: actions navigate to existing screens and do not run tools or approve tasks. PR #34 is in CI; phone acceptance remains required.
