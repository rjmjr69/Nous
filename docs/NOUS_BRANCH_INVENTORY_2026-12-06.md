# NOUS Git Branch Inventory — 2026-12-06

## Scope and safety
GitHub returned 100 branches on page 1; page 2 returned no additional branches. This is a **name and tip-SHA inventory**, not yet a full ancestry/commit ownership audit. A branch name or old timestamp is not sufficient evidence that a branch is safe to delete. Preserve every unclassified branch until its unique commits, base ancestry, open PR, workflow runs, artifacts, and dependencies are reviewed.

## Known high-priority branches
- `main`: protected default branch; observed SHA `7c2ca600`; legacy Build178 ZIP remains at root.
- `chore/github-ci-foundation`: PR #6 source recovery/workflow repair; recovered `AetherAI/` source tree, not merged.
- `feature/build277-adaptive-accessibility-router-security`: active Build277 UI/router/security branch; latest test/security changes await CI.
- `security/build278-route-and-tool-registry-hardening`: Build278 legacy patcher branch; run #1080 failed six tests and selected Build178 ZIP instead of canonical source.
- `design/build279-living-interface-prototype`: Figma Signal Loom desktop/phone design; phone nav needs accessible touch targets.
- `feature/build214-openrouter-chat-tool-loop`: PR #5; CI passed, but CodeRabbit has unresolved changes-requested findings.
- `feature/build213-trusted-tool-runtime`: PR #5 dependency/base branch.
- `chatgpt-write-access-test`: PR #1 draft; legacy docs/configuration, 223 commits, requires ancestry review.
- `test/coderabbit-integration-check-2`: PR #3 is an intentional test fixture; PR description says do not merge.

## Open pull requests
| PR | Head → base | State / disposition |
|---|---|---|
| [#6](https://github.com/rjmjr69/Nous/pull/6) | `chore/github-ci-foundation` → `main` | Open; Actions checks passed on prior heads; CodeRabbit PMD timed out and latest review is incomplete; source recovery priority |
| [#5](https://github.com/rjmjr69/Nous/pull/5) | `feature/build214-openrouter-chat-tool-loop` → `feature/build213-trusted-tool-runtime` | Open; Actions and CodeRabbit checks passed, but CodeRabbit requested changes; fix unresolved threads before merge |
| [#3](https://github.com/rjmjr69/Nous/pull/3) | `test/coderabbit-integration-check-2` → `main` | Open; intentional test fixture; do not merge |
| [#1](https://github.com/rjmjr69/Nous/pull/1) | `chatgpt-write-access-test` → `main` | Open draft; old docs/config; do not merge without full review |

## All branches
| Branch | Tip SHA | Current disposition |
|---|---|---|
| `chatgpt-write-access-test` | `28f66b8d` | PR #1 draft; legacy documentation/configuration branch |
| `chore/build274-size-audit` | `f26bb5d6` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `chore/github-ci-foundation` | `62b3d53e` | PR #6 source recovery and workflow repair; open |
| `design/build279-living-interface-prototype` | `a12bbc2d` | Build279 Signal Loom Figma design track; phone nav accessibility revision needed |
| `feature/build206-capability-manager` | `dc58cfa8` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build207-research-workspace` | `698f305b` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build208-research-source-intelligence` | `d1f61dbb` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build209-openrouter-tool-calling` | `c9a37c4e` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build210-backup-restore-reliability` | `8f28741b` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build211-restore-keys-pin-autounlock` | `c8f24679` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build212-credential-restore-roundtrip` | `73cb6cab` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build213-trusted-tool-runtime` | `23b401ea` | PR #5 dependency/base branch |
| `feature/build214-openrouter-chat-tool-loop` | `025360df` | PR #5 OpenRouter tool loop; CodeRabbit changes requested |
| `feature/build215-tool-loop-coordinator` | `b5522223` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build216-free-only-security-hardening` | `dea581bf` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build217-integrated-from-build216` | `63e75f21` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build217-notification-owner-session-hardening` | `653496d1` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build218-strict-openrouter-tool-batches` | `9fcdc349` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build219-combined-openrouter-notification-hardening` | `6ef49505` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build220-restore-navigation-ux` | `77907ff4` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build221-durable-task-checkpoints` | `9418c96b` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build222-agent-task-runtime-recovery` | `f7f9793d` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build223-agent-task-orchestration` | `3aacac03` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build224-durable-agent-jobs` | `36c308b0` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build225-agent-job-store-integrity` | `a323f669` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build226-openrouter-endpoint-routing` | `a0b9aecd` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build227-action-provenance-envelope` | `ba06eea7` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build228-encrypted-research-workspace` | `df72edc1` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build229-intent-observation-boundary` | `7f7559de` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build230-adaptive-expressive-interface-design` | `4a6569b1` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build230-encrypted-workspace-export-import` | `4be88ec8` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build230-permission-necessity` | `e81e2b07` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build230-workspace-export-import` | `84fc9a30` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build231-capability-aware-task-intake` | `daa7c23c` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build231-encrypted-workspace-backup-portability` | `f196a8d1` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build233-portable-research-workspace-backup` | `7f193c17` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build234-capability-aware-task-intake` | `da26dc53` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build234-capability-explorer` | `5674379b` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build235-capability-aware-task-intake` | `ff1d3c3f` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build236-integrated-security-backup-capability` | `17334c22` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build237-openrouter-universal-provider` | `d0c5b4f6` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build238-optional-local-runtime` | `364b2b47` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build239-openrouter-quota-intelligence` | `0250bab1` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build240-integrated-openrouter-backup-security` | `81847cbf` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build241-secure-openrouter-unified` | `a2882d87` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build242-secure-full-lite-local-runtime` | `e4229152` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build243-agent-activity-state-contract` | `230796d8` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build244-openrouter-limit-source-intelligence` | `993a6f63` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build245-openrouter-reset-header-resilience` | `1378dc02` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build245-provider-error-recovery-contract` | `dbade7d0` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build246-quota-routing-regression` | `dc8e9bae` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build247-quota-router-test-fixture-fix` | `59c81f79` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build248-openrouter-account-quota-router-guard` | `6a2a30a6` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build249-tool-loop-incomplete-stream-guard` | `b7670b26` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build250-provider-response-health-telemetry` | `1c6855f2` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build251-provider-diagnostic-secret-redaction` | `89311cf6` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build252-openrouter-error-body-parser` | `d0f56d67` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build253-agent-job-store-corruption-guard` | `20533905` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build254-openssf-scorecard` | `cd57954b` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build255-encrypted-owner-memory-conversations` | `93abe87a` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build256-penpot-mcp-client-foundation` | `667e9e71` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build257-generic-mcp-sdk-client` | `ef805363` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build258-mcp-oauth-security-foundation` | `a71f63c2` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build259-mcp-oauth-coordinator-foundation` | `f0a4fa55` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build260-penpot-session-registry` | `4a55d5da` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build261-mcp-oauth-metadata-discovery` | `f099d5cf` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build262-penpot-oauth-pkce-vault` | `90ed842b` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build263-penpot-session-selection` | `7507c599` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build264-penpot-readonly-inspection` | `08d49bf1` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build265-penpot-key-handoff` | `7b0dea3e` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build266-penpot-connection-health` | `d6a8f2e8` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build267-penpot-install-readiness` | `b99a5a5c` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build268-penpot-readonly-inspection` | `745247f4` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build269-penpot-hierarchy-inspection` | `c174c8cf` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build270-agent-approval-timeout-recovery` | `21c5e0ea` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build271-semantic-tool-loop-guard` | `20b6bd7e` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build272-owner-task-inbox` | `10a2f219` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build273-pollinations-quest-only-guard` | `1ba50d10` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build275-approval-ttl-coordination` | `1e65c3e4` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build276-adaptive-signal-loom` | `fd75a16e` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/build277-adaptive-accessibility-router-security` | `3d48aacf` | Active Build277 adaptive UI/router/security branch; CI pending |
| `feature/build277-owner-approval-review-ui` | `01123283` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/dropbox-build-archive` | `afb0d976` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/guest-agent-foundation` | `3dd77f74` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/penpot-bridge-diagnostics` | `27a443ae` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/penpot-least-privilege-bridge` | `7a0a25ba` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/penpot-readonly-plugin` | `8df27263` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `feature/quality-engineering-roadmap` | `45a99173` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `fix/build270-dropbox-connector-backup` | `e5ee1da5` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `fix/build270-dropbox-connector-backup-path` | `f9731234` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `fix/dropbox-oauth-diagnostics` | `e78210a8` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `main` | `7c2ca600` | Protected default branch; still legacy Build178 ZIP as root source |
| `penpot-cimd-hosting` | `6b52ab9b` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `penpot-cimd-v2` | `36bf8dc6` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `penpot-cimd-v3` | `91be1bd9` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `research/penpot-cimd-hosting` | `e967b364` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `research/penpot-hosted-mcp-bridge` | `b8bd2786` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `security/build278-route-and-tool-registry-hardening` | `26609da8` | Build278 legacy patcher workstream; run #1080 failed tests; stale Build178 source |
| `test/coderabbit-integration-check` | `2327f3a9` | Unclassified — inspect unique commits, base ancestry, open PRs and latest CI before integration or cleanup |
| `test/coderabbit-integration-check-2` | `bdb26495` | PR #3 CodeRabbit test fixture; do not merge |

## Required next pass
1. For each branch, identify its actual base commit and compute unique commits relative to the base and `main`. Do not trust the current compare wrapper's anomalous counts without cross-checking against raw GitHub compare output.
2. Group by dependency: provider/tool runtime foundations, OpenRouter tool loop, OAuth/PKCE and encrypted memory security, adaptive UI/accessibility, Figma design, CI/documentation.
3. Inspect latest workflow runs and artifacts; classify each branch as green, failing, pending, stale, or no workflow.
4. Port useful patcher-only work onto canonical `AetherAI/` source; retire patcher mirrors only after no workflow depends on them.
5. Merge only reviewed, tested, dependency-correct PRs. No mass deletion or blind merge.


## Repository source-of-truth repair — latest
- PR #6 now proposes no push trigger, PR-only source validation, manual workflow_dispatch, and direct committed-source build. It removes archive fallback.
- Build178 ZIP preserved on branch archive/build178-snapshot-2026-12-06 at original main SHA 7c2ca600. The ZIP was deleted from the PR #6 branch; merge will remove it from main.
- PR #6 remains open/unmerged. Review latest workflow and CI before owner-approved merge.
- The requested ci/patch_compose_refactor.py was not found in main, PR #6, or Build277 trees. Build276 run #1071 passed APK assembly; require the new direct-source CI run before migration acceptance.
