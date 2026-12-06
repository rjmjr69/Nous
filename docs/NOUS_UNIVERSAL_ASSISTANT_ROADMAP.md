# NOUS Universal Assistant Roadmap

**Updated:** December 6, 2026  
**Current phase:** Source-tree consolidation with parallel feature and GUI development

## Product north star

NOUS is intended to become a lightweight, local-first, free-first personal assistant that can reason, research and carry out owner-authorized work. It should combine a familiar chat experience with a transparent Work Center, modular provider/integration capabilities, durable tasks and owner-controlled security.

## Current milestone board

| Milestone | Workstream | Status | Acceptance evidence |
|---|---|---|---|
| M0 | Stop main's automatic legacy ZIP failures | Complete | Manual-only coordination workflow; no root ZIP |
| M1 | Preserve Build178 rollback baseline | Complete | `archive/build178-snapshot-2026-12-06` |
| M2 | Commit Android source tree and remove ZIP build dependency | In progress | Build280 direct-source CI |
| M3 | Stabilize Build277 routing/security/accessibility | In progress | Full/Lite tests, lint and APK build |
| M4 | Living Interface / Signal Loom GUI | Prototype advanced | Figma dark phone + expanded Work Center |
| M5 | OpenRouter model/route/image/quota intelligence | Continuing | Catalog-grounded eligibility and quota regression tests |
| M6 | Agent task execution and durable recovery | Continuing | Owner session, action authorization, checkpoints and cancellation tests |
| M7 | Device acceptance and release preparation | Not started | Install, launch, provider, image, backup and signing gates |

## M2 — Source-tree consolidation (Build280)

**Branch:** `migration/build280-source-tree-ci`

- Build directly from committed `AetherAI/` source.
- Remove the root `NOUS-*.zip` selection/fallback path.
- Pin Gradle 9.3.1 and Java 21 in CI.
- Run Full and Lite unit tests, Android Lint and debug APK assembly.
- Upload diagnostics, test reports, lint reports, APKs and SHA-256 metadata.
- Keep main as documentation/coordination only.
- Preserve Build178 on its archive branch.

Historical patchers are version-locked. The Build178 Compose patcher targets Build178 → Build179, while the Build244 OpenRouter patcher targets Build243 → Build244. Build277 already contains the Compose extraction and OpenRouter `limit_source` handling; those old patchers must not be replayed against Build277.

**Exit criteria:** green Full/Lite CI, source verifier pass, readable diff, owner-reviewed PR, and successful device smoke test.

## M3 — Build277 feature stabilization

**Branch:** `feature/build277-adaptive-accessibility-router-security`

- Keep model-specific image eligibility grounded in the provider/model catalog.
- Preserve Free Only and explicit paid-use authorization.
- Keep owner-session gating fail-closed.
- Ensure cancellation is propagated while sensitive diagnostics are sanitized.
- Test provider routing, tool advertisement, permission gates and adaptive navigation.
- Do not hide failures by disabling assertions or skipping security tests.

**Exit criteria:** Full/Lite tests, lint and APK assembly pass; behavioral failures are fixed in implementation or corrected fixtures; no test is weakened merely to obtain a green run.

## M4 — Build279 Living Interface / Signal Loom

**Design branch:** `design/build279-living-interface-prototype`

Figma file: https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP

Current deliverables:
- Dedicated Dark token collection, preserving the existing Light token collections.
- Editable 390×844 dark phone idle-chat screen (node `16:422`).
- Editable 1440×960 dark expanded Work Center (node `16:464`).
- Shared dark shortcut, presence, mobile navigation and rail navigation components.
- Explicit owner-control, Free Only, route-transparency and task-evidence patterns.

Next design work:
1. Add the active-conversation phone state; the idle greeting must disappear after the first message.
2. Keep response text readable and support response-only zoom in the Android implementation.
3. Show actual provider, exact model ID and routing mode only when runtime metadata exists; never invent route values.
4. Add compact, medium and expanded responsive behavior.
5. Convert approved screens into Compose implementation tasks on a separate feature branch.
6. Preserve owner choice for presentation mood; appearance preferences never change permissions or provider eligibility.

## M5 — OpenRouter and provider intelligence

- Treat OpenRouter as a first-class modular provider using its OpenAI-compatible endpoint.
- Use live catalog metadata for model IDs, supported input modalities and model-specific image eligibility.
- Distinguish account quota exhaustion from upstream provider capacity using explicit `limit_source` metadata when available.
- Keep cache age, key fingerprint, request budget and provider health visible in diagnostics.
- Prevent repeated retries when account-level quota is exhausted.
- Keep image-generation providers and image-understanding models as separate capabilities.

## M6 — Agent execution

- App-owned tool definitions and trusted handlers only.
- Owner session must be active before read-only tools are advertised or tools execute.
- Sensitive actions require explicit, scoped approval.
- Tool argument schemas are strict and bounded.
- Cancellation must propagate; error text must not expose credentials or private data.
- Durable tasks need checkpoints, idempotency and recoverable state transitions.

## M7 — Device acceptance and release

Required before any production release:
- Install Full and Lite debug APKs on a physical Android device.
- Verify startup, chat, scrolling, attachments, image generation, provider attribution and model ID display.
- Verify Free Only blocks paid providers.
- Verify owner approval and permission boundaries.
- Verify backup/restore and keystore invalidation behavior.
- Check battery, storage, network and app startup cost.
- Decide production signing-key reuse/recovery; configure GitHub secrets only with owner authorization.
- Archive source, APK, diagnostics, test results and checksums in Dropbox.
- Do not equate CI success with device acceptance.

## Parallel branch rules

- Build280 owns source-tree migration and CI foundation.
- Build277 owns routing, accessibility and security feature stabilization.
- Build279 owns Figma prototype and GUI specification.
- Build178 archive is immutable rollback evidence.
- Main owns documentation and coordination only.
- One writer per branch; no automatic merges; all integration PRs require owner review.

## Research and engineering standards

Use primary specifications and official vendor documentation first, then peer-reviewed research and field-tested release practices. Relevant sources include the JVM Specification, Android DEX format, Gradle dependency verification, Google SRE release/canary guidance, NIST SSDF and empirical CI/flaky-test research. See `NOUS_BUILD280_SOURCE_TREE_MIGRATION.md` for the source-migration evidence and references.

## December 6 checkpoint — parallel Build277/278/280/281 progress

The current implementation has advanced beyond the earlier Build241/Build277-only checkpoint. Current verified CI outcomes:

| Workstream | Branch | CI | Status |
|---|---|---:|---|
| Build277 routing/security/accessibility | `feature/build277-adaptive-accessibility-router-security` | #1176 | Passed |
| Build278 route/tool registry hardening | `security/build278-route-and-tool-registry-hardening` | #1193 | Passed |
| Build280 committed-source migration | `migration/build280-source-tree-ci` | #1191; source archive #1190 | Passed; PR #7 draft/open |
| Build281 Pollinations Quest-only image reliability | `feature/build281-pollinations-quest-only-image-fallback` | #1195; preceding #1194 | Passed |
| Build279 GUI | `design/build279-living-interface-prototype` | Design commits | Prototype; production implementation pending |

### Updated milestone board

| Milestone | Workstream | Status | Next acceptance |
|---|---|---|---|
| M0 | Stop legacy automatic main failures | Complete | Keep main manual-only |
| M1 | Preserve Build178 rollback | Complete | Keep archive immutable |
| M2 | Committed source-tree migration | CI passed; PR #7 draft | Owner review, artifact verification, device smoke test |
| M3 | Build277/278 routing and security | CI passed | Device/instrumented checks and integration review |
| M4 | Build279 Signal Loom GUI | Prototype advanced | Active conversation state, responsive spec, owner approval, Compose implementation |
| M5 | OpenRouter and provider intelligence | Continuing | Verify model catalog, quota-source handling, image modality and route metadata |
| M6 | Agent task execution and durable recovery | Continuing | Device task/approval/cancellation and restore tests |
| M7 | Build281 Pollinations Quest-only image | CI passed | Real account/device positive and negative acceptance |
| M8 | Device acceptance and release preparation | Not complete | Full/Lite install, provider/image/security/backup/accessibility checks; signing owner decision |

### Build281 cost/security clarification

Pollinations Quest Pollen is metered. The selected models in the recorded catalog snapshot have per-image Pollen costs; they are not zero-cost. NOUS must require a valid Quest-only secret key, reject paid-balance-enabled or overprivileged keys, filter to healthy models explicitly marked non-paid-only, and stop on insufficient Quest balance. Never silently use paid balance or a paid provider.

### Immediate sequence

1. Review PR #7 and its #1191 CI/source archive evidence; keep draft and unmerged until owner approval.
2. Verify the Build280 artifact contents and hashes, then upload accepted APK/source/diagnostics to Dropbox.
3. Complete Build281 physical-device Quest-only positive, paid-enabled negative and exhausted-balance tests.
4. Continue GUI and Penpot tracks independently; turn the approved Build279 design into Compose work.
5. Continue OpenRouter and agent-runtime work without weakening Free Only, owner-session, scoped-approval or secret-redaction boundaries.
6. Update build history only with CI evidence and artifact paths that have actually been checked.
