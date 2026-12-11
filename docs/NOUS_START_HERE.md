# CURRENT CHECKPOINT — December 11, 2026

> This dated checkpoint supersedes older branch/CI/status statements later in this document when they conflict. Recheck exact PR head SHAs and live workflow runs before making decisions.

- **Main:** Build320, version 1.10.307 / versionCode 320. PR #69 (Build318) and PR #85 (Build319–320) are merged. No other feature branch should be assumed merged.
- **PR #89 — Builds322–326 GUI/provider integration:** latest exact-head PR CI #2470 is in progress after correcting provenance-acknowledgement checkbox semantics. Earlier #2419 passed on an earlier head only. The current head is not yet validated.
- **PR #74 — Build321 Android process-death proof:** regular Android CI #2407 passed, but no valid force-stop/restart/no-replay proof exists. Host push #87, host PR #88 and regular Android PR CI #2469 are in progress. A valid pass requires first handler count 1, app force-stop, different restarted PID, same encrypted journal, replay rejection before handler, owner-review state preserved, final count 1. A green job alone is insufficient.
- **PR #90 — Build332 CycloneDX/SBOM evidence:** clean-mainline candidate based on Build320. Adds CycloneDX SBOM, immutable GitHub Action pins, metadata-only source/APK/SBOM hashes and evidence packaging. Validate Full/Lite, lint, APK assembly, SBOM generation and Python evidence tests; inspect artifacts for secrets/path leakage. No signed attestation for debug builds, release signing or distribution.
- **PR #91 — Build333 clean Penpot/backup identity port:** stacked on #90. Ports Build330 Penpot pin/OAuth setup and Build331 authenticated V4 manifest identity. Original #83/#84 passed on their original heads but are stale; #91 is the clean integration path. #90 must be reviewed/validated first; then retarget #91 to main and rerun exact-head CI.
- **PR #92 — Build332 backup payload preflight:** typed V4 payload validation and secret-free metadata counts before restore mutation; CI #2463 in progress. Its branch is based on stale Build330/331 ancestry (134 commits behind main). Do not merge directly; selectively port onto the clean #91 mainline chain after #91 is validated.
- **PR #86 provider-only validation passed #2409 and is included in #89. PR #84 Build331 passed #2375/#2376; PR #83 Build330 passed #2358/#2359, but those passes do not validate the clean port #91.**
- **Immediate order:** independently reconcile #2470, #2463, #87/#88/#2469; finish process-death proof without weakening assertions; validate SBOM/evidence; review #90 then retarget/revalidate #91; port #92 onto the clean mainline chain; continue GUI, backup preview, Penpot and agent-recovery work in parallel.
- **Standing owner directives:** continue deep research, coding and documentation across independent branches; report concrete milestones; do not get stuck on one blocker or repeatedly ask whether to continue. Free-first; paid providers only with explicit owner approval. Owner-only access; no model self-authorization; ambiguous side effects remain OUTCOME_UNKNOWN and must never be replayed automatically. WorkManager is review/wakeup only; no arbitrary shell tools or hidden background model execution. Keep the GUI futuristic, adaptive and accessible; keep setup phone-friendly and Full/Lite resource use small.
- **Approval boundary:** user authorized ongoing research, branch coding, documentation and draft PR preparation. This does not authorize merging PRs, changing mainline source, release signing, publishing/distribution, paid usage or permission expansion. Keep candidates draft until explicitly approved. Never put provider secrets in diagnostics or handoffs.
- **Current handoff:** Dropbox Paper /NOUS/Documentation/Handoffs/NOUS CONTINUATION HANDOFF — December 11, 2026.paper.

---

> **Current project checkpoint — December 11, 2026:** Main is Build320 at `5ad698af7092ecaab6fe261c3fffc1a58661d20f`. New Build332 branch `security/build332-cyclonedx-sbom-provenance` is based on Build320 and adds CycloneDX Gradle SBOM generation, fail-closed unresolved dependency handling, SHA-256 Full/Lite APK + SBOM + source-archive evidence, immutable GitHub Action pins, and immutable GitHub Action pins; signed attestations are deferred until production release artifacts exist. Version 1.10.319 / code332. Draft PR #90 is open; exact-head CI is pending. No production signing or release distribution is changed.
>
> **Integration queue:** PR #89 Builds322–326 remains the cumulative GUI/provider integration candidate. Its original CI #2418 failed one Compose callback test; a scroll-to-visible and enabled-state assertion correction is now committed as `fff9dbf4f14caf71097cfb9896f3c7b2a086fce8`; fresh exact-head PR CI #2419 is in progress. PR #86's provider changes passed #2409 and are already included in #89; do not merge them separately. PR #74 Build321's regular Android CI passed an earlier head, but its host-controlled process-death workflow #80 failed before obtaining the probe PID; no process-death/no-replay proof is claimed. PR #82 Build329 passed exact-head push #2355 and PR #2356; its docs-only refresh #2370 passed, but it is stacked on Build327 and needs a clean mainline port after its parent. PR #83 Build330 and PR #84 Build331 each passed their original exact-head CI, but both are 134 commits behind main and currently unmergeable; port their small source changes onto a fresh mainline branch rather than merging stale histories.
>
> **Merge policy for this continuation:** the owner has now authorized merging completed branches to main. Merge only after fresh exact-head validation, clean diff/dependency review and successful required checks; do not bypass unresolved agent process-death evidence or release-signing/device-acceptance gates. Main remains protected and no merge has yet been made in this continuation.
>
> **Authoritative mainline checkpoint — December 11, 2026:** Main is Build320 at `dc98a7a182404c6881b7bb6b65135041c8b17fd0`. Pre-integration backup: `archive/main-pre-integration-2026-12-11` → `3a0ebf814a9b633072a39132e47e5adbdfaa4eda`. PR #69 Build318 and PR #85 Builds319–320 are merged; PR #85 exact-head CI #2403 passed Full/Lite, Lint, debug APK assembly and artifact uploads. Cumulative PR #89 / Builds322–326 is at head `eb68c5d97d916f5867dd0b39542671f1c57f7f36`; CI #2413 exposed a callback-signature mismatch, corrected with a Boolean-preserving adapter and Compose regression test; fresh CI #2414 is in progress. Provider-only PR #86 CI #2409 passed and is included in #89. Build321 PR #74 Android CI #2407 passed; host push #79 and PR #80 remain in progress. No process-death pass, signing, distribution or device acceptance is claimed.

> **Current continuation checkpoint — December 6, 2026, approximately 6:50 PM EST:** Build303 and Build302 feature-stack CI both passed both exact-head events. Build303: 602 Full/Lite tests each across 103 suites; Build302: 598 each across 101 suites. Build301 both events passed. Clean mainline integration PR #44 is validating on PR run #47716339061. Start with [Mainline Integration Status](NOUS_MAINLINE_INTEGRATION_STATUS_2026-12-06.md) and [Integration Handoff](NOUS_MAINLINE_INTEGRATION_HANDOFF_2026-12-06.md).

> **Current continuation checkpoint — December 6, 2026, approximately 6:45 PM EST:** Start with [Mainline Integration Status](NOUS_MAINLINE_INTEGRATION_STATUS_2026-12-06.md) and [Integration Handoff](NOUS_MAINLINE_INTEGRATION_HANDOFF_2026-12-06.md). PR #44 is a clean main-based Build303 integration candidate; PR run #47716339061 is in progress. Build302 and Build301 feature-stack CI passed both events. Historical stacked PRs remain intact and must not be merged wholesale.

> **Current continuation checkpoint — December 6, 2026, approximately 6:40 PM EST:** Build303 PR #43 is validating current head with cache persistence/legacy restore tests; push #47715399345 and PR #47715405341 in progress. Build302 PR #42 passed both exact-head events with 598 Full/Lite tests each, 101 suites, Lint and APK assembly. Build301 both CI events passed. See [Build303 status](NOUS_STATUS_2026-12-06_BUILD303.md), [master handoff](NOUS_MASTER_HANDOFF_2026-12-06_BUILD303.md), and [resume order](NOUS_RESUME_READ_ORDER_2026-12-06_BUILD303.md).

> **Current continuation checkpoint — December 6, 2026, approximately 6:35 PM EST:** Build303 PR #43 is validating the updated exact head with persistence/legacy cache tests; push #47715399345 and PR #47715405341 are in progress. Build302 PR-event run #47714725780 passed 598 Full/Lite tests each; push run #47714720766 is still running. Build301 both CI events passed. See [Build303 status](NOUS_STATUS_2026-12-06_BUILD303.md), [master handoff](NOUS_MASTER_HANDOFF_2026-12-06_BUILD303.md), and [resume order](NOUS_RESUME_READ_ORDER_2026-12-06_BUILD303.md).

> **Current continuation checkpoint — December 6, 2026, approximately 6:30 PM EST:** Resume from Build303. PR #43 Model Manager health UI and PR #42 endpoint health data are in CI; Build301 PR #41 passed both exact-head events. Build300/299/298/295 metadata passed; Build296 selective integration #31 passed both events. PR #7 remains divergent and unmergeable. Read [live status](NOUS_STATUS_2026-12-06_BUILD303.md), [master handoff](NOUS_MASTER_HANDOFF_2026-12-06_BUILD303.md), [resume order](NOUS_RESUME_READ_ORDER_2026-12-06_BUILD303.md), [branch inventory](NOUS_BRANCH_INVENTORY_2026-12-06_BUILD303.md), and [provider research](NOUS_PROVIDER_PRIVACY_AND_POLLINATIONS_AUTH_RESEARCH_2026-12-06.md).

> **Current continuation checkpoint — December 6, 2026, approximately 6:25 PM EST:** Resume from Build302. PR #42 is in CI; Build301 PR #41 is fully green on push/PR events, and Build300/299/298/295 metadata CI passed. Build296 selective integration #31 passed both events. PR #7 remains divergent and unmergeable. Read [live status](NOUS_STATUS_2026-12-06_BUILD302.md), [master handoff](NOUS_MASTER_HANDOFF_2026-12-06_BUILD302.md), [resume order](NOUS_RESUME_READ_ORDER_2026-12-06_BUILD302.md), [branch inventory](NOUS_BRANCH_INVENTORY_2026-12-06_BUILD302.md), and [provider research](NOUS_PROVIDER_PRIVACY_AND_POLLINATIONS_AUTH_RESEARCH_2026-12-06.md).

> **Current continuation checkpoint — December 6, 2026, approximately 6:20 PM EST:** Build301 PR #41 exact-head push #47713572635 and PR #47713578141 both passed: 596 Full/Lite tests each across 101 suites, Lint and debug APK assembly. Build300/299/298 and Build295 metadata exact-head CI passed; Build296 selective integration PR #31 passed both events. PR #7 remains divergent and unmergeable. Read [live status](NOUS_STATUS_2026-12-06_BUILD301.md), [master handoff](NOUS_MASTER_HANDOFF_2026-12-06_BUILD301.md), [resume order](NOUS_RESUME_READ_ORDER_2026-12-06_BUILD301.md), [branch inventory](NOUS_BRANCH_INVENTORY_2026-12-06_BUILD301.md), and [PR #7 review disposition](NOUS_PR7_SOURCE_MIGRATION_REVIEW_DISPOSITION_2026-12-06.md).

> **Current continuation checkpoint — December 6, 2026, approximately 6:15 PM EST:** Build301 PR #41 pull-request run #47713578141 passed 596/596 Full and Lite tests, 101 suites each, Lint and debug APK assembly; push #47713572635 is still in progress. Build300/299/298 and Build295 metadata CI passed; Build296 selective integration PR #31 passed both events. PR #7 remains divergent and unmergeable. Read [live status](NOUS_STATUS_2026-12-06_BUILD301.md), [master handoff](NOUS_MASTER_HANDOFF_2026-12-06_BUILD301.md), [resume order](NOUS_RESUME_READ_ORDER_2026-12-06_BUILD301.md), [branch inventory](NOUS_BRANCH_INVENTORY_2026-12-06_BUILD301.md), and [PR #7 review disposition](NOUS_PR7_SOURCE_MIGRATION_REVIEW_DISPOSITION_2026-12-06.md).

> **Current continuation checkpoint — December 6, 2026, approximately 6:10 PM EST:** Resume from Build301. Build300, Build299, Build298 and Build295 metadata exact-head CI have passed; Build301 exact-head push/PR CI #47713572635/#47713578141 is running. Build296 selective integration PR #31 passed both events. PR #7 remains divergent and unmergeable. Read [live status](NOUS_STATUS_2026-12-06_BUILD301.md), [master handoff](NOUS_MASTER_HANDOFF_2026-12-06_BUILD301.md), [resume order](NOUS_RESUME_READ_ORDER_2026-12-06_BUILD301.md), [branch inventory](NOUS_BRANCH_INVENTORY_2026-12-06_BUILD301.md), and [provider privacy research](NOUS_PROVIDER_PRIVACY_AND_POLLINATIONS_AUTH_RESEARCH_2026-12-06.md).

> **Current continuation checkpoint — December 6, 2026, 6:05 PM EST:** Resume from Build301. Read [live status](NOUS_STATUS_2026-12-06_BUILD301.md), [master handoff](NOUS_MASTER_HANDOFF_2026-12-06_BUILD301.md), [resume order](NOUS_RESUME_READ_ORDER_2026-12-06_BUILD301.md), [branch inventory](NOUS_BRANCH_INVENTORY_2026-12-06_BUILD301.md), and [provider privacy research](NOUS_PROVIDER_PRIVACY_AND_POLLINATIONS_AUTH_RESEARCH_2026-12-06.md). Build300 exact-head CI passed; Build295 metadata PR #40 CI passed; Build301 CI is in progress. PR #7 is divergent and must not be merged as-is.

> **Current continuation checkpoint — December 6, 2026, 5:55 PM EST:** Resume from Build300. Read [live status](NOUS_STATUS_2026-12-06_BUILD300.md), [master handoff](NOUS_MASTER_HANDOFF_2026-12-06_BUILD300.md), [resume order](NOUS_RESUME_READ_ORDER_2026-12-06_BUILD300.md), [branch inventory](NOUS_BRANCH_INVENTORY_2026-12-06_BUILD300.md), and [provider privacy research](NOUS_PROVIDER_PRIVACY_AND_POLLINATIONS_AUTH_RESEARCH_2026-12-06.md). Build300 PR #39 exact-head PR/push runs #47713044919/#47713039431 are in progress; PR #40 is the current Build295 metadata candidate; PR #31 integration runs passed. Historical Build294/295/277 startup notes below are snapshots only.


> **Authoritative continuation checkpoint — December 6, 2026:** Build294 is the latest feature integration candidate, and Build295 GUI work is now underway. Mainline delivery chain: PR #7 (committed-source CI), #22 (Build285 Signal Loom/Model Manager/Quest image route), #24 (Build294 owner approvals/private notes/privacy/response zoom). New GUI PR #25 adds the adaptive Signal Loom Work Center foundation; it is not yet wired into MainActivity. Current exact-head CI runs: #1531/#1533/#1534 and #1519; check their final conclusions before claiming success. Read [resume order](docs/NOUS_RESUME_READ_ORDER_2026-12-06.md), [master handoff](docs/NOUS_MASTER_HANDOFF_2026-12-06_BUILD294.md), [completion roadmap](docs/NOUS_ROADMAP_TO_COMPLETION_2026-12-06.md), [current status](docs/NOUS_STATUS_2026-12-06_BUILD294.md), [Build295 GUI design](docs/NOUS_BUILD295_SIGNAL_LOOM_WORK_CENTER_DESIGN.md), and [branch inventory](docs/NOUS_BRANCH_INVENTORY_2026-12-06.md).


> **Authoritative continuation checkpoint — December 6, 2026, 3:49 PM EST:** Build294 is the latest feature integration candidate (1.10.281 / versionCode 294), but the source-tree delivery chain is still in progress. Active PRs: #7 source-tree CI (fix commit e2b3212 under run #1517), #22 Build285 Signal Loom/Model Manager/Quest image port, and #24 Build294 owner approvals/private notes/privacy/response zoom. Do not confuse feature-branch merges with mainline release. Read [resume order](docs/NOUS_RESUME_READ_ORDER_2026-12-06.md), [master handoff](docs/NOUS_MASTER_HANDOFF_2026-12-06_BUILD294.md), [completion roadmap](docs/NOUS_ROADMAP_TO_COMPLETION_2026-12-06.md), [current status](docs/NOUS_STATUS_2026-12-06_BUILD294.md), and [branch inventory](docs/NOUS_BRANCH_INVENTORY_2026-12-06.md). Latest CI failure root cause and fix are documented in those files; run #1517 is not yet verified green.

## Start here — current checkpoint

1. Read [Build294 status](NOUS_STATUS_2026-12-06_BUILD294.md).
2. Read [Build294 master handoff](NOUS_MASTER_HANDOFF_2026-12-06_BUILD294.md).
3. Use PR #7 for the committed Android source/security line and PR #22 for the Build285 feature port. Do not merge either until exact-head CI and review gates pass.
4. The Build286–294 feature chain is merged down through Build286; PR #10 is the last parent PR awaiting CI.
5. Do not use the old root ZIP as the source of truth. Do not perform production signing, release publication, paid-provider authorization or permissions expansion without explicit owner approval.

# NOUS — Start Here

> **Current canonical snapshot — December 6, 2026:** Build292 (1.10.279) is the latest documented completed milestone. Build293 (1.10.280) is now in development on draft PR #18; CI run #1438 is in progress, not yet passed. Build286–292 feature PRs are separate dependency branches, not one combined APK. See [current status](docs/NOUS_STATUS_2026-12-06_BUILD292.md) and [master handoff](docs/NOUS_MASTER_HANDOFF_2026-12-06_BUILD292.md).


**Updated:** December 6, 2026

## Where to work

- `main`: documentation and coordination only. Manual-only health workflow; no Android source tree and no root ZIP.
- `migration/build280-source-tree-ci`: current committed-source migration candidate. Builds directly from `AetherAI/`; baseline run #1178 passed; post-sync/source-archive runs #1190/#1191 pending.
- `feature/build277-adaptive-accessibility-router-security`: verified routing, owner-session security and adaptive navigation baseline; CI #1176 passed.
- `security/build278-route-and-tool-registry-hardening`: independent route/tool hardening; patcher import correction in CI #1193.
- `feature/build281-pollinations-quest-only-image-fallback`: Pollinations Quest-only key policy, live image catalog, fallback and MIME reliability; CI #1194 queued.
- `design/build279-living-interface-prototype`: Figma Signal Loom design and responsive GUI specifications.
- `feature/penpot-readonly-plugin` and `feature/penpot-bridge-diagnostics`: optional read-only design-tool integration.
- `feature/dropbox-build-archive`: automated Dropbox publishing research; manual connector uploads are verified separately.
- `archive/build178-snapshot-2026-12-06`: rollback snapshot only.

## Build the Android app

Use the Build280 migration branch, not main. CI pins Java 21 and Gradle 9.3.1 and runs Full/Lite unit tests, lint and debug APK assembly from the committed source tree. The workflow also produces a committed-source ZIP and SHA-256 manifest.

[Open Build280 CI](https://github.com/rjmjr69/Nous/actions?query=branch%3Amigration%2Fbuild280-source-tree-ci)

## Review before integration

[Draft PR #7](https://github.com/rjmjr69/Nous/pull/7) is the current Build280 source-tree integration review. Main has been synchronized into the branch and GitHub reports it mergeable, but the PR remains draft and unmerged. Owner review and explicit approval are required.

PR #6 uses the older `chore/github-ci-foundation` head and is superseded for current migration. Do not merge PR #6. Do not merge PR #7 until the owner has reviewed the complete diff and explicitly approved.

Review source diffs, tests, lint, artifact hashes and security boundaries. A successful CI build is not a physical-device acceptance result.

## Product invariants

- Free Only is the default.
- Paid API use requires explicit owner authorization.
- Pollinations image generation requires a verified `questPollenOnly=true` key; Quest exhaustion must not fall back to paid balance.
- Models cannot authorize their own tool calls.
- Sensitive actions require app-owned scoped permissions and owner approval.
- Credentials must not appear in logs or diagnostics.

## Main project documents

- [Project map](NOUS_PROJECT_MAP.md)
- [Roadmap](NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md)
- [Master handoff](NOUS_MASTER_HANDOFF.md)
- [Build history](NOUS_BUILD_HISTORY.md)
- [Security model](NOUS_ADDON_SECURITY_MODEL.md)
- [Research standards](NOUS_RESEARCH_STANDARDS.md)
- [Branch inventory](NOUS_BRANCH_INVENTORY_2026-12-06.md)
- [Current status report](NOUS_STATUS_2026-12-06_BUILD281.md)


## Current verified checkpoint — December 6, 2026

- Read NOUS_STATUS_2026-12-06_BUILD285.md first; older Build277/Build280 notes below are historical.
- Integrated candidate: Build285 1.10.251, run #1248 passed 1,050 Full/Lite tests, Lint and Full/Lite debug APK assembly.
- PR #7 source migration: current head 6ac6bcd5aff428684a83d7c9c2db93f93b719474, run #1271 passed; draft/open/unmerged; owner approval required.
- PR #8 Penpot bridge: clean branch, workflow #35 passed; device/browser acceptance pending.
- Dropbox Build269 backup is verified; latest integrated artifact archive is still pending.
- Next feature candidate: Build286 owner approval review center on Build285; keep it isolated from migration and Penpot PRs.


## Active work after Build285

- Build286 is the security-reconciliation and owner approval review branch (draft PR #10, CI run #1313 in progress).
- Build287 is the response-only pinch zoom GUI branch (draft PR #11, CI run #1315 pending).
- Build285 remains the last verified integrated candidate; Build286 and Build287 are not yet accepted.
- The Build285/PR #7 ancestry divergence requires selective security porting, not a blind merge.


## Build288 / Build289 next steps

- Build288 PR #12 provides the bounded in-memory owner approval inbox foundation; latest CI run #1349 is in progress.
- Build289 will wire that inbox into AgentTaskExecutor and one app-authored encrypted local-note action. No external side effects or paid API use are included in the first action.
- Detailed specification: [NOUS_BUILD289_FIRST_OWNER_APPROVED_LOCAL_ACTION_SPEC.md](NOUS_BUILD289_FIRST_OWNER_APPROVED_LOCAL_ACTION_SPEC.md).

## December 6 — parallel development checkpoint

### Validated feature branches
- Build286 / 1.10.255 — PR #10. Run #1345 passed; Full/Lite tests, lint and debug APK artifacts completed. This line contains the selective security reconciliation and owner approval review.
- Build287 — PR #11. Run #1352 passed after restoring the image-preview transform import. Assistant-response pinch zoom is per-message; only two-finger pinch is consumed, preserving one-finger scroll and selection.
- Build288 — PR #12. Run #1353 passed after removing duplicate approval cards. The process-local inbox remains bounded to eight requests/two minutes, revalidates the exact request at grant issuance, and fails closed on owner/guest errors. This is an inbox foundation, not an action executor.

### Active build branches
- Build289 / 1.10.267 — PR #13, branch `feature/build289-owner-approved-local-note`. Run #1364 is validating the first end-to-end owner-approved local action: one fixed LOCAL_WRITE tool creates a private note in app-private encrypted storage. The exact title, body and fixed destination are shown before approval; body is capped at 700 characters so the full content fits the approval preview. The Tasks Work Center displays saved notes after verified write. No network, external connector, paid API, shell, arbitrary path or background execution.
- Build290 / 1.10.271 — PR #14, branch `feature/openrouter-provider-intelligence`. Run #1356 is validating OpenRouter routing changes: free-only uses `provider.only` without forced `provider.order`, preserving adaptive provider selection inside the verified free allowlist; Smart leaves OpenRouter's adaptive router alone; Fastest explicitly requests latency sorting. `X-OpenRouter-Metadata: enabled` is parsed to attribute the selected provider/model when top-level metadata omits it.

### Penpot bridge security follow-up
- PR #8 remains the original read-only bridge draft with outstanding review findings.
- PR #15 stacks a hardening branch on PR #8: unconditional 48 KiB task-response cap, per-connection response binding to prevent stale task replies crossing reconnects, library deduplication before the eight-library cap, real SHA-256 tamper tests, read-only build job separated from privileged publication, and source-freshness gating before Pages deployment. Latest workflow run #43 is pending; prior runs #36–#41 exposed and corrected build-script issues.

### Source migration and coordination
- PR #7 remains draft. Run #1332 passed, and current source includes the exhaustive Penpot hierarchy branch, release-signing checks at signed package execution rather than Gradle configuration, preference restore allowlists, conversation read-error checks, and durable restore terminal markers. Code review state still needs a fresh review/owner disposition; do not merge solely on the green run.
- PR #9 remains documentation-only and keeps all feature branches isolated. PR #10–#15 remain draft and require review/explicit owner approval before merge.
- Dropbox's inspected build-artifact folders still lag GitHub: Build280 was the newest archived artifact set in the folders inspected; newer build outputs are available as GitHub Actions artifacts and have not yet been mirrored there.

### Safety and release
- All Android CI runs above produce debug artifacts only. No production signing, keystore rotation, release publication or merge was performed.
- Paid providers remain owner-authorized only; Build289's local note action is free/local and has no external side effects.

### Research references
- OpenRouter provider selection: https://openrouter.ai/docs/guides/routing/provider-selection
- OpenRouter adaptive-routing design update: https://openrouter.ai/blog/announcements/how-we-rebuilt-provider-routing/
- OpenRouter Chat Completions routing metadata header and response schema: https://openrouter.ai/docs/api/api-reference/chat/send-chat-completion-request

## Build289/Build290 validation results

- Build289 / 1.10.267 — PR #13, branch feature/build289-owner-approved-local-note. Run #1364 PASSED: Full 574/574 and Lite 574/574, zero failures/errors/skips; Android Lint and Full/Lite debug APK assembly passed. The first owner-approved encrypted local note is wired into Tasks/Work Center with exact title/body preview, fixed destination and saved-note listing. Lite APK SHA-256 290985700f3d99acfecdeae1b8f1adcea2ddf2662e5b0ea0b8aeaf5f1d2281c7; Full APK SHA-256 d639309ebf3fe372fdd94e40fc904459da2fbc7bbf6a3cd7c43b2aad1ae0256d.
- Build290 / 1.10.271 — PR #14, branch feature/openrouter-provider-intelligence. Run #1356 PASSED: Full 573/573 and Lite 573/573, zero failures/errors/skips; Android Lint and Full/Lite debug APK assembly passed. Free Only now preserves OpenRouter adaptive selection within the verified allowlist; Smart uses the default router; Fastest requests latency sorting; selected endpoint metadata populates provider attribution. Lite APK SHA-256 27e89e24fdd52bb6fb29db4b9b488e3630ae9008b0b48f8feed399ad05e6f601; Full APK SHA-256 a1e9e18476ab1c4eb40558631909f2a33b17e5b9ebe0e83705d8e076e3818835.


## Build291 — chat-requested private note (December 6)

- Draft PR #16, branch `feature/build291-chat-approved-local-note`, version 1.10.275 / code 291, stacked on Build289.
- Chat advertises the local-note tool only for an explicit note request; negative or unrelated messages do not receive the tool schema. The runtime independently checks the same intent gate.
- The model can propose title/body, but the full content and fixed NOUS encrypted private-notes destination must be approved by the owner. Build289's encrypted store and exact-action single-use grant remain the only write path.
- Owner denial/timeout/session change stops the current tool loop without retry. At most one note is created per user request. All other write-capable tools remain excluded.
- Full/Lite CI is pending on the latest exact head. Physical-device acceptance remains required.
- Specification: [NOUS_BUILD291_CHAT_NOTE_TOOL_SPEC.md](NOUS_BUILD291_CHAT_NOTE_TOOL_SPEC.md).


## December 6 — latest parallel development checkpoint

- **Build289 / PR #13:** encrypted private-note action passed exact-head run #1364. Full/Lite: 574 tests each, zero failures/errors/skips; Lint and debug APK assembly passed. This is a draft feature branch, not merged or device-accepted.
- **Build290 / PR #14:** OpenRouter adaptive provider routing and actual provider/model attribution passed run #1356. Full/Lite: 573 tests each; Lint and debug APK assembly passed. Free Only retains verified zero-price endpoint allowlisting, no fallback and BYOK owner attestation.
- **Build291 / PR #16:** explicit-intent chat integration for one owner-approved encrypted note passed exact-head run #1372. Full/Lite CI, Lint, debug APKs and artifacts succeeded. Other write tools remain excluded; denial/timeout stops the tool loop.
- **Penpot / PR #15:** security-hardening workflow run #43 passed pinned upstream build, plugin tests, bundle validation and guarded publication job. Pages deployment was skipped because Pages is not enabled.
- **Build292 / PR #17:** in progress on `feature/build292-openrouter-privacy-routing`. Adds an explicit owner-controlled OpenRouter privacy option requesting `zdr: true` and `data_collection: "deny"`, while preserving Free Only allowlists, zero-price caps, no-fallback and Fastest sorting. It is opt-in and fails closed if no eligible endpoint exists. Latest CI run #1380 is pending.

### Current gates
1. Complete Build292 Full/Lite CI and inspect exact-head diagnostics.
2. Perform owner-controlled phone acceptance for Build287 response zoom and Build289/291 private-note approval; verify real OpenRouter provider/model attribution.
3. Validate the current PR #15 head after its workflow-generated bundle commit; keep Pages deployment unclaimed until repository Pages is enabled.
4. Keep PRs #7–#17 separate; no merge, production signing or paid-provider authorization without owner approval.


## Additional review work — December 6

- PR #7 source migration: fixed the backup export boundary so the AES-GCM 16-byte authentication tag is included in the ciphertext/Base64 size cap; removed disabled automatic vault-mirroring callers that still eagerly serialized conversation history despite an empty passphrase; launch backup discovery now recognizes v4 and reads candidates through a bounded streaming reader. New boundary/discovery tests were added. Exact-head Full/Lite CI run #1392 is in progress.
- Build292: strict OpenRouter privacy request policy passed run #1380 on source head 50aa023de37afdc31b5d9ca0c865d86c234327981b; a changelog-only follow-up is being validated in run #1393.


### Exact-head revalidation — December 6
- Build290 follow-up current PR head 049655341118ef23446b46e6a07ac6c44d8a3129 passed run #1382 (Full/Lite tests, Lint, debug APKs, source archive and diagnostics).
- Build291 follow-up current PR head 4f60dedc2f48438818e63bc7cb0a84f90f46c60d passed run #1381 (Full/Lite tests, Lint, debug APKs, source archive and diagnostics).


## PR #7 source-migration review follow-up — current scope

- Added an explicit Android Network Security Configuration: cleartext is denied by default and permitted only for localhost/loopback hosts; external HTTP remains blocked.
- Updated Android Studio minimum guidance to Panda 3 (2025.3.3 Patch 1) or newer for the API 37 / AGP 9.1.1 baseline.
- Source verifier now rejects root-level NOUS ZIP inputs and legacy ZIP/patcher workflow references.
- Restore rollback now journals each imported conversation ID before its file write and deletes only those IDs. A concurrent owner chat created during restore is not inferred as an import and is preserved.
- The same transaction-aware import callback is used for both encrypted system backups and legacy workspace bundles. Added regression coverage for concurrent chats and interrupted restore recovery.
- Exact-head Full/Lite CI run #1408 is in progress; the Windows Gradle bootstrap and remaining review findings are still open.


### Build292 exact-head validation complete
- Current PR #17 head 2bb33a7bad1e7e66903874e67beb02eacac2dbba passed run #1393. Full/Lite unit tests, Android Lint, Full/Lite debug APK assembly, source archive and diagnostics succeeded. Real OpenRouter endpoint acceptance and handset UI acceptance remain open.


### Build292 diagnostics refinement — December 6
- Live Context and Copy Diagnostics now include the OpenRouter strict-privacy setting state (ZDR and data-collection denial requested) alongside actual provider/model, routing mode, eligible routes, Free Only and fallback state. This makes the owner-controlled privacy constraint visible in the same diagnostic artifact used to inspect route attribution.
- Exact-head validation of the diagnostics UI and changelog is pending in run #1410; previous Build292 source and docs head passed run #1393.


### Build292 diagnostics validation complete
- Exact PR #17 head 433f3144f2d28b8e38f8496a74e92c6cd5f48d1a passed run #1410. Strict-privacy state is visible in Live Context and Copy Diagnostics beside actual provider/model, route mode, eligible route order, Free Only and fallback state. Full/Lite tests, Lint, APK assembly, source archive and diagnostics passed.


## Build280 source-migration review reconciliation
See [NOUS_BUILD280_REVIEW_RECONCILIATION_2026-12-06.md](NOUS_BUILD280_REVIEW_RECONCILIATION_2026-12-06.md) for the fixes now implemented, the remaining CodeRabbit findings, current CI heads and explicit merge gate.


## Additional PR #7 review fixes — December 6
- Attachment previews now default to empty, preventing accidental persistence of full Base64 image payloads when a producer omits the thumbnail.
- Penpot token inventory enumerates only the remaining prefix that fits the 30-token output cap.
- OpenRouter reasoning-detail accumulation tracks encoded size incrementally, preserves exact final-size validation and stops immediately when the reasoning stream becomes incomplete.
- Removed the unused conflicting connector approval helper; the active approved-connector execution path remains unchanged.
- Added regression tests for attachment preview privacy, bounded Penpot token enumeration and OpenRouter reasoning delta aggregation/oversize rejection. Latest exact-head CI run #1420 is pending.


## Branch integration guidance
The verified Build286–Build292 dependency graph and safe integration sequence are in [NOUS_PROJECT_MAP.md](docs/NOUS_PROJECT_MAP.md) and [NOUS_BRANCH_INVENTORY_2026-12-06.md](docs/NOUS_BRANCH_INVENTORY_2026-12-06.md). Build289/290 and Build291/292 are sibling branches; they must be reconciled before a combined release rather than merged as one linear stack.


> **CANONICAL STATUS OVERRIDE — December 6, 2026 (Build292)**
>
> This section supersedes older build numbers and pending-run statements elsewhere in this document. The latest documented engineering milestone is Build292 (version 1.10.279), not Build281. Feature PRs remain separate drafts; a higher build number does not imply that sibling branches have been combined into one APK.
>
> **Verified exact-head CI:** Build289 PR #13 run #1364 (574 Full + 574 Lite tests); Build290 PR #14 run #1382; Build291 PR #16 run #1381; Build292 PR #17 run #1410. Build290–292 validation includes Full/Lite tests, Android Lint, Full/Lite debug APK assembly, source archive and diagnostics. Build292 run #1410 also covers strict-privacy state in Live Context and Copy Diagnostics.
>
> **Other verified work:** Penpot hardening PR #15 run #43 passed plugin build/tests, bundle validation and guarded publication; Pages deployment was skipped because Pages is not enabled. PR #7 source-migration follow-ups passed run #1411; later attachment-preview, Penpot token-cap, OpenRouter reasoning accumulator and connector-helper fixes are reported in exact-head runs #1428/#1429, whose final status must be checked before claiming completion.
>
> **Open owner/device gates:** Build287 response zoom and Build289/291 private-note flows need phone acceptance; OpenRouter provider/model attribution and strict-privacy routing need a real request; PR #7 still needs remaining CodeRabbit reconciliation and exact-head confirmation; PR #15 current head needs confirmation after its generated bundle commit. No merge, release signing or paid-provider authorization has occurred.
>
> **Integration topology:** Build289 and Build290 are siblings off Build288; Build291 continues Build289; Build292 continues Build290. Build287 continues Build286. A combined release baseline must explicitly reconcile these branches and pass a fresh full CI run. Do not equate independent PR success with a combined application.
>
> **Current owner safeguards:** Free Only remains default; paid routes require explicit owner authorization and budget preflight; strict OpenRouter privacy is opt-in and is not a legal compliance guarantee; no automatic paid fallback; model output never grants execution authority; consequential local writes require exact owner approval; no production signing or merge without explicit owner approval.


## Build293 active development — PR #18

**Branch:** feature/build293-openrouter-privacy-response-zoom  
**Base:** feature/build292-openrouter-privacy-routing  
**Version:** 1.10.280 / versionCode 293  
**CI:** Run #1438 is currently in progress; no passing result is claimed.

Build293 carries Build292's OpenRouter strict-privacy routing into a candidate that also includes Build287's assistant-response-only pinch zoom. The implementation uses independent saveable state per assistant response, clamps zoom to 80%–240%, and double-tap resets the selected response. User-message size, composer, app chrome, one-finger scrolling, text selection and image-preview gestures are intended to remain unaffected. Regression tests cover zoom bounds and invalid inputs.

Build289/291 encrypted private-note functionality is not included in Build293 and remains on its own branch. This PR is draft only; no merge, release signing or paid-provider authorization has occurred. Physical-device acceptance remains required.
