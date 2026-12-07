> **Current NOUS checkpoint — December 6, 2026:** Main remains Build285 / versionCode 285; Build303 and Build302 feature heads passed both exact-head push/PR CI (602 and 598 Full/Lite tests per variant respectively), and Build301 passed both (596 each). PR #46 v3 is 27 ahead / 0 behind current main; both push #47728421558 and PR #47728426389 passed tests, Lint, debug APKs, metadata, source archive and diagnostics. It includes the Build296–303 selected port plus Work Center and welcome accessibility improvements.
> **Independent hardening:** PR #47 Fastest-to-latency routing, PR #49 OpenRouter selected-provider metadata, and PR #50 credential-safe no-redirect clients all passed their exact-head PR workflows and uploaded debug/source/diagnostic artifacts. PR #48 synchronizes 19 project documents. All remain draft/open; no merge or release approval is implied.
> **Superseded branches:** PR #44 v2 is 24 ahead / 31 behind and replaced by #46. PR #45 GUI-only work is included in #46. PR #29 is unsafe because a later followRedirects(true) overrides its false setting; PR #50 replaces it.
> **Other gates:** Mainline agent cancellation, owner approvals, encrypted checkpoints and review-only recovery are present; WorkManager is not autonomous execution. Pollinations physical-phone image generation remains unverified. Three current Dropbox Paper docs have been created, populated and re-read; legacy Markdown recovery copies remain unmodified because Paper reports they are unavailable for editing.
> **Invariants:** Free Only default, no automatic paid provider/fallback, exact-action owner approval, owner/guest isolation, no model self-authorization, no unapproved permissions/background execution, truthful provider/model/cost attribution, accurate ZDR caveat, endpoint health informational, response-only zoom.

---

> **Live checkpoint — December 6, 2026, approximately 6:50 PM EST:** Build303 and Build302 feature-stack CI passed both events; Build301 passed both. Clean mainline integration PR #44 is now in CI (#47716339061). Do not merge divergent historical branches wholesale. See [mainline integration status](NOUS_MAINLINE_INTEGRATION_STATUS_2026-12-06.md).

> **Live checkpoint — December 6, 2026, approximately 6:45 PM EST:** PR #44 is the clean main-based integration candidate for Build296–303 features; PR CI #47716339061 is in progress. Do not merge divergent historical feature branches wholesale. Read [mainline integration status](NOUS_MAINLINE_INTEGRATION_STATUS_2026-12-06.md) and [handoff](NOUS_MAINLINE_INTEGRATION_HANDOFF_2026-12-06.md).

> **Live checkpoint — December 6, 2026, approximately 6:35 PM EST:** Build303 PR #43 is validating current head `c7c9f1d28e2f352bf66a0fefd69092410e9936f1`; Build302 PR-event CI passed, push event active; Build301 both events passed. Build300/299/298/295 metadata and Build296 selective integration passed. PR #7 remains divergent and unmergeable. See [Build303 live status](NOUS_STATUS_2026-12-06_BUILD303.md).

> **Live checkpoint — December 6, 2026, approximately 6:30 PM EST:** Build303 PR #43 adds Model Manager endpoint health display; Build302 PR #42 captures endpoint health. Both are in CI. Build301 PR #41 passed both exact-head CI events; Build300/299/298/295 metadata passed; Build296 selective integration passed both events. PR #7 remains divergent and unmergeable. See [Build303 live status](NOUS_STATUS_2026-12-06_BUILD303.md).

> **Live checkpoint — December 6, 2026, approximately 6:25 PM EST:** Build302 PR #42 is validating OpenRouter endpoint health metadata. Build301 PR #41 passed both exact-head CI events; Build300/299/298/295 metadata passed; Build296 selective integration passed both events. PR #7 remains divergent and unmergeable. See [Build302 live status](NOUS_STATUS_2026-12-06_BUILD302.md).

> **Live checkpoint — December 6, 2026, approximately 6:20 PM EST:** Build301 PR #41 passed exact-head push and PR CI (596 Full/Lite tests each, Lint and APK assembly). Build300/299/298/295 exact-head CI passed and Build296 selective integration passed both events. PR #7 remains divergent and unmergeable; no blind merge. See [Build301 live status](NOUS_STATUS_2026-12-06_BUILD301.md).

> **Live checkpoint — December 6, 2026, approximately 6:15 PM EST:** Build301 PR #41 pull-request CI passed 596 Full/Lite tests, Lint and APK assembly; its push run remains in progress. Build300/299/298/295 exact-head CI passed and Build296 selective integration passed both events. PR #7 remains divergent and unmergeable; no blind merge. See [Build301 live status](NOUS_STATUS_2026-12-06_BUILD301.md).

> **Live checkpoint — December 6, 2026, approximately 6:10 PM EST:** Build301 PR #41 is validating credential redirect hardening. Build300/299/298/295 exact-head CI passed, and Build296 selective integration passed both events. PR #7 remains divergent and unmergeable; no blind merge. See [Build301 live status](NOUS_STATUS_2026-12-06_BUILD301.md) for current gates.

> **Live checkpoint — December 6, 2026, 6:05 PM EST:** Build301 PR #41 is validating OpenRouter authenticated catalog redirect hardening. Build300 and Build295 metadata exact-head CI passed. Build296 integration PR #31 passed both CI events. Source migration PR #7 remains divergent and unmergeable; no blind merge. See [Build301 live status](NOUS_STATUS_2026-12-06_BUILD301.md) for current gates.

> **Live checkpoint — December 6, 2026, 5:55 PM EST:** Build300 privacy disclosure PR #39 is open and awaiting exact-head CI. PR #40 is the latest Build295 metadata alignment candidate; PR #31 source-tree integration CI passed both events. Current GUI chain #34/#37/#39 remains stacked; device acceptance and source-tree integration are separate gates. See [Build300 live status](NOUS_STATUS_2026-12-06_BUILD300.md) for exact runs and next actions.

# NOUS Roadmap to Completion — December 6, 2026

This roadmap is the delivery plan from the original Android AI assistant concept through the current Build294 source-tree integration and the remaining path to a dependable personal universal assistant.

## Product destination

NOUS is a lightweight, owner-controlled Android personal assistant with a familiar chat surface, modular free-first AI providers, a trustworthy capability/agent execution layer, persistent encrypted owner knowledge, and modular integrations. The assistant may plan and research broadly, but only app-owned policy can authorize execution. Free use is the default; paid services require explicit owner authorization.

## Delivery principles

1. **One source of truth:** committed `AetherAI/` Gradle project; no stale root ZIP selection.
2. **Feature branches stay independent until validated:** each workstream has its own PR, tests and clear integration point.
3. **Build numbers are not releases:** a feature branch passing CI is not a signed APK or a production release.
4. **Evidence before merge:** exact-head Full/Lite tests, lint, APK build, source archive and diagnostics.
5. **Owner control:** no paid API, external write, broad permission, production signing or release without explicit approval.
6. **No silent degradation:** provider, privacy, capability and approval failures must be visible and fail closed.
7. **Phone-first acceptance:** automated CI is necessary but does not prove touch gestures, installation, battery use or actual provider behavior.

## Milestone map

| Era | Work | Outcome | Remaining gate |
|---|---|---|---|
| Initial Aether AI / NOUS | Gemini-first Android assistant, chat UI, image and provider ambitions | Product concept and early Android app | Consolidate into committed source |
| Builds 140–186 | Gemini quota resilience, fallback routing, chat UX, response zoom requirements, image generation fixes | Requirements and iterative app fixes | Verify actual provider attribution and image generation |
| Builds 206–214 | Capability manager, research workspace, OpenRouter tool calling and trusted tool runtime | App-owned tool schemas and bounded model tool loop | Integration, exact approvals and security review |
| Builds 215–239 | Task coordinator/jobs/checkpoints, provenance, permission necessity, OpenRouter universal provider | Agent orchestration and provider foundation | Recovery/replay and endpoint eligibility validation |
| Builds 240–255 | Provider hardening, diagnostics, backup/restore, encrypted workspace and owner memory | Security, portability and observability foundations | Independent fixtures, restore exclusions, phone testing |
| Builds 256–280 | Generic MCP, OAuth/PKCE, Penpot session/inspection, owner approvals, source-tree CI migration | Read-only integration and committed source delivery | PR #7 CI/review and phone acceptance |
| Builds 281–285 | Quest-only Pollinations image route, Signal Loom, adaptive navigation, capability intelligence and Model Manager | GUI/provider/image feature set | PR #22 source-tree CI and device acceptance |
| Builds 286–294 | Owner approval review/inbox, response zoom, encrypted notes, chat note tool, strict privacy | Current Build294 feature candidate | PR #24 source-tree port and end-to-end integration |
| Build295+ | GUI completion, agent capability safety, provider quality, backup and integrations | A coherent usable assistant | Milestone gates below |

## Current delivery chain (do not reorder)

### Gate 1 — PR #7: source tree and CI
- Base: `main`; head: `migration/build280-source-tree-ci`.
- Current latest known head at handoff: `beeec457b5a4dca64cf77314ad41a151b304fc5a`; fix commit `e2b32125a5426e35853a6a6e40a03920ac0572ec` is under run #1517.
- Earlier PR run #1511 failed because the state machine did not allow the executor's intentional `PLANNING -> BLOCKED` trusted-intent mismatch path.
- Exit criteria: #1517 and updated PR CI green; no unresolved critical review comments; workflow builds only committed source; diagnostics and artifacts retained.

### Gate 2 — PR #22: Build285 GUI/provider/image port
- Base: PR #7 source migration branch.
- Scope: Signal Loom composition, responsive navigation, Model Manager capability cards, OpenRouter capability formatter, Pollinations Quest-only image route/key policy.
- Earlier run #1515 failed on the same state-machine bug inherited from PR #7.
- Exit criteria: sync to fixed PR #7, Full/Lite tests, lint and Full/Lite APK builds green; verify UI policy and image key/Quest boundaries.

### Gate 3 — PR #24: Build294 security/agent integration port
- Base: PR #22 integration branch.
- Scope: owner approval review/inbox, trusted intent, encrypted owner notes, chat note tool, strict-privacy OpenRouter routing and response-only zoom.
- Exact-head PR workflow had not yet been returned at handoff.
- Exit criteria: sync from validated #22; no dropped source files; tests cover owner intent binding, guest isolation, approval exactness, note encryption, zoom behavior, strict-privacy endpoint failure and no paid fallback; Full/Lite CI green.

### Gate 4 — mainline consolidation
- Merge PR #7, then #22, then #24 in dependency order only after exact-head checks.
- Re-run the full workflow on main after each merge or use a merge queue if available.
- Update README, project map, branch inventory, build history, status and handoff at each merge.
- Preserve the archive branch; do not merge old Build178 ZIP snapshots.

For current OpenRouter and Pollinations API behavior, use [provider privacy and Pollinations authentication research](NOUS_PROVIDER_PRIVACY_AND_POLLINATIONS_AUTH_RESEARCH_2026-12-06.md).

## Parallel workstreams after the source integration gates

### A. GUI / Signal Loom (highest visible product priority)
- Audit current Compose screens and navigation after PR #22.
- Complete empty-chat welcome state: visible only when no conversation exists and idle; disappears on first message.
- Make chat the default and keep navigation predictable across phone widths and accessibility/font settings.
- Work Center should present tasks, approvals, recent research and saved notes without cluttering chat.
- Provider/model route card should show actual provider, exact model ID, routing mode, eligibility and privacy status.
- Approval UI should show exact action, target, arguments summary, risk, expiry and deny/approve controls; no ambiguous bulk approval.
- Response-only pinch zoom: 0.8x–2.4x, per assistant message, double-tap reset; preserve one-finger scroll, text selection and image preview.
- Add loading/empty/error/offline states and accessibility semantics.
- Exit criteria: screenshot/visual review plus Full/Lite CI and phone acceptance.

### B. Agent execution and security
- Maintain the untrusted planner / trusted executor boundary.
- Ensure every tool is backed by a real handler and schema; no phantom tools.
- Bind task ID, owner session, original user intent, tool name and exact arguments into approval.
- Test stale, expired, replayed, mismatched and guest-session grants.
- Test planner goal drift, provenance injection and malicious external content.
- Add bounded concurrency, step count, timeouts, payload sizes and cancellation recovery.
- Ensure durable checkpoints cannot replay an already executed external action.
- Keep external writes disabled unless separately designed, permissioned and explicitly approved.
- Exit criteria: adversarial tests, review of security-sensitive diffs, Full/Lite CI and documented threat model.

### C. Provider intelligence / OpenRouter
- Parse current catalog data rather than relying on static assumptions.
- Validate model IDs, supported parameters, context, modalities and current pricing.
- Free Only must require a verified zero-price model/endpoint; max price ceilings remain zero and fallback is disabled.
- BYOK must require fresh owner confirmation; storing a key alone is not permission.
- Strict privacy filters endpoints and fails closed when none qualify.
- Report actual provider/model, routing mode and fallback/eligibility reason.
- Redact credentials from logs, diagnostics and crash reports.
- Add tests for malformed/stale catalog, changed pricing, unsupported modalities, unavailable models and provider 429/quota recovery.
- Exit criteria: deterministic policy tests and a real low-risk live request from the phone, with owner approval for any paid use.

### D. Image generation
- Keep Pollinations Quest-only authentication separate from anonymous routes.
- Verify key retrieval, secure storage, no key leakage, correct endpoint/model IDs, MIME parsing, response validation and fallback behavior.
- Display a truthful error when no eligible image route exists.
- Add size/dimension/time limits and duplicate request protection.
- Exit criteria: generate an image from the phone, inspect actual result, verify diagnostics and no paid fallback.

### E. Backup, restore and private memory
- Independent encrypted fixtures for each backup version; test wrong passphrase, tampered AAD, invalid KDF parameters and truncated payload.
- Verify provider credentials round-trip while transient owner unlock/approval grants do not.
- Test note encryption, deletion, export policy and guest isolation.
- Ensure backup import is transactional and corruption cannot partially overwrite a working vault.
- Exit criteria: full round-trip tests and owner-approved phone restore test.

### F. MCP / Penpot and future integrations
- Penpot remains read-only; test installation, OAuth callback, PKCE, token storage, disconnect, session replacement and stale connection replies.
- Keep fixed allowlisted templates, bounded response sizes, no arbitrary code and no write methods.
- Add integrations only with least privilege, explicit owner consent, clear permission explanation and revocation.
- Pages hosting remains a separate optional setup; no public deployment is claimed while Pages is disabled.

### G. CI, release and artifact delivery
- Keep direct-source CI authoritative.
- Full and Lite variants must both build and test.
- Upload debug APKs, metadata, test/lint reports, source archive and diagnostics on success.
- Upload diagnostic reports on failure.
- Pin/upgrade GitHub Actions responsibly and address Node runtime deprecation notices.
- Keep release signing separate from debug builds.
- Decide whether to reuse or recover the existing keystore; back it up safely; only then configure signing secrets.
- Exit criteria: reproducible signed APK, checksum, changelog, release notes, installation/upgrade test and owner approval.

## Definition of done

NOUS is ready for a first dependable owner release when all are true:

- One canonical main branch contains the complete reviewed Android source.
- Main CI is green for Full and Lite and produces installable debug artifacts.
- Phone acceptance passes core chat, GUI, provider, image, approvals, private notes, backup/restore and guest isolation.
- Free Only and strict privacy are accurately represented and fail closed.
- Actual provider/model attribution is visible and diagnostics redact secrets.
- Owner approvals are exact, scoped, expiring and replay-resistant.
- No unapproved paid API, external write or broad permission is enabled.
- Release signing is configured only with owner approval; key backup/recovery is documented.
- Current roadmap, project map, branch inventory, build history and master handoff agree.

## Not a release blocker for first usable build (but keep on roadmap)

- Additional provider integrations beyond the stable free-first core.
- Advanced autonomous background jobs.
- More MCP connectors beyond read-only Penpot.
- Optional public Penpot plugin hosting.
- Deep adaptive personalization beyond basic responsive/accessibility behavior.

## First 5 actions when work resumes

1. Inspect run #1517 and PR #7 latest head.
2. Fix/sync PR #22 and rerun CI.
3. Sync and validate PR #24.
4. Create Build295 GUI branch with screenshot-reviewable Work Center/Signal Loom improvements.
5. Update every canonical doc with verified run IDs, PR heads, artifact links and phone acceptance state.
