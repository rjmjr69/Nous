# NOUS — December 6, 2026 Continuation Handoff

**Prepared:** 2026-12-06 00:12 ET  
**Repository:** https://github.com/rjmjr69/Nous  
**Purpose:** Continue seven independent workstreams without restarting completed investigation or duplicating research.

## Receiving-chat instruction — read first

Continue from the verified state below. **Do not restart the Build178 investigation. Do not repeat completed research.** Build178 has already been identified as the historical rollback snapshot and is preserved on `archive/build178-snapshot-2026-12-06`. Main is a documentation/coordination branch with a manual-only health workflow. The current source candidate is Build280's committed `AetherAI/` tree on `migration/build280-source-tree-ci`.

Do not merge PR #7, PR #6, or any feature branch; do not publish a release, create/change signing secrets, spend paid provider balance, or change device permissions without explicit owner approval. Keep Free Only as the default. CI success is not physical-device acceptance.

## Current verified repository state

- Repository: `rjmjr69/Nous`; default branch `main`.
- Main workflow is `workflow_dispatch` only, verifies no Android source tree and no root `NOUS-*.zip`.
- Build178 archive branch exists and must remain unchanged.
- PR #7: https://github.com/rjmjr69/Nous/pull/7
  - Title: Build280: restore committed Android source and direct-source CI.
  - State: open, draft, unmerged.
  - Base: `main`; head: `migration/build280-source-tree-ci`.
  - Latest reported head SHA: `5563f998427b998fb23bb196674589c75a3cbc0e`.
  - GitHub reports 327 changed files, 42,758 additions, 20 deletions, 81 commits, and `mergeable=false`.
  - No formal PR reviews or review threads were returned at the time of this handoff.
  - The latest verified Build280 run #1191 was on earlier head `0a91da05fc82713f584e7f300a48f300a17e436e`, not the current PR head. The current PR head has no associated pull_request workflow run in the checked endpoint. Re-run/verify PR-head CI after resolving mergeability; do not present #1191 as validation of the newer head.
- PR #6: https://github.com/rjmjr69/Nous/pull/6
  - Older `chore/github-ci-foundation` source recovery candidate, open/unmerged, 323 files, mergeable=false.
  - Superseded by PR #7 for current source migration. Do not merge PR #6 by default.
- Verified successful CI:
  - Build277 run #1176: https://github.com/rjmjr69/Nous/actions/runs/47607205142
  - Build278 run #1193: https://github.com/rjmjr69/Nous/actions/runs/47609820949
  - Build280 run #1191: https://github.com/rjmjr69/Nous/actions/runs/47609719127
  - Build280 source archive/checksum run #1190 (documented in the project log).
  - Build281 run #1195: https://github.com/rjmjr69/Nous/actions/runs/47610408618
- Build281 run #1195 artifacts are present in GitHub Actions and expire 2027-01-05:
  - Full/Lite APK ZIP: 61,960,095 bytes; artifact digest SHA-256 `dc4f918643ce081611cb92e3610f4d061c899a89098beaa52aa3e237cd8d7870`.
  - Diagnostics ZIP: 509,520 bytes; artifact digest `0669cf3e244554531028f427e700d5e67a4d001435c037a534d4e2a3cdacc9f`.
  - Source archive ZIP: 2,038,773 bytes; artifact digest `bfec09318d7103abf8d1bd948f6d00186b0d35d464ee790aa3fa4af4962caef9`.
  - These are GitHub artifact-container digests, not hashes of extracted APK files.
- Build280 run #1191 GitHub artifacts are present:
  - Source archive 2,010,201 bytes; digest `be0c92111fa464ecef44a62ccf964ab1f6284a6a0affb9410b03ca8cb4b33bdb`.
  - Diagnostics ZIP 500,311 bytes; digest `82097849aaa230b47fca99dd964b0ca4f17b59c9cbbc16a5bd5cfc4eb744a950`.
  - Full/Lite APK ZIP 61,926,061 bytes; digest `b0ee8b7bf39feaebf07e17b1c861d894c89a498e0305d7b02792c5527c1c38a3`.
  - Run #1191 is tied to the earlier Build280 SHA above, not current PR #7 head.
- Branches:
  - `migration/build280-source-tree-ci` — committed source migration/direct Gradle CI.
  - `feature/build277-adaptive-accessibility-router-security` — routing/security/adaptive layout.
  - `security/build278-route-and-tool-registry-hardening` — route/tool registry hardening.
  - `feature/build281-pollinations-quest-only-image-fallback` — Pollinations Quest-only image generation.
  - `design/build279-living-interface-prototype` — Signal Loom Figma GUI prototype.
  - `feature/penpot-readonly-plugin` and `feature/penpot-bridge-diagnostics` — read-only Penpot integration.
  - `feature/dropbox-build-archive` — optional artifact automation.
  - `archive/build178-snapshot-2026-12-06` — immutable historical snapshot.

## Seven independent workstreams

### 1. Source migration and PR #7 review
- Review PR #7 file-by-file, prioritizing root and nested workflows, source verifier, Gradle/AGP/Kotlin pins, Full/Lite product flavors, manifest, provider/agent/security code and generated artifacts.
- Investigate why GitHub currently reports `mergeable=false`; compare current base/head and resolve only on the migration branch.
- Run current PR-head CI after conflict resolution. Confirm Full/Lite tests, Lint, APK assembly, source archive and checksums.
- Compare PR #7 against PR #6; PR #7 is the newer candidate. Keep both unmerged pending explicit owner decision.
- Do not re-run Build178 analysis or replay version-locked Build178→179 / Build243→244 patchers on the newer source.

### 2. OpenRouter and provider intelligence
- OpenRouter is a first-class OpenAI-compatible provider. Catalog implementation already reads `architecture.input_modalities` for image input and `supported_parameters` for tool calling; unknown/stale metadata must fail closed.
- Continue catalog freshness, model ID accuracy, pricing/paid eligibility, quota-source classification, endpoint health, actual route/model diagnostics and fallback correctness.
- Distinguish image generation from image input/vision. Do not infer one capability from the other.
- Keep provider keys redacted; Free Only defaults on; paid APIs require explicit owner authorization.

### 3. Agent execution and security
- Continue durable agent tasks, app-owned tool definitions/handlers, owner-session checks, scoped grants, explicit approvals, checkpoints, idempotency, cancellation and recovery.
- Model output is untrusted input and never execution authority.
- Active owner-session checks must fail closed even when a tool declares no extra scopes.
- Approval UI must show action, exact scope, risk, affected data and expiry; model cannot preselect approval.
- Continue Build278 hardening independently of PR #7 migration review.

### 4. Build281 image generation — physical-device acceptance
- Build281 version 1.10.235, run #1195 passed CI.
- Before generation, server-attest `GET /account/key`: valid secret `sk_` key, `questPollenOnly=true`, model permission, non-expired/non-exhausted key budget, no unnecessary key/machine administration scopes.
- Read live official catalog; use healthy image models with `paid_only=false`; capture actual model from `x-model-used`; preserve JPEG/PNG/WebP MIME.
- Quest Pollen is metered, not free/zero-cost. Insufficient Quest balance must stop. Never use paid balance or silently fall back to a paid provider.
- Device matrix: valid Quest-only positive test; paid-enabled/overprivileged key blocked before image request; expired/invalid key rejected; insufficient Quest balance fails closed; actual model/MIME/preview verified; Settings key verification works.
- No owner secret key has been used in CI. Do not ask the owner to paste secrets into chat.

### 5. Build279 GUI and Compose development
- Figma file: https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP
- Dark idle phone chat node `16:422`; expanded Work Center node `16:464`.
- Add active-conversation state; idle greeting disappears after first message.
- Implement compact/medium/expanded adaptive layouts and navigation with accessible touch targets.
- Response-only pinch zoom; do not scale the whole app.
- Show provider, exact model ID and routing mode only when runtime metadata exists; no fabricated placeholders.
- Begin source-based Compose implementation independently; do not block on Penpot or PR #7 review. Keep implementation branch isolated from migration and design branches.

### 6. Penpot integration
- Existing read-only plugin test run #14 and bridge diagnostics run #19 are documented as passing.
- Workspace installation and owner connection acceptance remain open.
- Keep access read-only and least-privilege; owner-issued MCP credentials remain in memory and are never committed.
- Continue bridge diagnostics and workspace installation testing separately from Compose work.

### 7. Dropbox artifact verification
- Dropbox root contains `/NOUS`, with Builds, Documentation, Research, Releases and Backups folders.
- Verified listings show Build280 run #1178 APK ZIP at `/NOUS/Builds/APK/NOUS-Build280-Full-Lite-APKs-run1178.zip` (61,926,059 bytes) and diagnostics at `/NOUS/Builds/Diagnostics/NOUS-Build280-diagnostics-run1178.zip` (500,044 bytes).
- Existing Build269–271 artifacts are present.
- The checked Dropbox listings did **not** show Build280 run #1191 or Build281 run #1195 APK/diagnostic/source artifacts. Do not claim they are backed up.
- Next: download exact GitHub artifacts, inspect archive contents and APK metadata, calculate hashes of the actual files, upload to existing matching Dropbox folders, list again, verify path/name/size and compare content hashes, then update the Paper Project Control Center and build history.
- Build280 #1191 and Build281 #1195 GitHub artifacts expire 2027-01-05; prioritize preservation.

## Email notification continuity
The previous project log records Gmail label `NOUS/GitHub Actions/Failed Runs`, with 12 existing failure notifications archived/read and a daily 08:00 America/New_York sorting automation. This is scheduled routing, not a real-time native Gmail filter. Recheck the automation and Gmail label before changing anything. Do not change GitHub notification preferences without owner direction.

## Product and security invariants
- Free Only on by default.
- Paid API usage requires explicit owner authorization.
- Quest-only Pollinations is metered; never spend paid balance automatically.
- Model output never authorizes a tool or action.
- Active owner session, least privilege and exact-scope approval fail closed.
- Bound tool arguments; propagate cancellation; redact credentials and private data.
- Debug APKs are not production-signed.
- CI success is not physical-device acceptance.
- No automatic merges, release publishing, signing-key changes or permission changes.

## First actions for the receiving chat
1. Read this file, `NOUS_MASTER_HANDOFF.md`, `NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md` and `NOUS_PROJECT_MAP.md`.
2. Reconcile PR #7 current head/mergeability and run current-head CI; do not repeat Build178 investigation.
3. Preserve GitHub artifacts #1191 and #1195 before expiry and finish Dropbox verification.
4. Continue all other tracks in parallel, recording branch, commit, run, tests, artifacts, owner gates and timestamp for every milestone.
5. Ask the owner only when a real device action, secret, paid expenditure, permission change, merge or release approval is required.
