# NOUS Chat Handoff — December 6, 2026

**Prepared:** 2026-12-06 00:06 ET  
**Repository:** https://github.com/rjmjr69/Nous  
**Receiving chat instruction:** Continue work across independent branches. Do not merge or release without explicit owner approval.

## Current verified position

| Track | Branch | Latest commit | CI status |
|---|---|---|---|
| Source-tree migration | `migration/build280-source-tree-ci` | `0a91da05fc82713f584e7f300a48f300a17e436e` | Run #1191 passed |
| Routing/security/accessibility | `feature/build277-adaptive-accessibility-router-security` | `24d0426eb8` | Run #1176 passed |
| Route/tool registry security | `security/build278-route-and-tool-registry-hardening` | `ab9ced8512` | Run #1193 passed |
| Pollinations Quest-only image reliability | `feature/build281-pollinations-quest-only-image-fallback` | `fc24e6a427` | Run #1195 passed |
| Living Interface GUI | `design/build279-living-interface-prototype` | `16316717dc` | Design prototype; implementation pending |
| Historical rollback | `archive/build178-snapshot-2026-12-06` | `7c2ca600cb` | Preserve unchanged |
| Coordination | `main` | `79fb742d98` | Docs/coordination only |

## What was completed in the source-migration sequence

- Main's Android ZIP-triggered build was removed from automatic push/PR activity; main is documentation/coordination only with a manual-only health check.
- Main has no root `NOUS-*.zip` and no Android source tree.
- Build178 was preserved on its archive branch.
- Build280 commits the real `AetherAI/` source tree and builds it directly with Gradle, eliminating root ZIP selection and old patcher anchor-string dependency.
- Build280 pins Java 21 and Gradle 9.3.1; it runs source verification, Full/Lite tests, lint and debug APK assembly.
- The old Compose patcher is Build178→179-specific; Build277 already contains `ColumnScope.ChatTabContent()`. The Build244 OpenRouter patcher is Build243→244-specific; Build277 already contains `limit_source` classification. Do not replay either old patcher against Build277.
- Build280 run #1191 passed; source archive/checksum workflow #1190 passed.
- PR #7 is open and draft. It contains 321 files / ~42.5k additions. Do not merge; owner review is mandatory.

## Build277/278/281

Build277's latest CI #1176 passed after a fixture correction for active owner-session advertisement and replacement of Robolectric/Espresso Compose UI-rule tests with pure adaptive-layout policy tests. Device/instrumented UI rendering remains open.

Build278 security route/tool registry hardening passed CI #1193.

Build281 version 1.10.235 passed CI #1195. Pollinations Quest-only rules require a valid `sk_` key with `questPollenOnly=true`, allowed least-privilege scopes, valid budget and a healthy live-catalog model with `paid_only=false`. Quest Pollen is metered, not free. Never silently use paid balance or a paid provider. Actual model is taken from `x-model-used`; response MIME is preserved.

## GUI status

Figma: https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP
- Dark idle chat: node `16:422`.
- Expanded Work Center: node `16:464`.
- Next: active-conversation state (idle greeting disappears), responsive compact/medium/expanded layouts, owner review, then Compose implementation on an isolated branch.
- Continue Penpot bridge work independently; do not block GUI progress on MCP/hosting investigations.

## Dropbox and Gmail

Dropbox is connected. Prior verified artifact backups include Builds269–271. Do not claim Build280/281 artifacts are archived until checking actual destination folder listings, byte sizes and SHA-256. Dropbox Project Control Center has a Build281 milestone; its old “queued” status has been superseded by CI #1195 success and must be corrected by the next chat.

Gmail has label `NOUS/GitHub Actions/Failed Runs`; prior project notes record 12 existing failed-run emails archived/read and a daily sorting automation. This is scheduled routing, not an immediate native Gmail filter. GitHub notification preferences remain owner-controlled.

## Immediate next steps

1. Inspect Build280 run #1191 and #1190 artifacts; verify Full/Lite APKs, source archive, diagnostics, manifest and checksums.
2. Review PR #7 completely, especially workflow, source verifier, Gradle/AGP/Kotlin pins, Full/Lite configuration and security-sensitive code. Keep it draft/unmerged until owner review.
3. Compare PR #7 to PR #6 (Build276 source) and document why Build280 is the newer candidate. Do not merge PR #6 by default.
4. Correct Dropbox Project Control Center's queued wording for Build281 and append current CI outcomes; upload/verify accepted Build280/281 artifacts only when actually available.
5. Continue Build277/278 security and routing follow-up, OpenRouter quota/model/image intelligence, durable agent execution, GUI/Compose, and Penpot bridge as parallel workstreams.
6. Run device acceptance for Full/Lite install, startup/chat, actual provider/model attribution, attachments, Quest-only image generation, paid-route denial, owner approval, backup/restore, accessibility and resource usage.
7. Keep production signing, GitHub signing secrets, paid provider authorization and branch merges owner-controlled.

## Required invariants

- Free Only is the default.
- Paid API use requires explicit owner authorization.
- Model output is untrusted input and never grants tool authority.
- Active owner-session and exact-scope permissions fail closed.
- Tool args are bounded; cancellation propagates; credentials are redacted.
- CI debug APKs are not release-signed.
- CI success is not physical-device acceptance.
- No automatic merges or release publication.
