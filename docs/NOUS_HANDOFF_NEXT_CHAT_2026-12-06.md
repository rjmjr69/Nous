# CURRENT HANDOFF ADDENDUM — December 6, 2026 — Dropbox recovery

## Dropbox connection diagnosis and recovery
- The original quick Dropbox link is the ChatGPT-connected Dropbox integration, not the GitHub Actions Dropbox developer OAuth flow.
- Historical evidence: successful Build235 workflow #753 (run ID `47297757047`, commit `c13fa599a8fd2fb1053b14999cf3beb2d25ed77e`) has no Dropbox step in its workflow file. The later Build269 workflow has a separate OAuth refresh-token uploader.
- The latter returns `HTTP 400 invalid_grant`; do not send the owner through the developer console for the existing connector.
- The connected Dropbox integration is working. Build269 APK/source/diagnostics artifacts have been uploaded and independently verified in the existing folders. See the Dropbox status report for exact paths and sizes.
- New CI correction branch: `fix/build270-dropbox-connector-backup`. It removes the unrelated GitHub Actions developer-token dependency and documents the post-build connector sync. No merge to main.
- Future backup sequence: successful GitHub Actions artifacts → connected Dropbox upload → fresh folder listing verification → report completion. No secrets in chat.

---

# NOUS Development Handoff — December 6, 2026
**Repository:** https://github.com/rjmjr69/Nous  
**Purpose:** Continue work in a fresh chat with verified build state, GUI direction work, Dropbox diagnosis and strict branch safety.

## Owner operating instructions
- Continue research and development without stalling on one blocked workstream; advance independent safe workstreams in parallel.
- Report meaningful milestones, solutions and verified progress. Do not send filler status updates.
- Keep roadmap, master handoff, build docs, Penpot report, Dropbox report and future handoffs current.
- Owner primarily uses an Android phone and has no computer. Keep any required owner steps phone-friendly.
- Never request or expose API keys, OAuth tokens, passwords, MCP keys or signing secrets in chat or logs.
- Do not merge branches, change `main`, overwrite another branch, or perform production release signing without explicit owner authorization.
- GUI work is currently **pre-design only**. Do not change production Android UI until the owner explicitly approves a direction and implementation.

## Latest verified Build269
- Branch: `feature/build269-penpot-hierarchy-inspection`
- Commit: `f97312349e4ef051413aad9ba58fb35f35994be7`
- Version: `1.10.223`, versionCode `269`
- Workflow #1034, run ID `47581642743`: **completed successfully**.
- Job ID: `145867198075`.
- Full/Lite APK build and unit tests passed; CodeQL completed; Android Lint advisory step completed; source and diagnostics packaging completed.
- Artifacts, expire January 4, 2027:
  - APK bundle: `15958329722` (61,817,297 bytes)
  - Build269 source: `15959141011` (1,904,070 bytes)
  - Diagnostics: `15959610010` (634,468 bytes)
  - Additional source archive: `15958209227` (1,716,521 bytes)
- These are development/debug APKs, not production release-signed builds.
- Workflow URL: https://github.com/rjmjr69/Nous/actions/runs/47581642743

## Build269 Penpot feature
Build269 adds a bounded hierarchy inspection foundation on top of the Build268 read-only Penpot work:
- bounded hierarchy parser and producer;
- typed hierarchy operation;
- owner-gated command integration;
- integration validation and parser validation passed in workflow #1034.
- The feature remains read-only and bounded. No raw model-visible `execute_code`, no arbitrary model-provided JavaScript, no page switching, and no canvas writes.
- Live Penpot tab acceptance and on-device install/acceptance remain owner-gated.

Read:
- `docs/NOUS_BUILD269_PENPOT_HIERARCHY_INSPECTION_DESIGN_2026-12-05.md`
- `docs/NOUS_PENPOT_STATUS_REPORT_2026-12-05.md`
- `docs/NOUS_PENPOT_HOSTED_MCP_CONNECTION_RUNBOOK_2026-12-05.md`

## Dropbox: critical verified issue
Build269 Dropbox archive was **not uploaded**, despite the workflow step appearing green:
- The step uses `continue-on-error: true`, masking its failure from the job conclusion.
- Job log contains `curl: (22) The requested URL returned error: 400`.
- Fresh listings of APK, Source-Archives and Diagnostics folders show no Build269 files.
- The failing request appears immediately after the OAuth refresh-token request, before upload commands; likely OAuth refresh failure, but the exact error is not known because the workflow suppresses the response details.
- GitHub secrets were present (masked), but presence is not proof of validity.
- GitHub artifacts are the verified fallback. Do not report Dropbox success.

Next action: improve workflow diagnostics to capture HTTP status and parse only safe OAuth error/error_description fields; never log raw body, app secrets, refresh token or access token. Surface a precise Dropbox status in the Actions summary. If the returned error is `invalid_grant` or `invalid_client`, owner will need to re-authorize Dropbox and update the relevant GitHub Actions secrets in the GitHub UI. Then rerun and freshly list all three Dropbox folders to verify actual files.

Read `docs/NOUS_DROPBOX_BUILD_ARCHIVE_STATUS_2026-12-06.md`.

## GUI direction — no production coding yet
Owner explicitly wants an original interface created for NOUS, not a generic template or copy of ChatGPT/Gemini. Wants to see examples before code is permanently changed.
Three directions:
1. **Signal Loom** (recommended first exploration): flowing signal/contour visual language, graphite + warm white + restrained cyan/lime/copper; editorial transcript instead of chat bubbles; task mission thread and actual route provenance.
2. **Field Station**: tactile personal workbench, measured grid, warm mineral paper, graphite, muted teal/amber; strongest operational clarity.
3. **Constellation**: capability-map metaphor with orbit arcs and connected nodes; strong modular identity but must not compromise small-screen readability.
Canva concept presentation job was started in the prior chat; if a generated design UI is visible, allow its built-in generation workflow to finish and share the returned view/edit links. Do not poll early or create duplicate designs. The design is concept-only.
Read `docs/NOUS_GUI_CONCEPT_STUDIO_2026-12-06.md`.

Preserve established requirements:
- Empty-state welcome disappears after conversation begins.
- Pinch zoom only in response-reading area.
- Show actual provider, exact model ID, routing mode, selected route and eligible route order.
- Safe copy-diagnostics action.
- Free-first routing; explicit owner approval before any paid provider use.
- Task evidence/provenance and scoped owner approval.
- Lightweight app; accessible touch targets; reduced motion; adaptive phone/tablet/desktop layouts.

## Immediate work plan
1. **Dropbox repair:** update the workflow to report the real OAuth error safely, then validate and fix the correct failure. Do not ask the owner to rotate secrets unless logs prove reauthorization is necessary.
2. **GUI:** finish and share the editable concept board; compare three directions; wait for owner preference before permanent app UI work.
3. **Penpot:** continue source-level research and improve bounded hierarchy acceptance/reporting; keep live-tab/device acceptance owner-gated.
4. **Roadmap/handoffs:** update the universal assistant roadmap and master handoff with Build269 success and Dropbox not uploaded.
5. **Parallel development:** after Dropbox diagnostics and GUI review, identify the next independent feature with strong user value; preserve branch isolation.

## Research / reference notes
- Official Penpot MCP docs: https://help.penpot.dev/mcp/
- Penpot Plugin API docs: https://doc.plugins.penpot.app/
- Android adaptive layout guidance: https://developer.android.com/develop/ui/compose/layouts/adaptive
- Android accessibility guidance: https://developer.android.com/guide/topics/ui/accessibility
- Material 3: https://m3.material.io/

## Exact next-chat opening instruction
“Read this handoff and the referenced Build269, Penpot, Dropbox and GUI concept documents. Continue on isolated branches. First repair Dropbox OAuth diagnostics without exposing secrets; verify Build269 backup files only after listing them in Dropbox. Finish and share the three-direction GUI concept board. Keep all GUI work pre-design until I approve. Continue parallel research and development, update roadmap/handoffs, and report only meaningful milestones.”

## Latest continuation checkpoint
- Dropbox repair branch: `fix/dropbox-oauth-diagnostics`.
- Workflow correction commit: `71248bd87bd4f315cfa0ed31ffd809142a835927`; branch trigger allowlist commit: `793840009e9e3432d5c653e790e305814f328911`.
- Corrected workflow #1035 / run ID `47584118758`: currently in progress. Parser and integration validators have passed; Java/Gradle and Android build steps are underway. Next chat should check this run and inspect the new safe OAuth error output.
- The new workflow captures only safe OAuth error fields and safe Dropbox API error summaries; token response bodies and secrets are never logged. It adds a visible Dropbox status to the Actions summary.
- The Canva editable GUI concept presentation generation was initiated; its generation widget is visible in the preceding chat and should be allowed to complete there. Avoid duplicate design generation calls.

## New owner direction — Living Interface
The owner wants NOUS to feel like a living, futuristic interface that adjusts to the user and situation. Controls may be moved, hidden, or removed from a particular layout, but the owner remains in charge. See the expanded “Living Interface” section in `docs/NOUS_GUI_CONCEPT_STUDIO_2026-12-06.md`.
- Context-aware adaptation should be previewable, reversible and explainable.
- Differentiate move / hide / remove from layout / permanently delete feature.
- Never silently delete, reorder protected controls, or change security/payment/permission settings.
- Owner can pause/reset learning and restore defaults.
- New Canva concept presentation: “NOUS — The Living Interface” is generating in Canva. The existing “NOUS Interface Study” is available at https://www.canva.com/d/MuRWobwxB_wtiIQ .

## Latest milestone — December 6, 2026, evening

### Build269 rerun / workflow #1035
- Run ID `47584118758`, job ID `145875062289`, conclusion **success**.
- Full/Lite debug APK build and unit tests passed; CodeQL and packaging completed.
- APK bundle artifact `15960220155` (61,817,297 bytes), source artifact `15959842516` (1,903,931 bytes), diagnostics `15958979561` (634,032 bytes), source archive `15959542740` (1,716,521 bytes). Expiry January 4, 2027.
- Dropbox step's safe error output confirmed `HTTP 400 invalid_grant: refresh token is invalid or revoked`. Dropbox folder listings remain empty for all three destinations. Owner reauthorization is now required; do not ask for tokens in chat.

### GUI / living interface
- Existing editable presentation located: “NOUS Interface Study” (5 pages), view https://www.canva.com/d/MuRWobwxB_wtiIQ ; edit https://www.canva.com/d/GlBJIR_Gh28_QJq .
- Second presentation “NOUS — The Living Interface” has been started in Canva; the Canva generation widget is displayed in the preceding conversation and should be allowed to finish. Do not create duplicates or poll while its widget is visible.
- Owner direction: futuristic living interface adapting to user/situation, but owner retains control. Controls may be moved, hidden, or removed from a layout. Permanent feature deletion is explicit and impact-aware; adaptation must be previewable, reversible, and explainable. Never silently alter security/payment/permission controls.
- New documents: `docs/NOUS_LIVING_INTERFACE_ADAPTIVE_EXPERIENCE_SPEC_2026-12-06.md` and expanded `docs/NOUS_GUI_CONCEPT_STUDIO_2026-12-06.md`.
- No production UI code has been changed or authorized.

### Dropbox owner action
- Open https://www.dropbox.com/developers/apps and select the same app that owns the existing GitHub secrets.
- Re-authorize with OAuth authorization-code flow using `response_type=code` and `token_access_type=offline`; exchange the one-time code using the matching app key/secret at `https://api.dropbox.com/oauth2/token`.
- Replace only GitHub Actions secret `DROPBOX_REFRESH_TOKEN` with the newly returned refresh token. Never paste app secret, authorization code, access token or refresh token into ChatGPT.
- Official docs: https://docs.dropboxapi.com/dropbox-api/docs/oauth
- After the secret update, trigger the Dropbox repair workflow and verify actual files in all three folders.

## Current verified updates — December 6, 2026
- Dropbox: connected integration is working; Build269 archives uploaded and verified. The old developer-app OAuth failure was a separate path. Permanent rule: `docs/NOUS_DROPBOX_BACKUP_PREVENTION_POLICY_2026-12-06.md`. CI guard added; run #1038 is validating the guard.
- Build270 app feature: `feature/build270-agent-approval-timeout-recovery`, target 1.10.224 / code270. Approval waits are now bounded, count against task time budget, and cannot execute external actions after timeout. Parent cancellation is preserved. Review also found and corrected the state-machine transition needed when a later approval is blocked after earlier verified steps; dedicated regression coverage added.
- CI feature validators passed in run #1039 before the final state-machine hardening. Runs #1040/#1041 are revalidating the final patch; #1041 is the latest.
- Local Gradle could not download Gradle 9.3.1 due restricted network; rely on GitHub Actions build/test results.
- Do not merge to main or release-sign. Dropbox branch and Build270 feature branch remain isolated.

## OpenRouter research update
- Current OpenRouter official tool-calling and agent-loop guidance was compared against NOUS's implementation.
- NOUS is aligned on per-model tool-support gating, waiting for complete streamed tool-call arguments, handling multi-call responses with per-call IDs, bounded loops, and app-owned execution.
- Keep exact provider/model pinning during an active tool transcript. OpenRouter Auto Exacto can reorder provider endpoints for tool requests; NOUS intentionally avoids a mid-transcript provider switch.
- Keep sequential tool execution as the default and retain Free Only/owner approval enforcement.
- Research note: `docs/NOUS_OPENROUTER_TOOL_LOOP_RESEARCH_2026-12-06.md`. Candidate Build271 work is semantic duplicate-call loop detection and more visible route-decision telemetry.

## Latest CI correction status
- The Dropbox guard now detects any Actions secret name containing DROPBOX and self-tests its matcher. The first self-test accidentally matched its own literal sample; that false positive was corrected by assembling the sample from string fragments.
- The corrected guard passed in run #1048 (run ID `47592434761`) and run #1047 (run ID `47592430833`). Run #1048 is now applying the Build270 source patches; the final Full/Lite compile and unit tests are still pending.
- Build270 adds the task-wide-budget-during-approval regression in addition to approval timeout/no-side-effect, parent cancellation, and partial-progress state transition tests.

## Build271 owner-approval prerequisite
- Current chat runtime is intentionally read-only; `NousAgentToolRuntime.executeReadOnlyCall` supplies a null approval requester, so consequential tools fail closed. Do not interpret Build270 timeout support as authorization to enable external writes.
- Before adding a write/destructive/financial tool, implement an owner-facing approval UI showing exact action/target/destination/risk/provenance/cost and confirm/cancel, bound to a one-time grant and active owner session.
- Fix grant/envelope TTL coordination: envelope default is 180 seconds, grant default is 120 seconds, and grant creation rejects a TTL greater than remaining envelope lifetime. A delayed confirmation may fail; clamp grant TTL to remaining envelope lifetime and test delayed approval before enabling consequential tools.
## Build270 final status
Run #1048 passed end-to-end. Full and Lite each passed 478 tests / 87 suites, zero failures/errors/skips; CodeQL passed and Lint completed. Full APK SHA-256 `79e0f03c901f5fcc5f7053f6a2504c121ec10edce3f8b1739d186017c4e322f7`; Lite SHA-256 `a3e395306c84028498940cce38c334045af0d9ed4b221d85c3afaeb2c85cc814`. All four artifacts were verified in Dropbox.

## Build271 active work
Branch `feature/build271-semantic-tool-loop-guard`, target 1.10.225 / code271. Semantic duplicate detection uses canonicalized JSON + SHA-256 fingerprints; no raw argument values are retained. Regression tests cover same-batch duplicates and repeats across tool rounds. Check latest CI run before claiming build success.
## Build272 parallel feature
- Branch `feature/build272-owner-task-inbox`, target 1.10.226 / code272.
- Connects the existing encrypted AgentJobStore and WorkManager wake-only worker to the Tasks screen.
- Queueing only records a request for owner review; it does not execute a model or tool.
- Owner-only queue, cancel/remove and Review in chat controls added.
- Two store lifecycle regression tests added. CI is pending; check latest run before claiming acceptance.
## Build271 final verification
Run #1052 succeeded: Full/Lite 480 tests each, zero failures/errors/skips; CodeQL passed; Lint completed. Four artifacts verified in Dropbox. APK hashes Full `0e4fa57bebf290da809310cc02d9b8e8d03d2cf06571a6f2171ac7b629381e03`; Lite `f26639c27d91a455917580f96e6295b6af89ffefee04f21f2c9f598403584954`.
## Build272 latest CI
Run #1061 passed Build272 patcher and validator; currently in environment setup before Full/Lite compile and tests.
## Integration warning
Main still reports Build241. The Build270 line is diverged from main (GitHub compare: 1,566 ahead / 76 behind). Build271 and Build272 are parallel feature branches, not cumulative. Do not merge directly. After Build272 passes, create a new Build273 integration branch from verified Build272, port Build271's code-only patch/tests, then audit main-only commits and seek owner approval before merge. See `docs/NOUS_BRANCH_INTEGRATION_PLAN_2026-12-06.md`.

