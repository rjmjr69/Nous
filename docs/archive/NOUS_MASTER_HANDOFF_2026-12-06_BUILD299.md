# NOUS Master Handoff — December 6, 2026 — Build299

**Authoritative live status:** [NOUS_STATUS_2026-12-06_BUILD299.md](NOUS_STATUS_2026-12-06_BUILD299.md)  
**Repository:** https://github.com/rjmjr69/Nous  
**Inspection checkpoint:** December 6, 2026, 5:45 PM EST

## Product mission

NOUS is a lightweight, free-first, owner-controlled Android universal assistant. It combines familiar chat, modular AI providers, provider/model intelligence, research, persistent encrypted owner knowledge, bounded agent execution, a real task workspace and carefully scoped integrations.

The app owns policy. Models may propose plans and tool calls; they cannot grant themselves authority, approve their own actions, authorize paid services or bypass owner-session checks.

## Non-negotiable operating rules

1. Free Only is the default. Paid API use requires explicit owner authorization for that use; paid providers must never be selected as automatic fallbacks.
2. Owner approval is exact-action and single-use where applicable. Guest and locked sessions cannot see owner-only approvals, private notes or diagnostics.
3. External writes, broad Android permissions, background execution and release signing require explicit owner approval.
4. Provider/model attribution must come from actual execution metadata. Do not infer the provider from model text or the requested route.
5. OpenRouter request-level privacy flags are not proof of account-level zero retention. Keep the Safety Retention caveat visible.
6. Preserve response-only pinch zoom. Never scale the whole chat list or app chrome.
7. Build from committed `AetherAI/` source and the direct Gradle workflow. Do not resurrect the stale Build178 ZIP as a build source.
8. Exact-head CI evidence is required. A passing older SHA does not validate a newer branch head.
9. Debug APKs are not release-signed. Never claim otherwise.
10. Work Center activity, status, timestamps and provider labels must be derived from real host records.

## Current verified checkpoint

Read [live status](NOUS_STATUS_2026-12-06_BUILD299.md) for exact PR heads and workflow runs. Summary:

- PR #32 merged the stateless Signal Loom Work Center component into `main`; run #1618 passed 590/590 Full and Lite tests (101 suites each), Lint, debug APK assembly and artifact generation. Phone acceptance remains outstanding.
- PR #36 merged a test-only trusted-intent matching positive control.
- Mainline Gradle metadata still reports Build285 (1.10.251 / code 285). PR #38 is the refreshed metadata-only Build295 alignment to 1.10.282 / code 295; it is draft and needs exact-head validation. PR #35 is superseded; do not merge it.
- PR #31 is the Build296 selective Work Center + Welcome Workspace source-tree integration branch. PR run #1651 passed; push run #1650 was still in progress at the checkpoint.
- PR #29 is Build297 Pollinations redirect hardening; exact-head push run #1648 passed. Real phone image-generation verification remains open.
- PR #34 is Build298 Work Center navigation; push run #1656 was in progress and GitHub reported `mergeable=false`.
- PR #37 is Build299 Work Center activity polish; push #1657 and PR #1658 were in progress on exact head `39f1e8faa4ed1a0f2bef4239ef1cf9a99f320a0a`.

## Current architecture and GUI direction

The Signal Loom Work Center is a host-fed, stateless Compose surface. It reports task counts, pending approvals, private-note counts, actual provider/model attribution and recent task activity only when those values are supplied by app-owned state.

Build299 improves its readability:
- recognizable icons on New chat, Tasks, Research and Models;
- user-facing labels for internal task/job states;
- clear emphasis for owner-attention states;
- localized timestamps derived from persisted millisecond job timestamps;
- unit tests for status presentation and attention-state policy.

This is presentation-only. It must not add execution, approval, authorization, permissions, network access or background work.

The wider GUI remains chat-first:
- the greeting/workspace welcome is visible only in an empty idle conversation and disappears once a conversation begins;
- shortcuts prefill the existing composer or navigate; they never auto-send;
- phone layout remains usable at 320/360/393 dp;
- larger screens may use adaptive two-column/workspace navigation;
- accessibility, large text and TalkBack are required acceptance dimensions.

## Branch and integration strategy

There are parallel stacks and they must not be conflated:

### Mainline / version metadata
- PR #32: Build295 Work Center component merged to `main`.
- PR #36: trusted-intent test-only positive control merged to `main`.
- PR #38: refreshed Build295 version metadata alignment to 1.10.282 / code 295; pending validation.
- PR #35: stale version alignment; superseded by #38.

### GUI feature chain
- PR #28: initial Build296 Welcome Workspace branch; do not merge as-is because it scales the whole chat rather than preserving response-only zoom.
- PR #29: Build297 Pollinations redirect hardening, based on #28; run #1648 passed.
- PR #34: Build298 Work Center navigation, based on #29; currently reports `mergeable=false`, so inspect and reconcile before integration.
- PR #37: Build299 activity polish, based on #34; exact-head push/PR CI #1657/#1658 in progress.

### Source-tree integration alternative
- PR #31: selective Build296 integration branch based on `integration/build294-onto-build285-source-tree`; PR run #1651 passed, push #1650 in progress at checkpoint. Compare its complete diff with the #28 → #29 → #34 → #37 chain before selecting an integration route. Preserve all newer security and UX invariants.

Do not merge a feature branch just because its tests pass. Verify its base, destination, full diff, source-tree compatibility and exact-head checks.

## Research and development workstreams

### Provider intelligence / OpenRouter
Continue model catalog freshness, exact model IDs, modality/tool capability verification, pricing and free eligibility, endpoint health, quota-source classification, reset-header handling, fallback correctness, actual route attribution and secret-safe diagnostics. Image input/vision and image generation are different capabilities and must not be conflated.

Keep Free Only fail-closed. A model with unknown or stale cost/capability data is not eligible for automatic use.

### Pollinations image generation
Maintain Quest-only key policy and non-paid model filtering. Device-code/token/key-policy/catalog/generation endpoints must fail closed on unexpected redirects so credentials are not forwarded. The #29 implementation passed run #1648; actual phone flow and successful image rendering still need verification.

### Agent execution and security
Continue bounded task state, durable checkpoints, cancellation propagation, intent/provenance binding, exact approvals, guest/owner separation, bounded tool schemas and replay/recovery protections. Models cannot self-approve or silently continue after denial, timeout or owner-session change.

### Backup / restore
Keep secret/token/password/credential exclusions, exporter-owned preference allowlists, encrypted owner state, authenticated read failures and rollback terminal markers. Verify real backup artifacts in Dropbox by exact filename and size; do not claim archive completion based only on a branch or workflow.

### Penpot / MCP
Keep read-only inspection as the default. OAuth/PKCE tokens must remain in the encrypted vault; verify selected session and target identity before every read. External writes or broader scopes require explicit owner approval.

### GUI / Signal Loom
Continue independently where dependencies allow. The next improvements should be driven by actual phone usability, owner-visible progress and honest state reporting—not decorative fake metrics.

## Immediate resume checklist

1. Check exact final conclusions for #1657, #1658, #1656, #1650 and #1651.
2. Inspect PR #34 mergeability and resolve its base/head divergence safely.
3. Review PR #37's complete diff and test output; the timestamp is backed by `AgentJobRecord.updatedAt` in milliseconds.
4. Compare PR #31's selective source-tree port with the #28 → #29 → #34 → #37 GUI chain.
5. Validate PR #38; leave PR #35 unmerged.
6. Update the live status, README, project map, roadmap, branch inventory, build history and resume order after every material milestone.
7. Continue provider, agent/security, backup and Penpot tasks in parallel when they do not depend on unresolved merges.
8. Stop for owner intervention only for phone acceptance, paid API use, new permissions, external writes, signing-key decisions or release publication.

## Handoff discipline

Record branch name, exact head SHA, PR number, workflow run number, event type, final conclusion, test counts, APK/source/diagnostic artifact links and remaining device gates. Do not record “passed” until the final run conclusion is success on the current head.
