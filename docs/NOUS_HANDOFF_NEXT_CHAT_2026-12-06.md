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

## Dropbox repair branch already started
- Branch: `fix/dropbox-oauth-diagnostics`
- Commit: `71248bd87bd4f315cfa0ed31ffd809142a835927`
- The workflow now captures safe OAuth/upload error diagnostics, avoids printing token bodies, and adds a visible archive status to the Actions summary. Inspect its first CI run and follow the exact safe error code before requesting owner action.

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

## Dropbox root cause confirmed — owner action now required
- Workflow #1035 completed Android build/test successfully but returned `HTTP 400 invalid_grant: refresh token is invalid or revoked` from Dropbox OAuth.
- This proves the stored `DROPBOX_REFRESH_TOKEN` must be reauthorized; this is not a path/size issue.
- Owner must complete a fresh Dropbox OAuth code flow with `token_access_type=offline`, then replace only the GitHub Actions secret `DROPBOX_REFRESH_TOKEN` (keep app key/secret only if same app registration).
- Never send the authorization code, refresh token, app secret or access token in chat. Official guide: https://docs.dropboxapi.com/dropbox-api/docs/oauth
- After update, rerun the workflow and verify actual files in all three Dropbox folders.
