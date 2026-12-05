# NOUS Build268 — Penpot read-only API compatibility hardening

**Date:** December 5, 2026  
**Branch:** `feature/build268-penpot-readonly-inspection`  
**Base:** `feature/build267-penpot-install-readiness`  
**harget:** 1.10.222 / versionCode 268  
**Status:** Implementation and CI wiring committed; Android workflow result pending.

## Executive summary

Build268 corrects three issues in the Build264 typed inspection templates that were not caught by the earlier source validator:

1. hhe layer inventory called `page.findShapes()`, while the current official Penpot MCP helper reference documents `penpotUtils.findShapes(predicate, root?)`. Build268 now uses the documented helper with the active page root.
2. The JavaScript template returned up to 50 shapes while the Kotlin parser allowed only 40. Build268 aligns the producer and parser at 40 and adds an explicit 41-item rejection test.
3. The token inventory assumed an undocumented `library.tokens` structure and attempted to expose token IDs and resolved values. The current official helper reference documents `penpotUtils.tokenOverview()` as a set/type-to-token-name map. Build268 now consumes that documented helper and returns only token name, type and set name—no fabricated IDs or unverified token values.

## Primary research findings

### Current Penpot MCP tool surface

Penpot's current official MCP tool reference lists `high_level_overview`, `penpot_api_info`, `execute_code` and `export_shape` as core tools. Deep design structure reads and canvas mutations both travel through `execute_code`; the distinction must therefore be enforced inside NOUS. The model must never receive raw `execute_code` as a callable capability.

The same reference documents:
- `penpotUtils.findShapes(predicate, root?)` for finding descendants.
- `penpotUtils.shapeStructure(shape, maxDepth?)` for bounded tree summaries.
- `penpotUtils.tokenOverview()` returning a map of set names to token types to token-name arrays.
- A distinct design-tab `sessionId` argument for `execute_code`; this is not the Streamable HTTP transport session header.

Sources:
- https://github.com/penpot/penpot-ai-kit/blob/main/shared/penpot-mcp-tool-reference.md
- https://github.com/penpot/penpot/blob/develop/mcp/packages/server/data/initial_instructions.md
- https://help.penpot.app/mcp/

### Non-active page limitation

Penpot issue #10198 documents that non-active pages can expose empty `page.root.children` and `findShapes(root)` results even when the page contains content. The issue was closed as not planned. Build268 therefore does not switch pages to force inspection: page switching is a workspace action, not a safe read-only side effect. The layer inventory remains explicitly scoped to the already-active page. The file overview may list page metadata, but it must not claim that it has traversed every page's shape tree.

Source: https://github.com/penpot/penpot/issues/10198

## Implementation

- New Build268 policy overlay and JVM regression tests.
- Layer reads use `penpotUtils.findShapes(() => true, page.root)`.
- Shape inventory is capped at 40, matching `MAX_SHAPES` in the response parser.
- Token reads use `penpotUtils.tokenOverview()`, bound set enumeration to 100 and token-name output to 30, and report truncation.
- Token output contains names, types and set names only. No token IDs or resolved values are inferred.
- No page switching, arbitrary JavaScript interpolation, canvas writes, or model-visible `execute_code`.
- Existing owner-mode gate, explicit selected-session binding, before/after owner checks and late-result discard remain unchanged.
- Build268 has an independent patcher and validator; Build264's earlier validator is updated compatibly so the sequential CI pipeline can validate both the legacy baseline and the new corrected overlay.
- CI push trigger and Android workflow include the Build268 branch and validation steps.

## CI and acceptance gates

The Build268 workflow is triggered by commits to this branch. At the time of this report, no Build268 run has completed, so no compilation, unit-test, CodeQL, Lint or APK success is claimed.

Still required:
1. Build268 source patcher and custom validator pass.
2. Full and Lite APK compilation and unit tests pass.
3. CodeQL completes; review alerts separately rather than interpreting completion as zero findings.
4. Android Lint and artifact upload complete.
5. Owner installs the debug build and performs live Penpot tab acceptance.

## Security boundary

- Keep official Penpot endpoint pinned to `https://design.penpot.app/mcp/stream`.
- Only the exact owner-selected, verified design-tab session may be used.
- Raw model-supplied code remains blocked permanently.
- All JavaScript is a fixed, reviewed template selected by a closed operation enum.
- No write operations are added.
- No session auto-selection or cross-tab fallback.
- No key, bearer token, raw session ID, page content or design payload is added to general diagnostics.

## Next work

1. Verify Build268 CI and inspect actual Gradle/test output before changing more code.
2. Once a live Penpot tab is owner-authorized, test overview, active-page layers, token names and library inventory against a small disposable design file.
3. Keep cross-page shape traversal deferred unless Penpot provides a supported non-mutating API.
4. After live acceptance, consider typed shape export as a separate bounded read feature; do not add write operations without a separate preview/approval/rollback design.
