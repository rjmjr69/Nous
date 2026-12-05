# NOUS Development Handoff — December 5, 2026

**Purpose:** Transfer active development context to the next ChatGPT session without losing branch safety, CI status, research findings, or next steps.

## Owner instructions and working rules

- Repository: https://github.com/rjmjr69/Nous
- Continue researching and coding; report meaningful milestones and request owner assistance only when a real owner/device action is necessary.
- Keep roadmap, master handoff, Penpot status report, and feature-specific research docs current as work progresses.
- Advance independent branches in parallel where safe; do not get stuck on one issue.
- Do not merge branches, overwrite parallel work, change `main`, or perform release signing without explicit authorization.
- Owner primarily uses an Android phone and does not have a computer. Keep owner instructions phone-friendly.
- Never ask for MCP keys, signing secrets, API keys, or passwords in chat. Never put secrets into logs/diagnostics.
- NOUS product priorities: universal assistant, modular integrations, reliable free-first routing, owner-controlled permissions, safe task execution, lightweight Android app, and GUI improvements.

## Workstream 1 — Build268 Penpot read-only API hardening

**Branch:** `feature/build268-penpot-readonly-inspection`  
**Build:** 1.10.222 / versionCode 268  
**Relevant source commit:** `3672db157ffb6bc72be6c9a809e3397e53de708d`  
**Latest known branch head at last inspection:** `745247f4ca86b10b6cc6dd0343ebf1e25fc16536`  
**Workflow:** #1017 / run ID `47578701382`  
**URL:** https://github.com/rjmjr69/Nous/actions/runs/47578701382

### CI status at handoff
- Build268 patcher and static validator passed.
- CodeQL initialization passed.
- Android compilation and unit tests completed successfully (the job had moved on to CodeQL and then Android Lint).
- CodeQL analysis completed sufficiently for workflow to proceed to lint; no final workflow conclusion yet.
- **Final result:** workflow #1017 completed successfully. Full/Lite APK build and tests, CodeQL, lint, metadata, and artifact uploads completed.
- Full/Lite debug APK artifact: `15957513986` (`NOUS-v1.10.222-Build268-full-and-lite-debug-APKs-run-1017`, 61,802,539 bytes).
- Diagnostics artifact: `15957409261`.
- Build268 source artifact: `15956849988`.
- Source archive artifact: `15956719349`.
- Artifacts expire January 4, 2027. These are debug APKs, not production-signed release builds.

### Build268 changes and diagnosis
- Replaced undocumented `page.findShapes()` with documented `penpotUtils.findShapes(() => true, page.root)`.
- Aligned producer and parser at 40 shapes.
- Replaced assumed `library.tokens` structure with documented `penpotUtils.tokenOverview()`.
- Token output is limited to name/type/setName; parser rejects extra token fields.
- Fixed a test that previously accepted unsupported token fields. Earlier test run had 1 failure among 465 tests; latest run passed Android tests.
- No page switching, no model-supplied JS, no raw model-visible `execute_code`, no canvas writes.
- Live Penpot tab acceptance and on-device install are still outstanding.

## Workstream 2 — Build269 Penpot hierarchy parser foundation

**Branch:** `feature/build269-penpot-hierarchy-inspection`  
**Target:** 1.10.223 / versionCode 269  
**Latest branch head:** `fdef836f90e24055a087433f59ea27f2c0b5e2f8`  
**Base:** Build268 source commit `3672db157ffb6bc72be6c9a809e3397e53de708d`

### Work completed on Build269
- Created isolated feature branch from Build268 source head.
- Added design/research doc: `docs/NOUS_BUILD269_PENPOT_HIERARCHY_INSPECTION_DESIGN_2026-12-05.md`.
- Added parser foundation: `ci/overlays/build269/PenpotHierarchyTreePolicy.kt`.
- Added JVM regression tests: `ci/overlays/build269/PenpotHierarchyTreePolicyTest.kt`.
- Added patcher: `ci/patch_build269_penpot_hierarchy_inspection.py`.
- Added static validator: `ci/validate_build269_penpot_hierarchy_inspection.py`.
- Added Build269 branch to GitHub Actions push trigger and inserted patcher/validator after Build268 steps and before CodeQL.
- Roadmap, master handoff and Penpot status report were updated earlier with Build269 direction; refresh them with this exact implementation progress and branch head.

### Important accuracy qualification
Build269 is **parser foundation only**, not a finished integrated feature. It does not yet add a new enum operation to `PenpotReadOnlyInspectionPolicy`, the `McpSdkConnectorClient` typed dispatch, skill slash command or built-in connector. The existing four read-only Penpot operations remain unchanged. Do not describe hierarchical inspection as available in the app yet.

### Parser limits
- Response: 48 KiB.
- Global nodes: 60.
- Maximum depth: 4.
- Strict node fields: id/name/type/layout/component/children.
- Duplicate IDs rejected.
- Layout numeric values must be finite and bounded.
- Component metadata restricted to id/name.
- Tests cover nested trees, duplicate IDs, unknown fields, depth, breadth, malformed layout numbers and oversized payloads.

### Research design
Penpot's documented `penpotUtils.shapeStructure(shape, maxDepth)` helper limits recursion depth but maps every child at included levels; depth alone does not cap breadth. Build269 must use a separately bounded app-authored walker and explicit allowlists, not assume the helper's depth argument bounds total work. Proposed output is active-page only, with a global node cap, depth cap and independent serialized-byte cap. Do not read text content, image payloads, comments, plugin data or secrets. Never switch pages. Never expose raw `execute_code` to the model.

Primary sources:
- https://github.com/penpot/penpot/blob/develop/mcp/packages/plugin/src/PenpotUtils.ts
- https://doc.plugins.penpot.app/modules
- https://help.penpot.dev/mcp/
- https://github.com/penpot/penpot-ai-kit/blob/main/shared/penpot-mcp-tool-reference.md
- https://github.com/penpot/penpot/issues/10198 (inactive-page tree limitations)

### Next Build269 steps
1. Review the Kotlin parser and tests for correctness; run static validation and compile/test through CI.
2. Check workflow YAML trigger and step order.
3. Run Build269 workflow and inspect actual logs; fix failures rather than guessing.
4. Add a fixed bounded JavaScript producer using app-authored traversal. Ensure the producer emits precisely the schema accepted by the Kotlin parser and enforces node/depth/byte caps before sending.
5. Integrate the new closed enum operation into the read-only policy and typed client dispatch. Keep raw `execute_code` blocked.
6. Add owner-triggered slash command and built-in read-only connector only after examining the existing skill-engine integration source/overlays and confirming exact anchors.
7. Extend tests and validators to verify no writes, no page switch, no text content, exact selected session, owner gate before/after, and late-result discard.
8. Update docs and run full Full/Lite, unit tests, CodeQL, lint, artifact upload.
9. Only then ask owner for live Penpot acceptance on a disposable design and Android install.

## Other parallel branches / prior findings

- `feature/penpot-bridge-diagnostics`: standalone plugin diagnostics branch; prior workflow #1004 passed plugin tests, TypeScript/Vite build and read-only manifest validator. GitHub Pages deployment remained unavailable because Pages was not configured. Artifact previously recorded as 15955430541.
- `feature/penpot-readonly-plugin`, `research/penpot-hosted-mcp-bridge`, `feature/quality-engineering-roadmap`: separate workstreams inspected previously. Do not assume merged; compare current heads and contents before any integration.
- Earlier audit found approximately 82 branches. Continue branch inventory/compare only when useful; don't merge blindly.
- Build267 is confirmed green: workflow #1012, run ID 47574505552, commit `360323080da38493764a51f7b4ba71ac79cd5adb`, Full/Lite APKs, tests, CodeQL, lint and artifacts all completed. Artifacts expire January 4, 2027. Debug APKs only, not production-signed.

## Documentation that must stay synchronized

On the Build269 branch, maintain:
- `docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md`
- `docs/NOUS_MASTER_HANDOFF.md`
- `docs/NOUS_PENPOT_STATUS_REPORT_2026-12-05.md`
- `docs/NOUS_BUILD269_PENPOT_HIERARCHY_INSPECTION_DESIGN_2026-12-05.md`
- Add a dated handoff file for this transfer.

Update the Build268 report with final workflow conclusion and exact artifact IDs once verified. Do not mark any APK complete based solely on a running workflow or source archive.

## Immediate first actions for the next chat

1. Fetch Build268 workflow #1017 status/jobs/artifacts. At last check, Lint was in progress and APK artifact uploads pending.
2. Fetch latest Build269 branch head and inspect the patcher, validator, parser, tests and workflow diff.
3. Confirm workflow trigger and YAML validity; start/observe Build269 CI once Build268 status is understood.
4. Refresh roadmap/master handoff/Penpot status report with exact new Build269 parser foundation status and latest Build268 results.
5. Continue Build269 integration without touching `main` or unrelated branch work.
6. Report exact completed work and any real owner action needed.

**No owner assistance is required at handoff time.** The owner will be needed later for the live Penpot OAuth/tab connection and on-device acceptance. Do not ask for that prematurely.


## Latest live checkpoint

- Build268 workflow #1017: **success**. Run URL: https://github.com/rjmjr69/Nous/actions/runs/47578701382.
- Build269 branch latest head: `fdef836f90e24055a087433f59ea27f2c0b5e2f8`.
- Build269 workflow #1020 / run ID `47579393045`: pending at the last query. Run URL: https://github.com/rjmjr69/Nous/actions/runs/47579393045.
- Build269 intermediate run #1018 / `47579284253` was superseded; #1019 / `47579382236` was cancelled after another commit. Focus on #1020.
