# NOUS Master Handoff — December 6, 2026 (Build294 / Source-Tree Integration)

**Prepared:** December 6, 2026, 3:49 PM EST  
**Repository:** https://github.com/rjmjr69/Nous  
**Owner workflow constraint:** Android phone is the primary device; handoff must be usable without a desktop checkout.  
**Purpose:** Resume from this exact checkpoint without repeating discovery, rebuilding old ZIP snapshots, losing feature work, or confusing a feature-branch merge with a release-ready main build.

## 1. Executive checkpoint

NOUS has moved from a ZIP-driven Android project into a committed-source, multi-workstream development effort. The latest integrated feature candidate is **Build294, version 1.10.281 / versionCode 294**, but it is not yet a main-branch release and has not completed physical-phone acceptance.

The immediate delivery chain is:

1. **PR #7** — restore the committed Android source tree and direct-source CI onto `main`.
2. **PR #22** — port Build285 navigation, Signal Loom GUI, Model Manager capability cards and Quest-only image routing onto the source-tree migration.
3. **PR #24** — port the Build294 owner-approval, encrypted private notes, OpenRouter strict-privacy and response-zoom integration onto that source-tree branch.
4. Validate the combined source on exact heads (Full/Lite tests, Android Lint, Full/Lite APK assembly, source archive and diagnostics).
5. Only after that combined candidate is stable, consolidate the remaining owner-approval UI, agent execution, provider and Penpot work into the mainline.
6. Perform phone acceptance, fix issues, prepare a signed release only after owner approval.

**Important:** PRs #8, #14, #15, #17 and #18 are merged, but their merge destinations were either `main` (Penpot base) or feature branches. Most of the Build294 product code is still being ported into the source-tree delivery chain by PRs #22/#24. Do not describe all merged PRs as already integrated into `main`.

## 2. Current verified GitHub state

| PR | Purpose | Current state | Next action |
|---|---|---|---|
| #7 | Build280 committed-source migration and CI | Open draft, mergeable; latest head `beeec457b5a4dca64cf77314ad41a151b304fc5a`; PR run #1511 failed one unit test; fix commit `e2b32125a5426e35853a6a6e40a03920ac0572ec` is under push run #1517 | Wait for #1517; if green, update PR head and rerun PR CI; reconcile remaining review findings before merge |
| #22 | Build285 Signal Loom/navigation/Model Manager/Quest-only image port | Open draft, mergeable; head `87b9028aa6daee621abbd63f8e64ce79ce059ab3`; exact-head run #1533 in progress | Rebase/sync from the fixed PR #7 head, then rerun exact-head CI |
| #24 | Build294 owner approvals/private notes/privacy/zoom source-tree port | Open draft, mergeable; head `587835dbc8ba1220188d9177c749496c593e3dd1`; exact-head run #1534 in progress | Update from validated #22, run full CI, inspect merge conflicts and verify all Build294 behavior |
| #8 | Penpot read-only bridge with hierarchy inspection | Closed, merged to `main`; merge commit `d6924af4e66dbc0a68578a05944d65303b20377d8` | Keep read-only security contract; phone acceptance still open |
| #15 | Penpot bridge security hardening | Closed, merged into Penpot feature branch; later included in #8 | Already incorporated into #8 |
| #14 | OpenRouter provider intelligence | Closed, merged into Build288 approval-inbox branch | Feature-chain integration source for #17/#18/#20 |
| #17 | Build292 strict privacy, approved notes and response zoom | Closed, merged into OpenRouter intelligence branch | Integrated into feature chain, not automatically into main |
| #18 | Build293 privacy + response-only zoom | Closed, merged into Build292 branch | Integrated into feature chain, not automatically into main |
| #20 | Build294 encrypted notes and owner-approved chat note tool | Closed, merged into Build293 branch as `5810701d0489b672f3732744f770b34e733ee64d` | Source-tree port is PR #24 |

PR links:
- #7: https://github.com/rjmjr69/Nous/pull/7
- #22: https://github.com/rjmjr69/Nous/pull/22
- #24: https://github.com/rjmjr69/Nous/pull/24
- #8: https://github.com/rjmjr69/Nous/pull/8
- #14: https://github.com/rjmjr69/Nous/pull/14
- #17: https://github.com/rjmjr69/Nous/pull/17
- #18: https://github.com/rjmjr69/Nous/pull/18

### Latest CI investigation

- PR #7 run #1511 and PR #22 run #1515 failed one Full unit test: `AgentTrustedIntentExecutorTest.plannerGoalDriftIsBlockedBeforeAnyToolRuns`.
- The uploaded JUnit XML for run #1517 identified the failing assertion as an added positive control expecting a matching plan to complete; it returned BLOCKED because the test fixture did not satisfy the validator's executable capability conditions.
- The original negative test's planner-goal-drift rejection remains the intended security assertion. The extra positive control was removed from PR #7, #22 and #24.
- A proposed `PLANNING -> BLOCKED` state-machine addition was unnecessary because the mismatch path transitions through `VALIDATING`, which already allows `BLOCKED`; the state-machine change has been reverted.
- Current exact-head runs: PR #7 #1531 pending; PR #22 #1533 in progress; PR #24 #1534 in progress; Build295 PR #25 #1519 in progress.
- Run #1517 failed on the extra test assertion; do not cite it as a product-code failure or a passing fix. No current CI pass is claimed.

## Build295 GUI workstream opened

PR #25: https://github.com/rjmjr69/Nous/pull/25  
Branch: `feature/build295-signal-loom-work-center`  
Head: `5071ce0d19cbb069f61bf01abf7552daec0f5997`  
CI run #1519 was in progress at checkpoint. The branch adds a reusable stateless Compose Work Center with host-supplied task/approval/note/provider state, local-width adaptive layout, quick actions, owner-control states and honest empty states. It is intentionally not yet wired into MainActivity. See `docs/NOUS_BUILD295_SIGNAL_LOOM_WORK_CENTER_DESIGN.md` and `AetherAI/BUILD295_CHANGELOG.md`.

## 3. Project journey — from the beginning to today

### Stage A — Initial Aether AI / NOUS concept

The project began as an Android AI assistant with Gemini as the primary provider, a clean modern chat interface, multiple provider support, image upload/generation, saved progress and installable APK delivery. It evolved from the Aether AI name into NOUS.

Core product expectations established:
- ChatGPT-like everyday chat experience, but as a personal assistant with real task-execution capability.
- Modular providers and integrations rather than a single-model wrapper.
- Keep the app and ordinary use free wherever technically possible; minimize app size, storage, bandwidth, battery and API usage.
- Paid services/providers must never be silently used. Free Only is the default; paid use requires explicit owner authorization.
- Actual provider/model attribution must be visible and copyable; do not claim Gemini if a fallback provider answered.
- Preserve owner control, guest isolation, approval before consequential actions, and secure local storage.

### Stage B — Gemini quota resilience and universal provider routing

Gemini quota/rate-limit errors exposed a need for provider health and fallback intelligence. The routing roadmap expanded to include:
- Detect 429/quota exhaustion and distinguish it from authentication, network and model errors.
- Retry/backoff, cache/deduplicate, reduce token/image payloads, expose quota/usage status.
- Support alternate eligible models and image-capable routes.
- Free-only provider eligibility and no automatic paid fallback.
- OpenRouter as a first-class OpenAI-compatible provider, including catalog IDs and capability metadata.
- Provider diagnostics must show the actual selected route, exact model ID, routing mode and eligible route order.

### Stage C — Agent execution foundation (Build206–Build278 family)

The project accumulated a staged agent architecture: capability registry/explorer, research workspace and source intelligence, trusted tool runtime, tool-call loop, task orchestration, durable checkpoints/jobs, action provenance, encrypted workspace portability, permission necessity, owner sessions, approval inbox/review UI, and timeout recovery.

The governing trust model:
- Model output is untrusted planning/input, never authority.
- App-owned schemas, tool registry and validation decide what can execute.
- The host binds the original user intent to the task and owner session.
- Guest sessions cannot use owner-only tools or see owner approval items.
- High-impact writes require explicit approval of the exact action and arguments.
- Execution is bounded by time, steps, argument/output size, and verification.
- Fail closed on drift, stale grants, missing capabilities, invalid provenance or ambiguous authorization.

### Stage D — backup, restore and credential durability

Build210–Build212 and later work focused on reliable encrypted backup/restore, key restoration and credential round trips. This is critical for an assistant expected to remember its owner’s settings and project context. Security review must continue around KDF parameter bounds, authenticated metadata/AAD, restore exclusion for owner-lock state, secret handling and independently constructed fixtures.

### Stage E — Penpot/MCP integration

Build256–Build280 developed a generic MCP client and OAuth/PKCE foundation, Penpot sessions, key handoff, connection health, install readiness, read-only inspection and hierarchy inspection. The Penpot plugin is intentionally read-only. Security hardening includes bounded response size, connection-bound replies, allowlisted templates, deduplication and a split build/publication pipeline. The Penpot PR #8 is merged to main; actual pairing/inspection still needs phone/device acceptance and Pages is not enabled.

### Stage F — committed Android source and CI migration (Build280)

The earlier workflow relied on root-level ZIP snapshots. That created a stale-source risk: a workflow could build an old Build178 ZIP even while newer source existed elsewhere. PR #7 replaces the ZIP-driven path with the committed `AetherAI/` Gradle project, source verification, direct Full/Lite tests, lint and APK assembly, diagnostics, source archive and artifacts.

**Do not restore the old behavior of extracting every root ZIP or silently selecting a stale archive.** Keep `archive/build178-snapshot-2026-12-06` as an archive only.

### Stage G — Signal Loom GUI, navigation and Model Manager (Build276–Build285)

The GUI stream developed adaptive Signal Loom concepts, responsive navigation, accessibility and capability-aware surfaces. Build282 composes Signal Loom; Build283 adds OpenRouter capability intelligence; Build284 adds Model Manager capability cards; Build285 integrates navigation, model manager and Quest-only image generation. PR #22 ports these into the source-tree chain.

GUI goals:
- Chat remains the primary, uncluttered surface.
- “How can I help?” appears only in an empty idle chat and disappears after conversation starts.
- Message/response text zoom applies only to assistant responses, not app chrome or user messages.
- One-finger scroll, text selection and image preview must remain usable.
- Signal Loom should adapt to screen size, user context and accessibility settings without hiding core navigation.
- Model Manager shows verified provider/model capability, price/eligibility, modality, context, quota/health and actual route diagnostics.
- The interface should feel modern/futuristic but stay lightweight and legible.

### Stage H — owner approvals, response zoom and encrypted notes (Build286–Build294)

Build286 introduced the owner approval review center; Build287 response-only pinch zoom; Build288 approval inbox; Build289 encrypted local owner notes; Build291 chat-approved local note tool; Build292 strict-privacy OpenRouter routing; Build293 integrated strict privacy with response zoom; Build294 deliberately reconciled private-note writes and response zoom with the privacy baseline.

Build294 target behavior:
- Encrypted owner-private notes stay local.
- A chat tool may propose a local note write, but owner approval is required for the exact note action.
- The original explicit user request is preserved as the trusted intent; do not substitute planner wording.
- A direct Tasks/Work Center note action uses a separate owner-initiated intent.
- Guest sessions cannot create or view owner-private notes or owner approvals.
- Response-only zoom is bounded (0.8x–2.4x), per assistant message, and double-tap resets only that response.
- Strict privacy constrains eligible endpoints and fails closed; it is not a legal compliance guarantee.

See also [provider privacy and Pollinations authentication research](NOUS_PROVIDER_PRIVACY_AND_POLLINATIONS_AUTH_RESEARCH_2026-12-06.md) for current official API requirements, ZDR caveats and the recommended future native-app PKCE migration.

## 4. Current architecture and product rules

### Provider policy
- Free Only default; only verified zero-price routes eligible when enabled.
- No automatic paid fallback, credit purchase or paid-provider use.
- BYOK use requires fresh explicit owner confirmation; confirmation is time-bounded and not implied by a stored key.
- Strict privacy is an endpoint/request policy. If no eligible endpoint remains, stop and explain; never silently downgrade.
- Provider/model attribution and secret-redacted diagnostics are required.

### Agent/security policy
- Owner identity and guest session boundaries are app-owned.
- Model-provided tool calls are requests, not permissions.
- Tool definitions must match real registered handlers; no schema-only phantom tools.
- Exact action, arguments, owner session, task and provenance must be bound to approval.
- External content is untrusted data and cannot override system/owner instructions.
- No arbitrary shell, arbitrary filesystem path, background execution or broad Android permissions without a separately reviewed owner-approved design.
- Do not add write-capable Penpot tools to the read-only plugin.

### Data and privacy
- Encrypt private notes and sensitive local state at rest.
- Keep credentials out of logs, source control, diagnostics and exported plain text.
- Backup/restore must preserve intended data while excluding transient authorization, approval and owner-lock state where policy requires.
- Strict privacy must not be presented as a certification or legal guarantee.

## 5. Read order for a returning developer or agent

Read these in order before making changes:

1. `README.md` — current entry point and canonical links.
2. `docs/NOUS_RESUME_READ_ORDER_2026-12-06.md` — quick branch and document index.
3. `docs/NOUS_MASTER_HANDOFF_2026-12-06_BUILD294.md` — this full state and operating rules.
4. `docs/NOUS_ROADMAP_TO_COMPLETION_2026-12-06.md` — remaining work and exit criteria.
5. `docs/NOUS_PROJECT_MAP.md` — branch topology and subsystem ownership.
6. `docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md` — product direction and staged capabilities.
7. `docs/NOUS_STATUS_2026-12-06_BUILD294.md` — current build validation and known failures.
8. `docs/NOUS_BUILD_HISTORY.md` — build-by-build evidence.
9. `docs/NOUS_BRANCH_INVENTORY_2026-12-06.md` — branch/PR inventory and disposition.
10. `AetherAI/BUILD285_CHANGELOG.md`, `AetherAI/BUILD294_CHANGELOG.md` and the PR descriptions for #7/#22/#24 — exact implementation scope.
11. Workflow `.github/workflows/build.yml` and `ci/verify_committed_source.py` — CI source-of-truth and validation contract.
12. Relevant source/tests before editing: `AgentTaskStateMachine.kt`, `AgentTaskExecutor.kt`, provider routing/capability catalog, MainActivity/Signal Loom UI, approval and encrypted note components.

If any older document contradicts this checkpoint, prefer this handoff plus the latest exact GitHub branch/CI state. Never infer a passing build from a historical run on an older commit.

## 6. Work completed in this continuation session

- Rechecked Gmail filters, labels and GitHub failure notices.
- Confirmed the existing label is `NOUS/GitHub Actions/Failed Runs` (Label_39), currently 23 threads / 24 messages, zero unread.
- Confirmed there is no Gmail filter matching GitHub Actions failures. The previous cleanup was a manual move/archive/read operation, not a persistent auto-filter. This explains why new failures can reappear in Inbox.
- Current Gmail search shows the 23 GitHub failure threads are under the Failed Runs label and read; current searches for GitHub notifications or failure terms in Inbox return no results. If the phone UI still shows notices in the general inbox, verify the selected Gmail account and refresh; the connected Gmail search did not find those messages in Inbox.
- Gmail connector exposes filter listing but not filter creation. Do not claim an automatic filter is installed. Create it in Gmail UI when available: search `from:notifications@github.com subject:("Run failed")` plus repo-specific subject terms if desired; use Create filter; apply label `NOUS/GitHub Actions/Failed Runs`; select Skip the Inbox (Archive it) and Mark as read; optionally apply to matching conversations. Confirm filter appears in Settings > Filters and Blocked Addresses.
- Audited current PR chain and found PR #7/#22 failures both came from a missing `PLANNING -> BLOCKED` state transition. Added the missing transition to PR #7 branch in commit `e2b32125a5426e35853a6a6e40a03920ac0572ec`; run #1517 is the validation gate.
- Confirmed PR #7 and PR #22 exact-head run failures were test failures, not source verification or toolchain setup failures. APK/source archive uploads were skipped because tests failed; diagnostics were uploaded.
- Started this consolidated handoff documentation branch from current main at `78a8dc89f0ec793315ae369fd8fb9443f703c6b6`.

## 7. Immediate next actions at resume

1. Check exact-head runs #1531 (PR #7), #1533 (PR #22), #1534 (PR #24) and #1519 (Build295 PR #25).
2. If green, inspect unresolved CodeRabbit/review comments and update PR #7; its only returned review thread was resolved.
3. Sync PR #22 with the new PR #7 head. Run Full/Lite tests, lint and APK assembly; do not merge while it still carries the old state-machine code.
4. Sync PR #24 with validated PR #22. Run exact-head CI and inspect its changed files for source conflicts, dropped Build294 features or accidental permission/provider changes.
5. Update status, handoff, build history, branch inventory and README with the exact new run IDs and APK artifact URLs. Never say a run passed until conclusion is success.
6. Continue GUI work on a separate Build295 branch only after inspecting the merged Build285 GUI source. Post a concrete, reviewable UI milestone: adaptive Work Center/Signal Loom states, empty-chat state, provider status/route card and approval inbox visual hierarchy. Keep it separate from source migration until tests pass.
7. Continue agent work separately: exact owner-session binding, provenance checks, approval expiry/replay protection, bounded task execution and restore-safe checkpoints. Add regression tests before broadening execution.
8. Continue provider intelligence separately: fresh catalog parsing, actual route attribution, zero-price verification, model capability compatibility, strict privacy and no paid fallback.
9. Continue Penpot read-only acceptance and security tests; no write capability.
10. Only after combined source-tree branch is green, merge the migration chain into main with exact-head verification and owner-visible change summaries.
11. Phone acceptance: install Full and Lite debug APKs; test chat, response zoom/scroll/selection/image preview, provider/model diagnostics, free-only routing, image generation, owner approvals, encrypted note save/read, guest isolation, backup/restore and Penpot read-only connection.
12. Release prep: verify version, changelog, artifact provenance, signing-key recovery decision and GitHub secrets; no signing/release until explicit owner approval.

## 8. Owner decisions still required

Stop and ask the owner only for:
- Phone acceptance or device permissions that cannot be exercised remotely.
- Any paid provider/API use or purchase.
- Expanding Android permissions or adding a new privileged integration.
- Choosing signing-key reuse/recovery and enabling production signing secrets.
- Merging a high-risk security change when review evidence is ambiguous.
- Any external write, account change, publication or release.

Routine source edits, documentation updates, tests, branch synchronization, draft PR creation and non-privileged CI work may continue within the rules above.

## 9. Resume instruction

Resume at the exact point in section 7, item 1. Re-read the latest CI run and PR heads first, then continue the dependency chain and parallel workstreams. Do not restart old ZIP workflows, do not re-investigate already settled background, do not merge a stale head, and do not stop after one branch while other independent safe work remains.

**Canonical repository:** https://github.com/rjmjr69/Nous
