# NOUS Master Handoff — December 6, 2026 — Build296

**Status snapshot:** 2026-12-06  
**Current GUI candidate:** [feature/build296-welcome-workspace-dashboard](https://github.com/rjmjr69/Nous/tree/feature/build296-welcome-workspace-dashboard)  
**Build296 base:** Build294 / `feature/openrouter-provider-intelligence` at `6798784a68762caf798da8c28617e9c8f1bbcaa9`  
**App version:** 1.10.283 / versionCode 296  
**Source-migration validation:** run #1563 passed on the migration branch; PR #22 subsequently merged Build285 to main. PR #30 now adds a separate trusted-intent matching positive-control test and is pending CI.  
**GUI candidate validation:** pending until Build296 push/PR CI completes.

> This is the restart document. Read this first after any extended pause. It deliberately distinguishes merged-to-main work, feature-branch integrations, unvalidated ports, and physical-device/release gates.

## 1. Read-this-first direction list

Read in this exact order:

1. **This file:** `docs/NOUS_MASTER_HANDOFF_2026-12-06_BUILD296.md` — canonical state, restart sequence, safety gates.
2. **`README.md`** — top-level current status and links.
3. **`docs/NOUS_START_HERE.md`** — operational entry point and branch map.
4. **`docs/NOUS_PROJECT_ROADMAP_2026-12-06.md`** — complete journey from the original AetherAI brief through remaining release work.
5. **`docs/NOUS_GUI_DIRECTION_BUILD296.md`** — GUI concept, current implementation, next screens and acceptance criteria.
6. **`docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md`** — product capabilities and longer-term universal assistant architecture.
7. **`docs/NOUS_BUILD_HISTORY.md`** — historical build/branch matrix; treat this handoff as newer where dates/status conflict.
8. **`AetherAI/BUILD296_CHANGELOG.md`** — exact Build296 code changes.
9. **`AetherAI/BUILD294_CHANGELOG.md`** — integrated base behavior and safety invariants.
10. **`.github/workflows/build.yml`** and **`ci/verify_committed_source.py`** — source-CI contract; do not revive the obsolete root ZIP pipeline.

If any older note contradicts this handoff, first inspect current GitHub branch heads and run IDs, then update the older note. Never resolve contradictions by guessing.

## 2. Current verified position

### Main/source migration
- PR #7 (`migration/build280-source-tree-ci`) is now merged to `main`. This is the canonical committed Android source-tree/CI foundation. It removes the operational dependency on the stale Build178 root ZIP for the new source-tree workflow.
- PR #22 (Build285 navigation, Model Manager and Quest-only image routing) merged to main at `611c26f89749fdfde526d30b4d1428b1b8ee6b1f`. Main is now versionName 1.10.251 / versionCode 285. The migration branch label “build280” is not the app version.
- The source migration's recent failures were test-fixture issues, not production compiler failures. Exact-head push run #1563 passed: Full 533/533 and Lite 533/533 tests (92 suites each), zero failures/errors/skips; Full/Lite Android Lint and Full/Lite debug APK assembly passed. Source archive and all diagnostics/APK artifacts uploaded. The test fixture declares its read capability FREE. A separate matching-intent positive control is now in PR #30 and still needs CI.
- Earlier failed run #1511 and the Build285 integration run #1515 each reported `plannerGoalDriftIsBlockedBeforeAnyToolRuns`. The XML report showed the new positive control expected COMPLETED but got BLOCKED. The security guard was not relaxed. The fixture was corrected to declare the intended zero-cost read capability.

### Feature integration line
- PR #14 (`feature/openrouter-provider-intelligence`) includes OpenRouter provider intelligence and has Build294 integrated from PR #17.
- PR #17's Build294 work was squash-integrated into the OpenRouter intelligence branch as commit `6798784a68762caf798da8c28617e9c8f1bbcaa9`.
- PR #18's Build293 work was merged into the Build292 strict-privacy branch. Build294 then deliberately combined privacy, response zoom and approved private notes.
- Build294 is version 1.10.281 / code 294. It combines OpenRouter intelligence, strict privacy, assistant-response-only zoom, encrypted owner notes, and explicit owner-approved local note creation.
- These PR merges are **feature-branch integrations**. They do not by themselves mean Build294 is on `main`.
- PR #8's Penpot bridge was separately merged to `main` as a read-only bridge (verify current main commit/PR record if revisiting).

### Build296 GUI candidate — active work
- Branch: `feature/build296-welcome-workspace-dashboard`.
- Base: Build294 OpenRouter branch head `6798784a68762caf798da8c28617e9c8f1bbcaa9`.
- Version: 1.10.283 / code 296.
- Implemented: redesigned empty-chat welcome panel with Research, Plan, Create and Tools quick actions; visible “FREE-FIRST · OWNER CONTROLLED” cue; prompt actions only prefill the existing composer; Tools toggles the existing tool shortcuts.
- Existing idle welcome visibility policy remains authoritative; the panel should disappear after the first message. No quick action sends or executes anything.
- CI workflow push trigger includes Build296 branch; PR target `feature/openrouter-provider-intelligence` was added to pull_request filters.
- Fresh CI and phone acceptance are still required. Do not claim this build passes until the exact head run completes.

### GUI / workspace code already present in Build294 base
- Adaptive bottom navigation / navigation rail / expanded drawer based on window size.
- Large-window context inspector with actual provider/model, routing mode, Free Only and copy diagnostics.
- Tasks and Research workspace screens.
- Chat composer with file/image attachments, voice, tool shortcuts, conversation history, export and copy.
- Assistant-response-only zoom (80%–240%, per-message state, double-tap reset).
- Build296 improves the first-run/empty-chat experience, but the complete workspace visual direction still needs Tasks/Research/Projects/Memory/Automation screens to feel cohesive.

## 3. Branch and merge discipline

### Canonical foundation
- `main`: source migration PR #7 is merged. Inspect live main head before every integration.
- `migration/build280-source-tree-ci`: historical migration branch; PR #7 is closed/merged. Do not assume its branch head is identical to main.

### Feature line
- `feature/openrouter-provider-intelligence`: Build294 integration line; Build296 is based on it.
- `feature/build296-welcome-workspace-dashboard`: active GUI candidate; validate before any merge.
- `feature/build292-openrouter-privacy-routing`: strict-privacy base for Build293/294 lineage.
- `feature/build293-openrouter-privacy-response-zoom`: Build293 integration branch; PR #18 merged to its base.
- `feature/build285-integrated-navigation-model-manager`: Build285 navigation/model-manager work; keep as a source for controlled porting, not an automatic overwrite.
- `integration/build285-features-onto-build280-source-tree`: experimental port branch. Only selected files were manually ported; it needs review and fresh CI. It is not merge-ready.
- `archive/build178-snapshot-2026-12-06`: historical archive only; never use as the current build source.

### Merge rules
1. Inspect exact PR head SHA, base SHA, diff, checks and mergeability.
2. Require exact-head CI success (Full and Lite tests, Android Lint, debug APK assembly, metadata, source archive, diagnostics).
3. Reconcile CodeRabbit/reviewer findings; do not dismiss security issues without evidence.
4. Merge only into the intended feature base; use squash merge and record resulting commit.
5. Keep the main integration separate from feature-branch integration. Do not merge Build294/295 to main until source migration and every intervening feature diff are deliberately reconciled.
6. Never force-push, delete branches, or merge a draft/failed/unreviewed PR merely to clear the queue.

## 4. Product intent and non-negotiable requirements

NOUS is a lightweight Android universal assistant, not just a chat front end. It should combine:
- Natural conversation and multi-provider AI.
- Search/research with source tracking.
- Owner-controlled agent task planning and execution.
- Modular integrations, skills and capability discovery.
- Persistent local project knowledge and encrypted private notes.
- Workspace, task, memory and automation surfaces.
- Device capabilities only with scoped permissions and visible owner control.
- Adaptive, clean, futuristic GUI with a usable small-phone experience.

Cost/privacy/security rules:
- Free-first / Free Only is the default.
- Paid providers are never silently selected or used as automatic fallback. Require fresh, explicit owner authorization before any paid call; show the provider/model/cost context.
- Strict privacy is a routing constraint, not a compliance certification. If no eligible endpoint exists, fail closed; do not silently downgrade.
- Model output is untrusted data. It cannot grant itself permissions or execute arbitrary code.
- Exact owner approval is required for consequential writes. Approval is bound to the exact action, target, destination and intent, is single-use/short-lived, and is rechecked at execution.
- Guest sessions cannot access owner data/actions.
- No arbitrary shell, unrestricted filesystem, hidden background action, or remote execution without a separate reviewed security design and owner approval.
- Never add Android permissions, broaden OAuth scopes, enable paid routing, sign a release, or publish a release without explicit owner approval.
- Preserve lightweight Full/Lite variants and avoid unnecessary storage, network, battery and API consumption.

## 5. Current blocker / next immediate action

1. Record source migration run #1563 as passed on commit `4a18236325782a3eb0b0c571a9d51a0385fd420c`; its test fixture correction is validated. Do not merge the old migration branch wholesale because it is diverged from main after the squash merge.
2. Check Build296 branch head and push CI after the latest GUI, version, changelog and workflow commits. Run Full/Lite tests, Lint and APK assembly.
3. Create/update draft PR for Build296 against `feature/openrouter-provider-intelligence`, not main.
4. Inspect Build296 GUI in code for touch targets, text scale, contrast, TalkBack semantics, keyboard-open behavior and compact-height overflow.
5. Update this handoff with exact head SHA, CI run ID, test counts, APK hashes and any failures. No “green” status based on a prior commit.
6. Resume the Build285 integration port separately; do not combine it with the Build296 welcome UI patch until the port is validated.

## 6. Remaining roadmap to finish

### Phase A — Establish one validated source line
- Complete source migration and PR #7 follow-through.
- Port Build285 navigation/model-manager changes and all intervening feature modules onto the committed-source baseline.
- Reconcile Build286–Build294 features by module, not by replacing entire MainActivity or Gradle files.
- Produce one current integration candidate with Full/Lite CI and APK artifacts.

### Phase B — Finish the user-facing GUI
- Build296 welcome dashboard.
- Cohesive Chat / Tasks / Research / Projects / Memory / Automations workspace navigation.
- Owner Approval Center and approval inbox with exact-action preview and clear allow/deny states.
- Provider/model status and diagnostics that report the actual route, not merely the requested route.
- Project cards, recent work, progress timeline, and actionable empty states.
- Accessibility, dynamic font scaling, landscape, split-screen, compact devices, dark/light theme and reduced-motion review.
- Phone screenshots and owner acceptance before marking GUI complete.

### Phase C — Complete provider and media reliability
- OpenRouter first-class provider, fresh model catalog, pricing/modality/capability checks, exact model IDs.
- Free quota and usage monitoring; zero-price allowlist, cache/dedupe, bounded retries/backoff and request-size controls.
- No automatic paid fallback; no accidental BYOK or credit purchase.
- Gemini quota handling and legitimate fallback.
- Fix and verify Pollinations image generation; validate actual image return, not placeholder success.
- Image-capable free alternatives and explicit provider attribution.
- Strict privacy route verification and diagnostics.

### Phase D — Agent execution and security
- Planner output remains untrusted; validate tool names, arguments, dependencies, cost and capability requirements.
- Trusted intent lock, provenance ledger, exact owner approval and single-use grant.
- Task lifecycle, cancellation, timeout, checkpoint/recovery and independent result verification.
- Tool catalog with honest READY / NEEDS_CONNECTION / NEEDS_PERMISSION / NEEDS_IMPLEMENTATION / BLOCKED states.
- Owner-only data boundary and guest-mode negative tests.
- Continue security review for OAuth redirect/state, token endpoint redirects, encrypted backup authentication/AAD, restore transactionality, MCP endpoint allowlists and response-size limits.
- Only add external-write tools after separate threat model, exact consent UX and tests.

### Phase E — Integrations, memory and automation
- Gmail and Dropbox workflows through explicit connected integrations and scoped actions.
- Penpot remains read-only until separate write-scope review.
- Local encrypted notes and project memory, import/export, retention/deletion controls and restore verification.
- Skill packs with provenance and safe execution boundaries.
- Automations must be visible, revocable, bounded and owner-configured; no silent always-on behavior.

### Phase F — Release and long-term operations
- Full/Lite APKs, deterministic metadata, source archive, checksums, dependency/license review, CodeQL and Android Lint.
- Phone installation and acceptance test matrix.
- Resolve release signing key reuse/recovery; configure GitHub secrets only with owner present and explicit consent.
- Back up signing material safely; never place secrets in repository/docs/chat.
- Release notes, upgrade/rollback, privacy/security disclosures and support guide.
- Maintain a current README, project map, branch inventory, changelog, build history and handoff after each milestone.

## 7. Phone acceptance checklist

- [ ] Install latest Full debug APK and confirm launch / upgrade behavior.
- [ ] Empty chat shows welcome dashboard; first message removes it.
- [ ] Research/Plan/Create only prefill prompt; no automatic send or execution.
- [ ] Tools opens existing shortcut panel.
- [ ] Composer, voice, attachment and keyboard behave normally.
- [ ] Response-only pinch zoom affects assistant response only; user message and app chrome stay unchanged.
- [ ] Provider/model attribution matches actual response; diagnostics copy works.
- [ ] Free Only never selects a paid route.
- [ ] Guest session cannot access owner-only tasks, notes, approvals or private data.
- [ ] Consequential action cannot run without exact owner approval.
- [ ] Navigation works in compact phone, landscape and large-window layouts.
- [ ] TalkBack labels, contrast and touch target sizes are usable.

## 8. What not to do on restart

- Do not restart the old Build178 ZIP pipeline.
- Do not assume every feature PR merged into main because one feature PR merged into another.
- Do not cherry-pick the whole MainActivity from a sibling branch.
- Do not weaken authorization tests to make CI green.
- Do not mark a debug APK as a release or a CI pass as device acceptance.
- Do not change Gmail rules, GitHub notification settings, provider billing, signing secrets, or app permissions without explicit user approval.
- Do not ask the owner to repeat context already captured here. First inspect the current repository state and update this handoff.

**Restart instruction:** Start with sections 1 and 5, verify the current GitHub heads/runs, then continue parallel workstreams. Update this document and its linked copies before ending each substantial work session.


## 9. Additional parallel work started — Build297 Pollinations hardening

- Branch: `feature/build297-pollinations-redirect-hardening`, based on Build296.
- PR #29: https://github.com/rjmjr69/Nous/pull/29 (draft; exact-head CI pending).
- Version: 1.10.284 / code 297.
- Changes: disabled automatic HTTP/HTTPS redirect following for Pollinations device-code/token requests, secret-key policy inspection, image-model catalog and image-generation requests. This prevents a bearer credential from being automatically sent along a redirect chain. Unexpected 3xx responses fail through the existing error handling.
- No provider scopes, Quest-only policy, account permissions, billing or paid-balance behavior changed.
- Current Pollinations mobile authentication remains device flow. Official docs also support authorization-code + PKCE; implementing that path requires an app registration, published App Key and exact callback URI, so it is not silently invented or activated.
- Current official sources reviewed:
  - Pollinations API docs: https://gen.pollinations.ai/docs
  - Pollinations Pay / BYOP guide: https://github.com/pollinations/pollinations/blob/main/BRING_YOUR_OWN_POLLEN.md
  - OpenRouter provider routing: https://learn.openrouter.ai/courses/control-routing/provider-selection
  - OpenRouter provider selection reference: https://openrouter.ai/docs/guides/routing/provider-selection

## 10. Gmail workflow notification issue — current state

- Inspection found an existing label: `NOUS/GitHub Actions/Failed Runs` (label ID `Label_39`).
- No active Gmail filter was found for `notifications@github.com` or GitHub Actions failed-run subjects. That missing filter is why new failure notices were landing in the Inbox again.
- Twelve recent GitHub failure notices were moved out of Inbox, marked read, and assigned to the existing Failed Runs label.
- Verification search returned no matching GitHub notifications in Inbox immediately after the change.
- The available connected Gmail actions can list filters and manipulate message labels, but do not expose filter creation. A permanent new-message rule still needs to be created in Gmail settings by the owner. Do not claim future mail is fixed until that filter exists.
- Suggested Gmail filter: From `notifications@github.com`; Has the words `subject:(Run failed OR PR run failed) NOUS`; action: apply `NOUS/GitHub Actions/Failed Runs`, skip Inbox (archive), and mark as read. Review the match count before saving so unrelated GitHub notices are not captured.


### Run #1563 artifacts (debug only)
- Full APK SHA-256: `eafcd99b69dfaca50ade911bd77229e9cf9512f3d7403f30c5659b7deb04dc95`
- Lite APK SHA-256: `6e86bf84ab6a995f11c9bc6ad620fc3c6692136557a53123551f16fc00ed5994`
- Source archive ZIP SHA-256: `0e2d6cb4abf6c8a980e6d0a0b9d164dffab9e77f1972b643da5fb01b2577ac16`
- APK names: `NOUS-v1.10.231-full-debug.apk` and `NOUS-v1.10.231-lite-debug.apk`
- Artifacts: [Run #1563](https://github.com/rjmjr69/Nous/actions/runs/47702601719)

## 11. Mainline convergence update — Build285 is now on main

- PR #22 (Build285 Signal Loom navigation, Model Manager and Quest-only image routing) merged to main at `611c26f89749fdfde526d30b4d1428b1b8ee6b1f`.
- Main Gradle now reports versionName 1.10.251 / versionCode 285.
- This is the source baseline for the next integration steps. Build294 PR #24 and Build295 Work Center PR #25 are both based on main and are independent in their source file changes except the CI workflow. PR #24 changes MainActivity and provider/agent policies; PR #25 adds a standalone Work Center screen and tests.
- Recommended sequence: validate and merge PR #24 first (Build294), then revalidate and merge PR #25 (Build295). Their feature sets should then be present on main before retargeting Build296 and Build297.
- PR #24's initial run #1574 failed because a test expected a nonexistent `provider.order` array. The implementation correctly emits OpenRouter `provider.only` plus `allow_fallbacks=false`. The test was corrected to assert the allowlist; follow-up run #1592 is pending.
- PR #30 adds the trusted-intent positive-control test (same original intent succeeds, drift remains blocked) with an explicitly FREE test tool. Run #1597 is queued.


## 12. Build294 is now merged to main

- PR #24 merged successfully to main as commit `2f214442ad809cf21ebbe9908b9b905ef9074943`.
- It passed exact-head run #1592: Full 587/587 and Lite 587/587 tests (100 suites each), zero failures/errors/skips; Full/Lite lint and debug APK assembly passed.
- Main now includes Build294: owner approval center/inbox, encrypted private notes, strict privacy routing and response-only zoom. Verify current Gradle version from main before any new version bump; expected Build294 is 1.10.281 / code 294.
- PR #25 was closed as superseded because it was based on the pre-Build294 main and became non-mergeable after PR #24. Its component is cleanly ported into PR #32 (`integration/build295-work-center-mainline`), based on the current Build294 main. PR #32 requires fresh exact-head CI.
- PR #30 was closed as superseded. The trusted-intent matching positive-control test is cleanly ported into PR #33 (`test/build294-trusted-intent-positive-control-mainline`), also based on current main. Run #1597 from the prior branch is not accepted as validation for PR #33; fresh exact-head CI is required.
- PR #28 Build296 remains on the Build294 feature branch until PR #32 lands; then retarget it to main and revalidate.
- PR #29 Build297 passed exact-head run #1586 on its current branch: 587 Full + 587 Lite tests, 99 suites each, zero failures/errors/skips; Full/Lite lint and debug APK assembly passed. It remains based on Build296 and should be retargeted after Build296 lands.


## 13. Build298 Work Center navigation is now in development

- Branch: `feature/build298-work-center-navigation`.
- PR #34: https://github.com/rjmjr69/Nous/pull/34 (draft; run #1628 in progress).
- Build298 adds Work Center to compact navigation overflow and large-screen destinations, wires live task/approval/note/provider state from the host, and fetches owner-only records only when the owner session is unlocked and guest mode is off.
- Work Center remains read-only: cards navigate to existing screens; no task is executed and no approval is created by viewing the dashboard.
- Navigation policy tests cover Work Center as a known overflow destination.
- The Work Center's recent activity is sourced from actual encrypted job records, not fabricated events.
- The branch is based on Build297; after PR #32/Build295 and PR #28/Build296/PR #29/Build297 converge, retarget this work to the resulting mainline and revalidate.

## 14. Current open integration queue

- PR #32 Build295 clean mainline Work Center component port: run #1618 in progress.
- PR #33 trusted-intent matching positive-control test: run #1619 in progress.
- PR #28 Build296 welcome dashboard: run #1625 in progress.
- PR #34 Build298 Work Center navigation: run #1628 in progress.
- PR #29 Build297 redirect hardening: earlier exact-head run #1586 passed 587 Full + 587 Lite tests, Lint and APK assembly; PR remains on Build296 feature branch and needs revalidation after base convergence.
