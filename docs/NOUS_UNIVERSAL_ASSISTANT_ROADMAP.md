# Current verified status — December 6, 2026

**Dropbox correction:** The connected Dropbox integration is working. Build269 archives were uploaded and verified. Earlier entries below that say the folders were empty or owner OAuth reauthorization was required are historical, superseded checkpoints—not current instructions. The permanent prevention rule is `docs/NOUS_DROPBOX_BACKUP_PREVENTION_POLICY_2026-12-06.md`.

**Active app feature:** Build270 / 1.10.224 is in development on `feature/build270-agent-approval-timeout-recovery`; see `docs/NOUS_BUILD270_AGENT_APPROVAL_TIMEOUT.md`.

---

## December 6, 2026 — Dropbox connection recovery and verified Build269 archive

- Investigation compared the successful Build235 workflow run #753 (run ID `47297757047`) with the later Build269 workflow. The Build235 workflow file at commit `c13fa599a8fd2fb1053b14999cf3beb2d25ed77e` contains no Dropbox uploader. The developer-app OAuth uploader was added later in the workflow history; it is a separate integration from the connected Dropbox account used by ChatGPT.
- The original quick-link experience is the connected Dropbox integration. It remains authenticated as the owner's personal Dropbox account; direct folder listing and file uploads work.
- Build269 artifacts have now been uploaded through that existing connector and independently verified in Dropbox:
  - APK bundle: `/NOUS/Builds/APK/NOUS-Build269-APK-artifacts.zip` (61,817,297 bytes)
  - source artifact: `/NOUS/Builds/Source-Archives/NOUS-Build269-source-artifact.zip` (1,903,931 bytes)
  - diagnostics: `/NOUS/Builds/Diagnostics/NOUS-Build269-diagnostics.zip` (634,032 bytes)
  - source archive: `/NOUS/Builds/Source/NOUS-Build269-source-archive.zip` (1,716,521 bytes)
- The later GitHub Actions OAuth refresh path still returns `HTTP 400 invalid_grant`; it is not needed for the restored connected-connector sync. New isolated branch `fix/build270-dropbox-connector-backup` removes that separate credential dependency from CI and documents the post-build connected-Dropbox handoff. GitHub Actions artifacts remain canonical until Dropbox upload verification completes.
- No owner OAuth reauthorization or developer-console changes are required for the working ChatGPT-connected Dropbox path.

---

## December 6, 2026 — Living Interface research and Dropbox diagnosis milestone

- Build269 rerun workflow #1035 / run ID `47584118758` completed successfully. APK artifact `15960220155`, source `15959842516`, diagnostics `15958979561`, archive `15959542740`; expiry Jan 4, 2027.
- Historical note (superseded): the separate developer-app OAuth uploader returned `HTTP 400 invalid_grant`. This did not mean the connected Dropbox integration was broken. Build269 archives were subsequently uploaded and verified through the connected integration. Do not ask the owner to reauthorize this separate app for the connector workflow.
- Owner approved the living-interface direction conceptually: futuristic, context-responsive UI that can move/hide/remove controls from layouts while the owner retains control. Permanent feature deletion and changes to protected controls require explicit owner approval.
- New design-only specification: `docs/NOUS_LIVING_INTERFACE_ADAPTIVE_EXPERIENCE_SPEC_2026-12-06.md`. New Canva follow-up presentation is generating. No production UI code authorized.
- Next: complete Canva presentation review, owner-guided Dropbox reauthorization, then build a disposable Penpot/Figma-like prototype and validate layout states before any production UI implementation.

---

## December 6, 2026 — Living Interface design track (pre-design only)

- Owner direction: NOUS should feel like a living, futuristic interface that adapts to the person and situation. Controls may be moved, hidden, or removed from a layout, but NOUS never takes control away from the owner.
- Design a reversible adaptation system: contextual modes, personal layout profiles, preview/accept, undo/restore defaults, transparent preference learning, pause/reset controls, and immutable protected security/permission/payment controls.
- Separate “move”, “hide”, “remove from this layout”, and “delete feature”; permanent feature deletion must be explicit and impact-aware.
- Use Android window size classes and posture to reflow/reposition while preserving task state; situation modes should be suggested when confidence is low.
- No production UI or personalization code is authorized yet. See the Living Interface section in `docs/NOUS_GUI_CONCEPT_STUDIO_2026-12-06.md`.
- A second Canva presentation, “NOUS — The Living Interface”, is generating to demonstrate compact/medium/expanded layouts, context modes, user-directed customization and trust boundaries.

---

## December 6, 2026 — Dropbox repair continuation

- Isolated repair branch: `fix/dropbox-oauth-diagnostics`.
- Workflow diagnostics correction commit: `71248bd87bd4f315cfa0ed31ffd809142a835927`; branch trigger allowlist commit: `793840009e9e3432d5c653e790e305814f328911`.
- Workflow #1035 / run ID `47584118758` is in progress. Parser and typed integration validators passed; Android build steps were underway at the last check.
- The Dropbox step now captures HTTP status and parses only safe OAuth error/error_description or Dropbox API error_summary fields. It does not log token bodies or secret values, and the Actions summary will expose archive state.
- Next: inspect run #1035; if the separate developer-app OAuth flow returns invalid_grant or invalid_client, classify it as that app's credential/authorization failure; do not infer that the connected Dropbox integration is broken. Verify Dropbox files by fresh folder listings before marking backups current.

---

## December 6, 2026 — latest verified status (Build269)

- Build269 branch `feature/build269-penpot-hierarchy-inspection`, commit `f97312349e4ef051413aad9ba58fb35f35994be7`, target 1.10.223 / versionCode 269.
- Workflow #1034 / run ID `47581642743` completed successfully: bounded Penpot hierarchy parser and typed integration validators passed; Full/Lite APK build, unit tests, CodeQL, Lint advisory step, and artifact packaging completed.
- GitHub artifacts: APK bundle `15958329722`, source `15959141011`, diagnostics `15959610010`; expire January 4, 2027. Debug builds only.
- Historical checkpoint only: Dropbox archive was not yet verified at that time. This was superseded on December 6, 2026 when the existing connected integration uploaded and verified all four Build269 archive files. See the permanent prevention policy. See `docs/NOUS_DROPBOX_BUILD_ARCHIVE_STATUS_2026-12-06.md`.
- GUI work is pre-design only. Three original directions are being compared: Signal Loom (recommended exploration), Field Station, and Constellation. No production UI code is authorized until owner review. See `docs/NOUS_GUI_CONCEPT_STUDIO_2026-12-06.md`.
- Penpot hierarchy inspection is implemented as a bounded read-only operation with owner-gated use. Live Penpot tab acceptance and on-device install remain owner-gated.
- Immediate priorities: Dropbox OAuth diagnostics/repair; finish and share GUI concept board; update master handoff and feature docs; continue independent workstreams without merging or changing `main`.

---

## Build268 — Penpot eead-only API compatibility haedening (active)

- Branch: `feature/build268-penpot-readonly-inspection`, based on Build267. Target 1.10.222 / versionCode 268.
- Research found three concrete gaps in the existing Build264 typed read path: undocumented `page.findShapes()`, a producer/parser shape-limit mismatch (50 vs 40), and token enumeration based on an undocumented `library.tokens` structure.
- Corrected layer traversal to official `penpotUtils.findShapes(predicate, root)`; aligned shape cap at 40; changed token reads to official `penpotUtils.tokenOverview()`, returning only set/type/name metadata.
- Added regression tests for API helper use, bounded shape output, token parsing and no page switching. No writes, raw model code, or automatic session fallback.
- Important Penpot limitation: issue #10198 reports non-active page trees can appear empty; Build268 intentionally inspects only the active page and does not switch pages as a side effect.
- CI branch trigger, patcher and validator are wired. Workflow result pending; do not claim APK/test success until verified.
- Research report: `docs/NOUS_BUILD268_PENPOT_READONLY_API_HARDENING_2026-12-05.md`.
- Next: verify Full/Lite CI, then owner-assisted live acceptance against a disposable Penpot file. Keep other roadmap work independent.

---

## Build267 — Penpot bridge install readiness (active parallel branch)

- Branch `feature/build267-penpot-install-readiness`, target 1.10.221 / code 267.
- Owner-triggered check of the immutable raw GitHub manifest and plugin/icon assets, including CORS.
- Exact host, workspace scope, manifest identity/version, exact read-only permissions, relative asset paths, redirect guard, 64 KiB cap and 8-second timeouts.
- No bearer token, OAuth credential, MCP call or design access. No automatic plugin installation or session selection.
- Gives distinct NOT_PUBLISHED and CORS_BLOCKED outcomes; no Pages setup or PAT is required.
- Build267 patcher and custom validator passed in workflow #1003; Gradle setup is complete and APK/tests are running. Live Penpot acceptance remains owner-gated.
- Report: `docs/NOUS_BUILD267_PENPOT_INSTALL_READINESS_2026-12-05.md`.

---

## Build266 — Penpot connection health (active)

- Target 1.10.220 / versionCode 266 on isolated branch `feature/build266-penpot-connection-health`.
- Add a local, no-network failure classifier for Penpot plugin/server version mismatch, editor API mismatch, no ready tab, browser suspension, WebSocket origin rejection, initialization timeout, replaced session and authentication rejection.
- Surface safe, actionable recovery messages at the actual MCP handshake/session-probe failure points; withhold raw exception text.
- Mark only the affected selected session as reconnect/auth-required/degraded; preserve unrelated session selection.
- Keep OAuth, MCP transport, plugin-tab readiness and owner-selected tab as distinct states. No auto-selection, fallback to another tab, raw model `execute_code`, or write permission.
- Parallel branch `feature/penpot-readonly-plugin` remains isolated; its CI-built plugin requests only read permissions. Live Penpot acceptance remains owner-gated, but hosting does not require GitHub Pages.
- Next: Build268 bounded connection-stage telemetry and independent agent/task reliability work. Continue other roadmap work independently of live Penpot access.
- Research: `docs/NOUS_BUILD266_PENPOT_CONNECTION_HEALTH_2026-12-05.md`.

---

## Build265 Penpot key handoff — December 5, 2026

- New isolated branch: `feature/build265-penpot-key-handoff`, based on verified Build264.
- Adds an owner-confirmed copy action for the existing encrypted Penpot bearer token, so it can be pasted into the standalone NOUS Read-Only Bridge plugin.
- Clipboard item is labeled, marked sensitive on Android 13+, and best-effort cleared after 60 seconds only if the same key is still present. Owner lock/guest mode clears the labeled item immediately.
- Adds a copy-manifest-URL action and explains the standalone plugin flow. The UI explicitly warns against Penpot's official integrated global plugin because its permission set includes write and project/team management/delete access.
- Token is never displayed, logged, or persisted by the clipboard helper. The helper reuses the existing encrypted token store.
- Verified version 1.10.219 / versionCode 265. [Workflow #989](https://github.com/rjmjr69/Nous/actions/runs/47545974702) succeeded; Full/Lite debug APK bundle, source archive and diagnostics uploaded. Artifacts expire January 4, 2027. This verifies CI, not live Penpot or phone acceptance.
- Live Penpot install, WSS, session selection, read-only permission and lock/clipboard acceptance remain owner-assisted gates.

---

## Penpot least-privilege bridge progress — December 5, 2026

The standalone plugin branch `feature/penpot-readonly-plugin` is built from pinned official Penpot source and requests only `user:read`, `content:read`, and `library:read`. The separate `feature/penpot-bridge-diagnostics` branch adds a visible bridge build ID and a copyable safe diagnostics panel. Penpot plugin workflow #19 passed the upstream tests, TypeScript/Vite build, and read-only bundle validator; artifact `15955430541` was uploaded.

The app's current install URL is pinned to raw GitHub: `https://raw.githubusercontent.com/rjmjr69/Nous/b743058ca4bb4d470ac3265687bac614a3337c37/penpot-readonly-plugin/dist/manifest.json`. Penpot's plugin runtime fetches the manifest and code directly, and the Build267 checker validates the CORS response for all three files. GitHub Pages remains an optional alternate host; the failed Pages deployment is no longer a blocker. The bridge key is held in memory only and the plugin enforces SHA-256 hashes for the four fixed Build264 read templates. **Live Penpot installation, WebSocket connection, permission enforcement and NOUS read acceptance remain untested** and require owner action. Keep branches isolated; do not merge or authorize the official integrated global plugin by default.

---

## Build264 verified — December 5, 2026

**Build264 CI success** [Workflow #985](https://github.com/rjmjr69/Nous/actions/runs/47543479196) completed successfully on `feature/build264-penpot-readonly-inspection`.

- Version: **1.10.218**, versionCode **264**.
- Unit tests: **444 Full + 444 Lite**, zero failures, zero errors, zero skipped.
- CodeQL analysis: completed successfully. This is not a claim of zero alerts; review code-scanning findings separately.
- Android Lint: completed successfully; findings remain advisory pending baseline review.
- Full debug APK: **48,856,233 bytes**; SHA-256 `27dffc26bb91c0d1400beb6a951bcef46e2e74ea2408f5c149ce79d2f6eb4787`.
- Lite debug APK: **26,042,351 bytes**; SHA-256 `bc95e2d61574f0d418f4e8b6e5bc7b423bb01dbecd7b1ae63ec6b5c180062f0f`.
- Lite is **22,813,882 bytes smaller** than Full.
- Build263 and Build264 Full/Lite APKs have the same verified development signing certificate SHA-256: `2583b6c750f65d4ff7eedea07c0393cdb7864ebf17623c26dde8424e9c113a33`. Signature continuity is verified for debug updates; these are not release-signed.
- Artifacts: source `15943096699`, diagnostics `15942916903`, APK bundle `15942857079`. GitHub Actions artifacts expire **January 4, 2027**.

**Build264 feature set:** fixed typed Penpot file/page, layer, token and library reads; bounded 64 KiB parsing; explicit owner-selected session; owner-lock and selection rechecks; no raw model-authored `execute_code`; four slash commands (`/penpot-overview`, `/penpot-layers`, `/penpot-tokens`, `/penpot-library`); built-in pinned read-only connectors.

**Still not device-accepted:** no live Penpot tab or phone test has been performed. The official integrated Penpot plugin has broad write/global permissions; the separate least-privilege standalone plugin branch is still being built and tested. Do not authorize the official global plugin as read-only.

---

## Build264 CI completion — December 5, 2026

- Android workflow #985: https://github.com/rjmjr69/Nous/actions/runs/47543479196 — completed successfully.
- Build264 patchers and validators passed, including the four slash-command routes and pinned read-only connector definitions.
- Full/Lite Android APK build and unit-test step passed; CodeQL and Android Lint completed.
- Full/Lite APK bundle artifact `15942857079`, source artifact `15943096699`, diagnostics `15942916903`; all expire January 4, 2027.
- Build264 is CI-verified; it still has no live Penpot tab or phone acceptance.

---

## Penpot least-privilege research update — December 5, 2026

- Penpot source confirms the integrated MCP plugin's permission set is hard-coded in the frontend. Besides read permissions, it includes `content:write`, `library:write`, `comment:write`, `allow:global`, `manage:projects`, `manage:teams`, and `manage:delete`. Sources: https://github.com/penpot/penpot/blob/develop/frontend/src/app/main/data/workspace/mcp.cljs and https://github.com/penpot/penpot/blob/develop/frontend/src/app/plugins/register.cljs
- **Do not authorize the official integrated plugin as least-privilege.** NOUS's internal read-only policy does not remove the hosted plugin's broad grants.
- A safer alternative is being researched on a separate workstream: fork/build the official MCP plugin as a standalone plugin with only `user:read`, `content:read`, and `library:read`, no global scope, no write/manage permissions. The Penpot frontend config and MCP bridge source indicate the hosted WebSocket path is public URI + `mcp/ws`, and the multi-user bridge accepts the user's MCP key as `userToken`. A custom plugin could collect the key in memory and connect to that endpoint. This remains unproven until browser-origin and live tab tests.
- No owner OAuth approval/device test until the least-privilege option is tested or the owner knowingly accepts the broader official grant.

---

## Penpot authorization warning — December 5, 2026

- **Security finding:** the official Penpot MCP plugin manifest requests `content:write`, `library:write`, and `comment:write` in addition to read permissions, plus global scope. Source: https://github.com/penpot/penpot/blob/develop/mcp/packages/plugin/public/manifest.json
- NOUS's four typed operations remain read-only and raw `execute_code` remains blocked as a model tool, but this is an app-level control—not a least-privilege restriction on the official Penpot grant.
- Do not describe the official OAuth authorization as read-only or least-privilege. Before owner approval/device testing, show a clear permission warning and investigate whether the official integrated MCP handshake can run with a custom read-only plugin manifest. This has not been proven; official plugin code relies on Penpot's injected `mcp` object.
- If a custom read-only manifest is not feasible, require informed owner approval for the broader grant. Do not enable design-write operations in NOUS.

---

## Build264 latest update — December 5, 2026

- Added four explicit owner-invoked commands: `/penpot-overview`, `/penpot-layers`, `/penpot-tokens`, and `/penpot-library`. Each maps to a pinned official Penpot MCP endpoint and a fixed typed read operation; no custom connector setup is needed.
- Built-in Penpot connector endpoints are not overridden by persisted custom settings. The commands remain read-only and still require owner mode, Penpot OAuth, a verified tab, and explicit session selection.
- The command-registration patcher and routing tests are now part of the CI pipeline. Current run: [Build264 workflow #985](https://github.com/rjmjr69/Nous/actions/runs/47543479196), commit `2db32f990b08234184fad5345279139440fe1ec0`. It is in progress; do not claim compilation, tests, or APK completion until verified.

---

## December 5, 2026 — Build264 implementation and verification underway

- Build263 workflow #970 passed end-to-end: Full/Lite APK assembly and unit tests, CodeQL, Android Lint, APK metadata checks and artifact uploads. [Run #970](https://github.com/rjmjr69/Nous/actions/runs/47541547618). Full debug APK SHA-256: `5be29d188021e9360941f145eaa7fa56d005e345a65fb00951edfb28e1bc175c`; Lite debug APK SHA-256: `40c7019d5f30b145baf255cd22a274be2b4a200f2281cb0e3565b8c06e3bad06`. Lite saves 22,813,886 bytes. These are debug APKs, not release-signed.
- Build264 is isolated on `feature/build264-penpot-readonly-inspection`, based on the exact verified Build263 head. Target 1.10.218 / versionCode 264.
- Implemented four fixed typed Penpot reads (file/page overview, layer inventory, token inventory, library inventory), strict bounded result parsing, owner-gate and selected-session rechecks before/after each operation, and JVM regression tests. Raw `execute_code` remains model-blocked; only internal fixed templates call it.
- Added Build264 patcher, validator, CI workflow steps and branch push trigger. Updated research, roadmap, master handoff and start-here documentation.
- Payload limits are mobile-oriented: 64 KiB total; 100 pages; 50 shapes; 50 tokens; 50 each of colors/typography/components across up to 8 libraries; 8 applied-token names per shape.
- Latest code CI is workflow #974 on commit `50295618cb82cc02d31af43261e1e1903acd2199`: https://github.com/rjmjr69/Nous/actions/runs/47542987865 . It is in progress. The earlier #971 patcher and validator passed but that run was superseded before build. Do not claim Build264 compilation/tests/APKs until #974 finishes.
- Live Penpot tab connection and physical-device acceptance remain separate owner-assisted gates.

---

## December 5, 2026 — Build263 verification checkpoint; Build264 started

- **Build263 workflow #970:** [run #970](https://github.com/rjmjr69/Nous/actions/runs/47541547618), commit `7a0a25baecf048c9c4ffcaa9e3686c438b13098a`. Source overlays and validators through Build263 passed; Full/Lite APK assembly and unit-test step passed; CodeQL completed. Android Lint was still running at the last check, with APK metadata and artifact uploads pending. Do not call the workflow complete until final status and artifacts are verified.
- **Build264 isolated branch created:** `feature/build264-penpot-readonly-inspection`, based exactly on the Build263 CI head commit above. Target 1.10.218 / versionCode 264, subject to confirmation against the completed Build263 source artifact.
- **Build264 research plan committed:** `docs/NOUS_BUILD264_PENPOT_READ_ONLY_INSPECTION_2026-12-05.md`. Proposed typed operations: file/page overview, bounded flat layer inventory, design-token inventory, library colors/typography/components, and explicitly scoped shape export.
- **Security contract:** only the owner-selected verified session; fixed app-authored read templates; raw `execute_code` stays blocked from the model; no writes; bounded field allowlists and response sizes; fail closed on stale session, missing scope, lock/guest mode or malformed output. Owner lock must cancel pending work where possible and discard late results.
- **Next implementation gate:** inspect the completed Build263 source archive and exact SDK/Kotlin APIs before coding. Add idempotent Build264 patcher/validator and CI steps, then run Full/Lite tests, CodeQL, Lint and APK packaging. Live Penpot connection and phone acceptance remain owner-assisted and separate.
- **Important:** no Build264 Kotlin implementation or APK is claimed yet. Build263 workflow #970 is not yet fully complete at this checkpoint.

---

## December 5, 2026 — Build261 verified; Build262 OAuth and Build263 session selection in progress

- **Build261 CI #928 passed:** [workflow #928](https://github.com/rjmjr69/Nous/actions/runs/47537928310), commit `d297474b6891bcba36f1e965dcf4644f91bcb3f4`. Full and Lite each passed 414 tests with 0 failures, 0 errors and 0 skipped. CodeQL and Android Lint completed; Lint reported 176 advisory warnings / 0 errors and no findings in the new metadata-discovery code.
- **Build261 APK evidence:** Full Debug 48,807,037 bytes, SHA-256 `b4cc1701461ae111e1f49f82b882dd9dab92142f16fbf119c8c79217818441cf`; Lite Debug 25,993,135 bytes, SHA-256 `129c5a805af0963e960f95dd8b315c8e53d04f2009fce9bf3812e30167eddbdd`. Debug only, not release-signed. Source artifact `15940935178`, diagnostics `15940731053`, APK artifact `15940701199`.
- **Build262 branch:** `feature/build262-penpot-oauth-pkce-vault`, target 1.10.216 / versionCode 262. Adds owner-triggered Penpot OAuth, reverse-domain callback, strict state/issuer checks, public-client code exchange, and separate purpose-bound encrypted pending/token envelopes. Workflow #945 is in progress; its patcher and validator passed, with Gradle build/tests still running. No Build262 APK acceptance yet.
- **Build263 branch:** `feature/build263-penpot-session-selection`, target 1.10.217 / versionCode 263. Adds owner-pasted session ID verification, fixed read-only workspace probe, in-memory tab metadata, explicit selection and encrypted-token routing. Workflow #950 is rerunning after a validator-only bug in #949 (the validator inspected a path instead of its text); patcher and source overlay succeeded in #949. Build263 Gradle/CodeQL/Lint/APK acceptance is not yet claimed.
- **Penpot session research:** no public `list_sessions` MCP tool exists. The owner copies the ID from Penpot's MCP menu; NOUS verifies that exact ID and waits for a separate owner tap, even when only one tab exists. See `docs/NOUS_PENPOT_SESSION_DISCOVERY_RESEARCH_2026-12-05.md` on branch `penpot-cimd-v3`.
- **Build260 CI #921 passed:** [workflow #921](https://github.com/rjmjr69/Nous/actions/runs/47531700731), commit `91e4b217e2a2c1dc198bba7239a82ae2ccb2ad6d`. The complete job passed patching, validators, Full/Lite APK assembly, unit tests, CodeQL, Android Lint and artifact uploads.
- **Tests:** 402 Full Debug tests and 402 Lite Debug tests passed, with 0 failures, 0 errors and 0 skipped in each variant. The new Penpot session registry contributed 9 passing tests.
- **Lint:** 176 advisory warnings, 0 errors; no findings were attributed to the new Penpot session-registry files.
- **APK:** Full 48,790,653 bytes, SHA-256 `68c65456a780ff33511f9ac976472e028ef45897369f394a288fbf3fd376cfb8`; Lite 25,993,135 bytes, SHA-256 `daca3e5bc9ee4470f91a468751abedd9297fd0c12d1ca21575a5db761a3001bd`. These are debug APKs, not release-signed builds.
- **Artifacts:** source `15938002454`, diagnostics `15937763119`, Full/Lite APKs `15937099639`; expire January 4, 2027.
- **Build261 isolated branch:** `feature/build261-mcp-oauth-metadata-discovery`; target 1.10.215 / versionCode 261. Adds bounded, unauthenticated OAuth metadata fetch, exact resource/issuer binding, same-origin redirect limits, PKCE S256/public-client capability checks, authorization-code grant validation and CIMD-first registration policy. Legacy DCR now requires explicit opt-in. Live Penpot SaaS challenge and both metadata documents have been verified.
- **Live Penpot OAuth research now verified:** an unauthenticated MCP initialize returned a 401 challenge pointing to `https://design.penpot.app/api/mcp/oauth/resource`; its JSON binds the resource to `https://design.penpot.app/mcp/stream` and advertises issuer `https://design.penpot.app/api/mcp/oauth`. Live AS metadata advertises authorization-code, PKCE S256, public-client `none`, CIMD and RFC9207 response issuer. No user credentials were supplied and no tools were invoked. See the Build261 research note. Build261 CI #928 passed; live owner consent, token exchange and physical-device callback acceptance remain separate gates.
- Details: `docs/NOUS_BUILD261_MCP_OAUTH_METADATA_DISCOVERY_2026-12-05.md`.

---

## December 5, 2026 — Build260 Penpot session inventory and explicit owner selection

- **Build259 verified:** workflow #920 succeeded on commit `8cb7c369ace7c483db74c3daba8ebc6ae9c4ef3c`. Android build/unit tests, CodeQL, Android Lint, Full/Lite debug APK packaging and source/diagnostics uploads completed. This is CI evidence, not live Penpot OAuth or device acceptance.
- **Build260 started on an isolated branch:** `feature/build260-penpot-session-registry`, based on the exact Build259 verified CI head. Target NOUS 1.10.214 / versionCode 260.
- Added bounded in-memory Penpot session inventory, explicit owner selection, distinct degraded/reconnect/auth-required states, bounded display labels and non-evicting capacity. Added JVM regression tests, patcher, validator and Android CI steps.
- **Important safety choice:** although Penpot may auto-select a sole connected session, NOUS requires explicit owner selection even for one session. OAuth approval, MCP initialize and tools/list are not treated as proof that a design file is connected. No session is selected automatically, and stale sessions never trigger cross-session retry.
- No live network discovery, OAuth token exchange, credential persistence, GUI, design write, or Penpot tool execution is part of Build260. Session registry remains in-memory and stores no raw server errors or credentials.
- **Current status:** Build260 CI #921 passed; debug APKs and diagnostics are available as workflow artifacts. Phone-side and live Penpot session acceptance remain separate.
- Official source: https://help.penpot.app/mcp/ (session IDs are tab-specific; multiple tabs connect independently; reload/unload can invalidate a session; owner connects a file via MCP → Connect).

---

## December 5, 2026 — Build259 parser correction and CI rerun

- Build259's first two CI attempts (#913 and #914) stopped at the source validator due to a Python quoting/syntax defect in the validator itself; they did not reach Kotlin compilation. The validator was repaired and its quote-detection expression now matches the actual Kotlin source syntax.
- During manual source review, found and corrected a separate parser cursor defect: after recognizing a comma-separated Bearer parameter, the parser advanced beyond the next parameter name. It now resumes at the parameter name so `resource_metadata` and `scope` are parsed rather than silently skipped. Existing tests cover quoted commas, multiple parameters, mixed Basic/Bearer challenges and unsafe metadata rejection.
- Runs #915–#918 were cancelled as newer commits superseded earlier attempts. **Run #919** is the current CI attempt, triggered from the corrected parser source. Its final result must be checked before claiming Build259 validation, compilation or APK success.
- No live metadata fetch, OAuth browser, token exchange, vault write, Penpot file operation or model tool dispatch is part of Build259. This build remains a tested-policy-primitives stage only.

---

## December 5, 2026 — Build258 verified; Build259 OAuth coordinator primitives underway

- **Build258 verification is complete:** workflow #909 (head `4083db3ffc1ed9b61049eddd1caffa18b11b9887`) succeeded end-to-end. Android Full/Lite APK assembly and unit tests passed; CodeQL completed; Android Lint completed; Full/Lite debug APK and source/diagnostic artifacts were uploaded. This verifies CI compilation/tests, not live Penpot OAuth or physical-device acceptance.
- **Build258 artifacts:** Full/Lite debug APK artifact `NOUS-v1.10.212-Build258-full-and-lite-debug-APKs-run-909`; source archive `NOUS-v1.10.212-Build258-source-run-909`. Artifact expiry reported as 2027-01-04. Workflow: https://github.com/rjmjr69/Nous/actions/runs/47496867084
- **Build259 branch created:** `feature/build259-mcp-oauth-coordinator-foundation`, based exactly on the verified Build258 CI head commit above. It does not include later documentation-only commits from Build258; Build259 docs are being maintained on this branch.
- **Build259 target:** NOUS 1.10.213 / versionCode 259. Added bounded `WWW-Authenticate` parsing for Bearer challenges, quoted parameter handling, duplicate-parameter rejection, safe HTTPS `resource_metadata` validation, RFC9207 authorization-response `iss` validation rules, and issuer-bound pre-registration → CIMD → legacy DCR registration preference. Added unit tests and CI patch/validator steps. These are pure host policy primitives; no network fetch, browser launch, token exchange, credential persistence, or tool authorization is enabled yet.
- **Security detail:** if `resource_metadata` is present but unsafe, Build259 rejects that challenge rather than silently falling back to a root metadata URL. Issuer validation compares every present `iss` exactly and requires it when the selected authorization-server metadata advertises support.
- **Current CI state:** Build259 workflow has been wired into `.github/workflows/build.yml`; no completed Build259 run is confirmed yet. Do not claim Build259 compiles until CI finishes.

### Updated external research
- Penpot 2.20 release notes (Dec 3, 2026) describe remote OAuth sign-in, multi-file agent workflows, and MCP feedback. Official help now explicitly documents: sign-in grants the client the Penpot MCP key; allowing access does not connect a design file; the owner must open a file/tab and choose MCP → Connect. Remote sessions are tab/session-specific and require a session ID; remote `import_image` from local filesystem is unavailable and remote `export_shape` is more limited than local mode. NOUS will keep `execute_code` blocked and will not expose the `userToken` query-string compatibility route.
- The current MCP authorization spec (2026-07-28) requires Protected Resource Metadata for discovery; clients support RFC8414 and OIDC discovery; registration priority is issuer-bound pre-registration, then CIMD when advertised, then DCR only for backwards compatibility. RFC9207 issuer response validation is required before code exchange according to metadata advertisement rules.
- Kotlin MCP SDK 0.16.0 release notes confirm Streamable HTTP is preferred and SSE deprecated. Its client reports a 404 on the GET event stream through `onError`; it does not automatically create a replacement session. NOUS must add explicit stale-session detection/reconnect and avoid assuming Penpot tab/session lifetime is permanent.
- Sources: https://penpot.app/release-notes ; https://help.penpot.app/mcp/ ; https://github.com/modelcontextprotocol/modelcontextprotocol/blob/main/docs/specification/2026-07-28/basic/authorization/index.mdx ; https://github.com/modelcontextprotocol/modelcontextprotocol/blob/main/docs/specification/2026-07-28/basic/authorization/client-registration.mdx ; https://github.com/modelcontextprotocol/kotlin-sdk/releases

### Next gates
1. Run Build259 CI and resolve real Kotlin/Gradle/test failures before proceeding.
2. Build260: bounded metadata fetcher and redirect/issuer validation using existing HTTP stack; no auth headers sent to metadata URLs and no cross-origin credential forwarding.
3. Build261: reuse ProviderAccountLinker/Custom Tabs/PKCE callback and encrypted Keystore/Tink vault for token exchange and lifecycle, gated on owner approval and live provider support.
4. Build262: Penpot session inventory, explicit owner-selected session, stale-session detection and reconnect; read-only allowlist only.
5. Only later, add host-authored typed design write tools with preview, exact file/session scope, one-use owner approval and audit. Never expose `execute_code`.

---

## December 5, 2026 — Build258 CI diagnosis and corrected branch status

- **Latest Build258 CI:** run #904 failed at the Build257 patch-application step, before Build257 validation, Build258 application, Gradle, tests, CodeQL or lint. It did not produce an APK.
- **Root cause confirmed from the job log and source:** both patchers used `Path(__file__).resolve().parent` even though the scripts are stored in `<repo>/ci/`, then appended `ci/overlays/...`. That incorrectly resolved to `<repo>/ci/ci/overlays/...`. The reviewed files do exist at `<repo>/ci/overlays/build257/` and `build258/`.
- **Correction committed:** both patcher root calculations now use `Path(__file__).resolve().parents[1]` on the Build258 branch. The Build257 standalone branch's Build257 patcher received the same correction in a separate commit. No force-push or merge.
- **Next verification gate:** rerun Build258 workflow and confirm Build257 source/test overlays are copied, Build257 validator passes, Build258 patch and validator pass, then Gradle/unit tests, CodeQL, lint and APK artifact upload. Until then Build258 remains unverified.
- **Protocol research correction:** the current MCP 2026-07-28 authorization spec requires clients to use Protected Resource Metadata, support RFC8414 and OIDC discovery, and supports CIMD/pre-registration with DCR retained for backward compatibility. It also requires validating the authorization-response issuer (`iss`, RFC9207) before sending the authorization code to a token endpoint. Build258 currently binds the expected issuer but does **not yet parse/validate callback `iss`**; add that before enabling token exchange. See https://github.com/modelcontextprotocol/modelcontextprotocol/blob/main/docs/specification/2026-07-28/basic/authorization/index.mdx and https://blog.cloudflare.com/mcp-v2/.
- **SDK compatibility:** Kotlin MCP SDK 0.16.0's 2025 protocol generation must not be described as full 2026-07-28 support. Keep the compatibility limitation explicit and test Penpot's legacy path before live use.
- No OAuth credentials collected, no paid inference, no GUI change, no release signing and no merge to main.

---

## December 5, 2026 — Build258 MCP OAuth security foundation

- **Branch:** `feature/build258-mcp-oauth-security-foundation`; target NOUS 1.10.212 / versionCode 258; based on Build257 generic MCP client.
- Adds reusable protected-resource metadata and authorization-server discovery URL construction, RFC8414/OIDC discovery ordering, exact issuer binding, PKCE S256 request generation, OAuth resource indicator binding, strict callback URI/state validation and an in-memory single-use pending authorization store.
- Includes regression tests for discovery ordering, HTTPS/userinfo/query rejection, issuer mismatch, PKCE/resource binding, unsafe redirect URIs, duplicate callback parameters, authorization denial and callback replay.
- No new dependency; no browser launch, network metadata fetch, token exchange, credential persistence, UI or MCP write permission yet. Future integration must reuse existing ProviderAccountLinker and SecureKeyVault/Tink rather than duplicate them.
- Research correction: MCP 2026-07-28 prefers Client ID Metadata Documents (CIMD) over legacy Dynamic Client Registration (DCR); DCR is compatibility-only. Support CIMD first when advertised, DCR only when necessary.
- Penpot hosted MCP OAuth approval does not connect a file automatically. Owner must connect a dashboard/file tab; multiple sessions require explicit selection. Tab suspension/unloading can stale a session.
- **CI status:** not yet verified. Build257 source patch path defect was found and corrected on its branch; run #892 exposed a second test-overlay path mismatch and failed before Gradle. That path was corrected afterward; a fresh CI run is still required. Build258 must be manually dispatched after the branch's staged files are complete.
- No tokens/secrets collected, no paid inference, no production GUI change, no merge to main, no release signing.
- Full research: `docs/NOUS_BUILD258_MCP_OAUTH_RESEARCH_2026-12-05.md`.

## December 5, 2026 — Generic MCP connector upgrade

- Build257 upgrades the existing `NousSkillPackEngine` connector using the official Kotlin MCP SDK. Do not duplicate the transport with a Penpot-only client.
- Stage 1: Context7 read-only resolve/query workflow and Penpot overview-first discovery. Unknown MCP servers remain discovery-only.
- Stage 2: OAuth resource metadata and authorization-server discovery, PKCE callback validation and encrypted token lifecycle, reusing existing `ProviderAccountLinker` patterns.
- Stage 3: Penpot tab/session discovery and explicit owner selection; no silent selection across multiple files.
- Stage 4: host-authored, reversible design operations with typed schemas and exact owner approval. Raw `execute_code` stays blocked.
- Protocol caveat: Kotlin SDK 0.16.0 supports through 2025-11-25; current MCP 2026-07-28 support is not yet provided by that client release. Use Penpot's legacy compatibility path only after live verification.
- Research/implementation detail: `docs/NOUS_MCP_GENERIC_CONNECTOR_RESEARCH_BUILD257_2026-12-05.md`.

---

## December 5, 2026 — Owner privacy and toolchain update

- **Build255:** separate Android security workstream for persistent-memory and conversation encryption, verified migration, owner/guest access gating, corruption preservation and passphrase-protected portable backup. Await CI and device acceptance.
- **Residual privacy work:** credential/provider account hydration still needs review before owner unlock; legacy chat_history is migrated on first unlock. Do not claim full pre-auth data isolation yet.
- **Penpot:** NOUS already has a limited generic MCP connector and approval queue; do not create a second connector or Penpot-only transport. Upgrade the existing client by evaluating the official Kotlin MCP SDK 0.16.0 (supports 2026-07-28 stateless discovery plus legacy handshake and Streamable HTTP); do not hand-roll transport. First prove Ktor/Android compatibility, then add OAuth/PKCE and a Penpot connector profile/skill pack. Keep `execute_code` high-risk and owner-approved. Reuse Penpot native tokens/components and existing tldraw/MagicPath concepts.
- **Free-first:** reuse Android Keystore/Tink, open-source Penpot and existing design integrations. No paid provider, subscription or billable inference is approved.

---

## December 4, 2026 — Security and toolchain update

- **Build254:** isolated OpenSSF Scorecard CI workstream on feature/build254-openssf-scorecard. It adds supply-chain posture measurement, not runtime app features. Await owner-approved default-branch integration before interpreting a score.
- **AI-control priority:** continue enforcing the existing add-on security model, host reference monitor, exact single-use owner approvals, guest isolation, bounded tool execution, provenance and Free Only routing. OWASP 2026 Excessive Agency is a supporting research source, not a reason to add a third-party agent framework.
- **Privacy priority:** inspect actual integrated memory/conversation persistence and owner-lock lifecycle before implementing encryption. Existing Research Workspace and task checkpoint encryption must not be duplicated.
- **Penpot:** hosted OAuth MCP is the preferred route with a compatible client; retain export/import in ChatGPT mobile until a direct connector is available.

---

## December 5, 2026 — Build253 and parallel reliability work

### Verified builds
- **Build248:** NOUS 1.10.202 / code 248, run #859 passed; Full/Lite debug APK artifact present. [Run #859](https://github.com/rjmjr69/Nous/actions/runs/47469571088)
- **Build249:** NOUS 1.10.203 / code 249, run #857 passed; Full/Lite debug APK artifact present. [Run #857](https://github.com/rjmjr69/Nous/actions/runs/47469387941)
- **Build250:** NOUS 1.10.204 / code 250, run #862 passed all workflow steps; Full/Lite debug APK artifact present. [Run #862](https://github.com/rjmjr69/Nous/actions/runs/47469738137)

### Active branches
- **Build251:** `feature/build251-provider-diagnostic-secret-redaction`, target 1.10.205 / code 251, run #863. Patch/validator passed; Gradle build/test stage in progress at last check.
- **Build252:** `feature/build252-openrouter-error-body-parser`, target 1.10.206 / code 252, run #864. Build251 and Build252 patch/validator stages passed; CodeQL setup in progress at last check.
- **Build253:** `feature/build253-agent-job-store-corruption-guard`, target 1.10.207 / code 253. Adds typed fail-closed handling for unreadable encrypted job state; original ciphertext is preserved and the WorkManager wake worker fails safely. Tests cover decryption failure and malformed payload. CI result pending.

### Penpot
Hosted editor: https://design.penpot.app. Export the native `.penpot` file using the dashboard file-card download option or the open workspace main-menu download option, then attach it here. Runbook: [Penpot hosted MCP connection](docs/NOUS_PENPOT_HOSTED_MCP_CONNECTION_RUNBOOK_2026-12-05.md).

Debug APK artifacts are not production-signed releases. Device acceptance remains outstanding. No production GUI changes, merges to main, or automatic paid-provider use are authorized.

---

## December 5, 2026 — parallel builds and current evidence

### Verified
- **Build248:** 1.10.202 / code 248, run #859 passed; Full/Lite debug APK artifact present. OpenRouter account-vs-upstream quota routing tests passed with valid Free Only fixtures. [Run #859](https://github.com/rjmjr69/Nous/actions/runs/47469571088)
- **Build249:** 1.10.203 / code 249, run #857 passed; Full/Lite debug APK artifact present. Partial tool-call stream without terminal completion cannot execute tools. [Run #857](https://github.com/rjmjr69/Nous/actions/runs/47469387941)
- **Build250:** 1.10.204 / code 250, run #862 passed all CI steps including APK/tests, CodeQL, lint, metadata and uploads. Full/Lite debug APK artifact present. [Run #862](https://github.com/rjmjr69/Nous/actions/runs/47469738137)

### Active
- **Build251:** branch `feature/build251-provider-diagnostic-secret-redaction`, target 1.10.205 / code 251, run #863. Build251 patch and validator passed; environment inspection is progressing; Gradle and artifacts are not yet confirmed. It sanitizes provider-controlled error details before route trace persistence.
- **Build252:** branch `feature/build252-openrouter-error-body-parser`, target 1.10.206 / code 252. Adds direct tests for extracting `error.metadata.limit_source` from raw OpenRouter HTTP error bodies and routes production parsing through the established classifier. CI result pending.

These are debug APKs, not production-signed releases. Physical-device acceptance remains outstanding. No merges to main, production GUI changes, or automatic paid provider usage are authorized.

### Penpot
Use https://design.penpot.app. Export a native `.penpot` file from the dashboard file-card download menu or from the open design's main menu download option, then attach it here. See [Penpot Hosted MCP Connection Runbook](docs/NOUS_PENPOT_HOSTED_MCP_CONNECTION_RUNBOOK_2026-12-05.md). No credential/token required for export/import.

---

## December 5, 2026 — Build248–251 parallel development update

### Verified builds and artifacts
- **Build248 — OpenRouter Free Only quota regression:** NOUS 1.10.202 / code 248, run #859 **passed**. Full/Lite debug APK artifact is present. Account-scoped free-tier limits and upstream shared-pool limits are covered with eligible-route fixtures. [Run #859](https://github.com/rjmjr69/Nous/actions/runs/47469571088)
- **Build249 — incomplete tool stream safety:** NOUS 1.10.203 / code 249, run #857 **passed**. Full/Lite debug APK artifact is present. A partial tool-call stream without a terminal event does not execute the proposed tool call. [Run #857](https://github.com/rjmjr69/Nous/actions/runs/47469387941)
- **Build250 — provider response health telemetry:** NOUS 1.10.204 / code 250, run #862 **passed**. Full/Lite debug APK artifact is present. Provider success requires a known observed provider and terminal response; incomplete known-provider streams count as errors; unknown attribution does not alter provider counters. [Run #862](https://github.com/rjmjr69/Nous/actions/runs/47469738137)

These are successful CI debug APK artifacts, not production-signed releases. Device installation and acceptance remain outstanding. Artifacts expire January 4, 2027.

### New workstream
- **Build251 — provider diagnostic secret redaction:** `feature/build251-provider-diagnostic-secret-redaction`, target NOUS 1.10.205 / code 251. Redacts bearer tokens, named API/access/refresh-token values, credential query parameters, common OpenAI/OpenRouter `sk-` keys and Google `AIza` keys before provider error details are persisted in route traces. Adds regression tests and a validator. CI verification pending.

### Penpot
Hosted editor: https://design.penpot.app. Official export steps: from the dashboard use the file-card download option; from an open design use the main-menu download option. Export the native `.penpot` file and attach it to this conversation. See [Penpot hosted MCP runbook](docs/NOUS_PENPOT_HOSTED_MCP_CONNECTION_RUNBOOK_2026-12-05.md). ChatGPT mobile currently has no direct Penpot connector; no token requested or stored.

### Guardrails
No merges into `main`, no production GUI code changes, no release signing, no paid provider use without explicit owner authorization. Free Only, exact owner-session checks, bounded tool execution, cancellation and truthful completion remain hard requirements.

Build251 research report: [Provider diagnostic secret redaction](docs/NOUS_RESEARCH_REPORT_BUILD251_PROVIDER_DIAGNOSTIC_REDACTION_2026-12-05.md).

---

## December 5, 2026 — Build250 provider health telemetry

**Verified baseline:** Build245 / NOUS 1.10.199 / versionCode 245; run #853 passed.

### Active parallel workstreams
- **Build250 — provider response health telemetry:** `feature/build250-provider-response-health-telemetry`, target 1.10.204 / code 250. Gates provider success counters on an actual terminal provider response; incomplete streams count as provider errors. Adds focused unit tests. CI result pending.
- **Build248 — OpenRouter Free Only quota test fixture correction:** `feature/build248-openrouter-account-quota-router-guard`, target 1.10.202 / code 248. Adds endpoint allowlist tags and BYOK-disabled confirmation to test fixtures; no production router change. Corrected run #859 is in progress.
- **Build249 — incomplete tool-loop stream safety:** `feature/build249-tool-loop-incomplete-stream-guard`, target 1.10.203 / code 249, run #857. Patch and validator passed; Gradle Full/Lite build/test stage is in progress.
- **Penpot:** hosted OAuth MCP route documented in separate research branch. Direct ChatGPT mobile connector unavailable; no token requested. Export/import bridge documented.

Do not conflate provider-response success with end-to-end task success. A terminal provider answer can still contain a tool call that NOUS safely rejects; an incomplete stream without a terminal event is a provider response failure. Free Only, explicit paid-use consent, owner-session checks, bounded tools and truthful task completion remain hard boundaries.

Research report: [Build250 provider response health](NOUS_RESEARCH_REPORT_BUILD250_PROVIDER_RESPONSE_HEALTH_2026-12-05.md).

---

# NOUS Universal Assistant Roadmap — Current Owner Direction

**Updated:** December 5, 2026 — Build258 workstream; CI #904 failed before Gradle, patcher root correction committed, rerun required  
**Latest verified integration candidate recorded in this roadmap:** Build242 — `feature/build242-secure-full-lite-local-runtime` (historical baseline; Builds255–258 are isolated feature workstreams and are not yet integrated into a verified candidate)  
**Build:** NOUS 1.10.196 / versionCode 242  
**CI:** run #842 passed Full and Lite validation, build and tests; device acceptance remains pending.  
**Research standard:** `docs/NOUS_RESEARCH_STANDARDS.md` is mandatory for every development and research workstream.  
**Branch policy:** preserve independent feature branches; no merge to `main`, release signing, production publishing or production GUI changes without explicit owner approval.

This current section supersedes older historical status lines below when they conflict. Older entries are retained as the development record, not current status.

## Current verified build matrix

| Build | Focus | Status |
|---:|---|---|
| 236 | Exact-scope permissions and authenticated backup/restore | CI passed |
| 237 | OpenRouter universal endpoint routing and BYOK gate | CI passed |
| 238 | Optional Full/Lite local runtime packaging | CI passed |
| 239 | OpenRouter account quota intelligence | CI passed |
| 240 | Incompatible integration experiment | Superseded; do not use as base |
| 241 | Security/backup + OpenRouter integration | CI passed |
| 242 | Build241 plus separate Full/Lite runtime packaging | CI passed; device acceptance pending |

Build242 Full: 46,176,618 bytes. Build242 Lite: 22,100,186 bytes. Lite excludes `liblitertlm_jni.so`, saving 24,076,432 bytes (52.1%). Both variants passed 68 suites / 342 tests, zero failures/errors/skips. CodeQL passed; advisory Android Lint completed. See `docs/NOUS_BUILD242_STATUS.md` and `docs/NOUS_RESEARCH_REPORT_BUILD242_OPTIONAL_LOCAL_RUNTIME_2026-12-04.md`.

## Owner-approved GUI direction — fluid, adaptive, expressive NOUS

**Design status:** concept exploration and mockups only. Not approved for production implementation. Do not commit GUI implementation code or alter production screens until the owner chooses a direction.

The owner selected a dark visual direction as the preferred foundation: polished charcoal/near-black surfaces, restrained luminous accents, a distinctive NOUS identity, modern typography, generous spacing, and a premium futuristic feel without clutter. The reference concept's large central visual, simple greeting, capability tiles and clear primary chat action are inspiration; do not copy another product's branding or assets.

### Core design principles

1. **Fluid, context-aware layout.** The interface should reflow naturally as the active task changes. Keep chat as the anchor; bring forward only the tools, controls and status relevant to the current activity. On an empty chat, show a considered welcome/home surface. Once conversation begins, remove the welcome treatment and prioritize the conversation.
2. **Owner-led adaptation.** NOUS should learn stable owner preferences over time: frequently used capabilities, preferred layout density, pinned actions, preferred visual themes, accessibility choices and preferred ways of receiving progress updates. Use transparent, locally stored preference signals and owner corrections. Explain why a suggestion is shown.
3. **Mood-aware presentation, not emotional surveillance.** Let the owner explicitly share a current mood or choose a presentation mode (for example calm, focused, energetic, creative or quiet). NOUS may learn which presentation choices the owner accepts or changes. It must not diagnose or silently infer mental/physical health or emotional state from voice, face, typing cadence, message sentiment or biometrics. Mood selections affect presentation and interaction tone only; never tool permissions, Free Only, security policy or approval requirements.
4. **Express real activity.** NOUS should visibly communicate what it is actually doing: listening, understanding the request, planning, searching, reading sources, comparing, drafting, calling a permitted tool, waiting for owner approval, paused, retrying, completed or failed. Each state must be driven by actual runtime/task events, not animation alone. Show the current step, why it is needed, source/tool where appropriate, elapsed time when useful, and what is waiting on the owner.
5. **Expressive but truthful identity.** A subtle NOUS glyph/visual state may convey attentive, working, waiting, uncertain, completed or needs-attention states. Motion is an affordance, not a fake heartbeat or proof of progress. Respect reduced-motion settings. Never imply sentience, feelings or a physiological signal.
6. **Capability discovery without clutter.** Use contextual cards/shortcuts for image generation, voice, documents, multilingual support, research, tasks and other available capabilities. Surface only relevant items, while keeping a persistent, discoverable route to the full capability catalog.
7. **Conversation remains excellent.** Maintain readable ChatGPT-style message layout, a stable composer, attachment access, response-only pinch zoom, and an empty-state greeting that disappears after the first message. Long tips remain until dismissed or acted upon.
8. **Owner control is always visible and reversible.** The owner can accept, preview, edit, defer, pin, hide, freeze adaptation, undo and restore defaults. Keep settings, diagnostics, provider/cost disclosures, failures and approval requests discoverable. Never adapt away essential navigation or controls.
9. **Accessibility is a first-class constraint.** Preserve scalable text, minimum 48dp targets, contrast, TalkBack semantics, system font scaling and reduced-motion preferences. No gesture-only operation.

### Adaptive behavior model

- **Signals:** explicit owner choices and corrections first; stable local interaction patterns only as weak suggestions. Do not upload behavioral telemetry for personalization.
- **Learning:** update a transparent local preference profile with bounded counters/recency. Separate durable preferences from one-time mood/session choices. Do not infer sensitive attributes.
- **Presentation:** choose among owner-approved themes, densities, shortcut arrangements and progress verbosity. Never silently change the owner's selected accessibility settings.
- **Preview:** when a change is material, show a preview and rationale before applying it.
- **Feedback:** accept simple “more like this”, “less like this”, “not now” and reset controls; avoid repetitive prompts.
- **Security separation:** the adaptive layer is presentation-only. It cannot grant capabilities, broaden permissions, approve actions, select paid providers, bypass Free Only or suppress warnings.

### Activity communication contract

Every visible activity indicator must correspond to an actual task/runtime state. Distinguish:
- **Working:** a specific operation is currently executing.
- **Searching/reading:** sources are being retrieved or inspected; show source provenance when available.
- **Planning:** NOUS is preparing a proposed sequence, not yet executing it.
- **Approval required:** execution is paused pending an exact owner decision; show target, action, data/destination and cost where relevant.
- **Waiting/paused:** state what is awaited and whether the owner can intervene.
- **Completed:** report only verified outcomes and show what was actually completed.
- **Failed/uncertain:** say what failed, what is known, what remains undone and safe recovery options.

A pulse or animation may accompany an active operation, but may never be the only activity explanation. No fabricated progress percentages or simulated background work.

### Mockup work queue (no production GUI commits)

Create and compare editable mockup candidates, separate from app source:
- **A — Quiet Core:** dark premium chat home, large but restrained NOUS identity visual, uncluttered greeting, composer and capability tiles.
- **B — Context Appears:** Quiet Core plus task-sensitive shortcuts, expandable capability drawer and adaptive tool surfaces.
- **C — Quiet Signal:** Quiet Core plus truthful activity/progress states, owner-approval panel, paused/retry/completed/error states.
- **D — Adaptive Presence:** fluid layout states for empty chat, active conversation, research, creation, voice, task execution and waiting for approval.
- **E — Owner-Led Mood & Preference:** explicit mood/presentation selector, transparent “why this layout” explanation, preview/undo/freeze/reset controls.

The recommended exploration is a combined direction: **Quiet Core foundation + Context Appears capability discovery + Quiet Signal activity communication + Adaptive Presence layout behavior + Owner-Led Mood & Preference controls.** Keep candidates as mockups until owner review. No app-source commits, no production branch UI changes, and no permanent selection implied by generating a concept.

### GUI acceptance criteria before production implementation

- A new user can start a chat without understanding a dashboard.
- The welcome treatment disappears after conversation starts.
- All core capabilities remain discoverable even when contextual shortcuts adapt.
- The layout reflows across phone and larger windows without losing navigation.
- A visible activity state always maps to a real task event/state.
- Owner can inspect, change, freeze, undo and reset personalization.
- Explicit mood/presentation choices never change security or authorization.
- Accessibility settings remain respected and cannot be silently overridden.
- No telemetry or mood inference is sent to external services for personalization.
- UI changes do not obscure errors, source provenance, paid-use prompts or owner approval.

## Parallel engineering priorities

1. **Build243 — provider and tool execution reliability:** audit the latest OpenRouter endpoint/quota/tool-call line against Build242; preserve exact provider/model diagnostics, free-only gates, bounded tool loops, provenance and owner authorization. Create a new isolated branch from the verified Build242 baseline only after compatibility review.
2. **Agent task execution:** durable jobs, checkpoint recovery, explicit task state and owner review after restart. WorkManager is a wake-up/reconciliation mechanism, not proof of exact execution or permission to resume.
3. **Research workspace/source intelligence:** preserve source provenance, evidence states, encrypted portable backup and safe source inspection. Retrieved text remains untrusted.
4. **Security and authorization:** maintain host-controlled reference monitor, exact action/target/arguments/destination/cost binding, least privilege, short-lived owner approvals and adversarial regression tests.
5. **Full/Lite runtime:** physical install, offline model smoke test, app-data isolation and long-session resource measurements. Test LiteRT-LM upgrades on a separate experiment branch.
6. **GUI mockups:** explore A–E above in editable design tools only; do not modify production app GUI.
7. **Quality and supply chain:** source-aware CodeQL, Android Lint triage, dependency/SBOM checks, patch idempotency, test evidence and artifact hash inspection.

## Physical-device acceptance remains an owner gate

CI success is not device acceptance. Before any release decision, test Full/Lite side-by-side installation, Full offline inference, Lite fail-closed behavior, credential/data isolation, uninstall independence, model load/TTFT/decode throughput, peak PSS, thermal/battery behavior and crash/recovery. Release signing and publishing require separate explicit owner approval.

## Research discipline

Every consequential decision must follow `docs/NOUS_RESEARCH_STANDARDS.md`: standards, official docs, peer-reviewed research, preprints clearly labeled, source/issues/PRs/tests, industry evidence, community/practitioner reports and operational evidence. Seek contradictory evidence. Distinguish verified fact, research result, corroborated observation, anecdotal lead, inference, hypothesis and unknown. Record what was actually read and its limitations. Do not introduce paid services/dependencies without demonstrated need and owner authorization.

---

# NOUS — Current Development Status
**Updated:** December 4, 2026, 18:40 EST  
**Active integration branch:** [Build241 — Secure OpenRouter Unified](https://github.com/rjmjr69/Nous/tree/feature/build241-secure-openrouter-unified)  
**Current CI:** [Run #834](https://github.com/rjmjr69/Nous/actions/runs/47448827503) — in progress.

## Verified parallel build matrix

| Build | Focus | CI | Tests | APK evidence |
|---:|---|---|---:|---|
| 236 | Exact-scope permissions + authenticated backup v4 + transactional restore | #804 passed | 313 / 61 suites | 46,143,474 B |
| 237 | OpenRouter universal endpoint routing + BYOK attestation | #808 passed | 306 / 64 suites | 46,127,090 B |
| 238 | Optional local runtime; Full/Lite variants | #816 passed | 307 Full + 307 Lite | 46,127,466 B Full; 22,051,034 B Lite |
| 239 | OpenRouter account quota intelligence | #827 passed | 316 / 66 suites | 46,143,474 B |
| 240 | Attempted Build239-to-Build236 security port | #829–832 failed at integration gates | No APK/test acceptance | Superseded; not a candidate |
| 241 | Build236 security/backup base + Build237/239 OpenRouter | #834 running | Pending | Pending |

All listed successful test results have zero failures, errors and skips. Builds236–239 are debug builds; CI success does not establish physical-device acceptance or production signing.

### Verified APK SHA-256

- Build236: `60e1b4dcfeba566a03ec8ca0cc045a25a5a38cb5ff073d646819f652d9738a37`
- Build237: `2690d4f5161db95695753cd0ac1d43bb35ae75a26bbe1c4d943207fd081dafad`
- Build238 Full: `4edd9c49862b404709463cfd6b6b4a388b5f90708a519cbe4cdaa31ced7fc098`
- Build238 Lite: `08c0dfa04afdc0f0fae795a3eb4c5ad591f77f7048ea687f4405bb373dcf0771`
- Build239: `8d28a750d5bcfb60ae85e75ccfb29537884c669aec4adfd782915bfc8dc22950`

### Parallel workstream boundaries

- **Build236** remains the secure backup/restore and exact-scope permission foundation.
- **Build237 + Build239** remain the verified OpenRouter routing and quota line.
- **Build238** remains the separate Full/Lite packaging experiment; its Lite variant saves 24,076,432 bytes.
- **Build241** combines the compatible foundations in a new branch. No existing product branch is overwritten or merged.
- **Build240** is retained as an experiment only. Its Build239 base lacked Build231 encrypted ResearchWorkspace restore APIs, so Build236's transaction patch could not be applied safely.

### Next actions

1. Complete Build241 patch chain and inspect CI run #834.
2. Fix only evidence-backed failures; rerun on the same isolated branch.
3. Inspect test XML, APK metadata/hash, source ZIP and CodeQL/Lint outputs.
4. Update README, roadmap, build history and handoff with the actual result.
5. Keep device acceptance, release signing, and merge approval as separate owner gates.

---
## Historical roadmap correction
The earlier Build236 section below predates the Build236 branch creation and verification. Build236 is now a verified independent candidate; Build241 is the current secure OpenRouter integration line. Build238 remains a separate optional local-runtime Full/Lite branch. Do not interpret the historical 'not started' label below as current status.


## Build235 verified milestone — December 4

Build235 run #753 completed full CI: Build227 provenance, Build229 trusted-intent and Build235 capability-planning patchers/validators passed; Android build/unit tests passed (59 suites / 288 tests, zero failures/errors); CodeQL and Android Lint passed. Debug APK 46,110,706 bytes; SHA-256 c70812953ebf26778f282f8f7a1c060279b49a796473cdac4bf02cc96c88de8b. APK/source/diagnostics verified in Dropbox under /NOUS/Builds/. Debug only; not release-signed or device-tested. Legacy test fixtures now explicitly declare FREE; production missing-cost UNKNOWN default remains fail-closed.


## Backup branch divergence — important integration note

Build231 and Build233 are NOT successive builds on the same baseline:
- Build231 (1.10.185 / code 231) includes Build229 trusted-intent/action-provenance work and a portable Research Workspace export inside System Backup v3 (310,000 PBKDF2-HMAC-SHA256 + AES-256-GCM).
- Build233 (1.10.187 / code 233) is based on Build228 and adds the stronger System Backup v4 envelope (authenticated header metadata via GCM AAD, explicit schema/type/KDF/cipher/purpose checks, 20-character new-passphrase minimum, bounded KDF range), extracted portable workspace codec and explicit replacement/migration-failure safeguards. It does NOT include Build229's AgentTrustedIntent / action-provenance files.
- Build235 independently carries Build227 provenance + Build229 trusted intent + capability-aware planning, but not Build233's portable-backup v4 implementation.

Do not call Build233 a superset of Build231 or merge either branch directly. Proposed integration Build236 should start from the Build235/Build229 line and port only the reviewed Build233 v4 backup/portable workspace changes, reconciling SecureKeyVault.kt and ResearchWorkspace.kt explicitly. Preserve Build229's intent/provenance behavior. Then run all backup migration, restore, wrong-passphrase, AAD-tampering, replacement, corrupt-destination and security regression tests. This is the next integration target, not yet implemented.

## Build231 run #716 — FULL CI PASSED

- Workflow run: `47273831950` / run #716.
- Build229 trusted-intent baseline, Build228 encryption and Build231 portability patchers/validators passed.
- Android APK compilation and all unit tests passed: **58 suites / 290 tests, zero failures and zero errors**.
- CodeQL passed.
- Android Lint completed successfully.
- Debug APK: **46,110,706 bytes**.
- APK SHA-256: `8f08d99e90ffb3d1a66038b47e07031ca323412f4077a9305d0c6a4ec8e2879f`.
- APK, patched source and diagnostics are uploaded and verified in Dropbox:
  - `/NOUS/Builds/APK/Build231-debug-APK-run716.zip`
  - `/NOUS/Builds/Source/Build231-patched-source-run716.zip`
  - `/NOUS/Builds/Diagnostics/Build231-diagnostics-run716.zip`
- Debug build only; not release-signed or device-tested. Real two-device restore and Keystore invalidation tests remain required.

---

## 2026-12-04 — Parallel development update: endpoint routing, least privilege, GUI, backup portability

**Verified Build229:** NOUS 1.10.183 / code 229 passed run [#653](https://github.com/rjmjr69/Nous/actions/runs/47269269886): source validation, Kotlin/Android build, unit tests, CodeQL, Android Lint and artifact uploads. Physical-device acceptance remains pending.

**Build226 OpenRouter endpoint routing:** run #656 exposed a duplicate `allModels` overload introduced by a patcher guard that checked only `fun allModels()` instead of any `fun allModels(` signature. The patcher was corrected and the validator now rejects duplicate methods. Run #677 is the current CI attempt after endpoint-tagged test fixture correction; final result pending. Preserve verified endpoint-price allowlists and strict Free Only/paid-authorization separation.

**Build230 least-privilege capability necessity:** run #657 exposed a patcher variable typo (`test` vs declared `tests`) before source compilation. The patcher was corrected; run #660 is active. Continue with exact named scopes, owner-facing rationales, no wildcard/broad scopes, and fail-closed missing grants.

**Build231 portable encrypted Research Workspace backup:** branch `feature/build231-encrypted-workspace-backup-portability`, based on verified Build229 with Build228 encrypted workspace integration. Adds portable workspace JSON inside the passphrase-encrypted backup, excludes device-bound ciphertext/Keystore keys, re-encrypts on destination device and verifies read-back. Local patch/validator/idempotency pass; CI pending. Device/two-phone acceptance remains required.

**Adaptive GUI:** design-only branch `feature/build230-adaptive-expressive-interface-design` plus editable [Figma mockups](https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP/NOUS-GUI-Concept-Studies). Research and design rules: `docs/NOUS_GUI_ADAPTIVE_EXPERIENCE_CONCEPT.md` and `docs/NOUS_RESEARCH_REPORT_ADAPTIVE_GUI_2026-12-04.md`. Direction is minimalist, contextual, habit-aware and expressive but reversible. UI adaptation must not affect tool permissions, owner approval or security controls. Pulse indicates app activity, not a real heartbeat; mood themes only through explicit owner preference, never inferred health/emotion signals.

**Capability manager:** Build206 run #643 passed. Continue moving capability-gap analysis into safe task-intake suggestions, while keeping authorization host-owned. Build227 provenance run #613 and Build228 encryption run #623 passed on independent branches. Integration remains a separate review task.

**Next priorities:** verify Build226, Build230 and Build231 CI; archive successful artifacts; continue backup restore and Keystore device tests; research adaptive interface counter-evidence/usability; expand add-on negative tests; compare and integrate branches only after compatibility review.

## 2026-12-03 — Build215/216 implementation and security expansion

**Verified baseline:** Build214 / NOUS 1.10.168 / versionCode 214 passed run #463 with 48 suites / 194 tests and zero failures/errors/skips. APK SHA-256: `92dea4f805e034cf579d9848aac98bf373a19be44c2a4d80b271555fb97d7b89`. Owner phone acceptance remains pending.

**Build215:** active on `feature/build215-tool-loop-coordinator`, target 1.10.169 / code 215. Corrected CI run [#568](https://github.com/rjmjr69/Nous/actions/runs/47090790226) completed successfully with 213 tests, CodeQL and advisory Android Lint. It extracts a testable OpenRouter read-only tool-loop coordinator, preserves signed/encrypted reasoning transcript data, pins tool transcripts to the exact model, keeps schemas for final synthesis while disabling further tool selection, and enforces bounded calls/results, cancellation, owner/guest/session checks and untrusted-source labeling.

**Build216:** active in parallel on `feature/build216-free-only-security-hardening`, target 1.10.170 / code 216. Original CI run [#569](https://github.com/rjmjr69/Nous/actions/runs/47090811002) passed 213 tests, CodeQL and advisory Android Lint. Follow-up [#578](https://github.com/rjmjr69/Nous/actions/runs/47175232737) adds explicit IPv6 special-purpose exclusions and literal-host pinning; source validation, APK compilation, 216 unit tests, CodeQL, advisory Android Lint and artifact upload all passed. It fails closed when API account billing status is unknown, fixes a secondary Gemini fallback that bypassed Free Only, and pins validated DNS addresses to source-preview connections with per-redirect revalidation.

**Universal-assistant engineering priorities:**
- Complete safe model-to-app-owned read-only tool execution with exact tool allowlisting, owner/guest/session rechecks, bounded outputs, cancellation and visible progress.
- Preserve reasoning and encrypted reasoning details across tool calls; pin transcripts to the exact responding model; retain tool schemas and use `tool_choice=none` for final synthesis after the call budget.
- Keep retrieved content explicitly untrusted and separate source evidence from instructions.
- Enforce Free Only against account-level billing status, not static model names. UNKNOWN must never be routed automatically. Local models and fresh zero-priced OpenRouter models remain eligible.
- Harden source fetching against DNS rebinding, private/reserved destinations, redirect abuse and slow responses.
- Continue notification-handle cleanup, owner-session checks for background notification processing, encrypted owner memory/conversations, and Android SMS permission release review.
- Build a layered quality system: source-aware CodeQL, Android Lint, unit tests, patch idempotency, dependency/SBOM checks and independent review.

**Build217 integration:** branch `feature/build217-integrated-from-build216` is based on Build216's latest IPv6 security work. Run #579 passed all Build214–217 source validators, APK compilation, 222 unit tests, CodeQL, advisory Android Lint and artifact upload. The original Build217 branch remains preserved.
- Add an owner-visible, per-provider billing verification flow bound to a hash of the exact API key, with an expiry/reverification requirement. Only an explicitly owner-verified free account may restore Gemini/Groq eligibility under Free Only; Mistral API and other non-zero-priced models remain blocked unless explicitly authorized as paid. Never infer free entitlement from a model name.
- Bound notification reply handles, remove them when notifications disappear, expire stale handles, and recheck the active owner session immediately before sending.
- Prevent heartbeat/background processing from consuming private notification previews while the owner session is locked unless the owner explicitly enables that behavior.
- Strictly reject malformed or over-limit OpenRouter tool-call batches rather than silently truncating/merging them.
- Continue the owner-data boundary work: load memory/conversations only after authentication and encrypt owner data at rest with Android Keystore-backed authenticated encryption.

**CodeRabbit review limitation:** completed PR #5 review selected 11 changed workflow/patcher/documentation files; it did not inspect the Kotlin source extracted from the ZIP. PR #4's full-review attempt failed after the docs-only PR closed. CodeRabbit's GitHub App permissions are not verified read-only; no Autofix or Contents write is authorized. Independent source review and CI scans continue.

See [NOUS Quality Engineering & Security Roadmap](NOUS_QUALITY_ENGINEERING_ROADMAP.md), [Build215 hardening](NOUS_BUILD215_TOOL_LOOP_HARDENING.md), [Build216 security hardening](NOUS_BUILD216_FREE_ONLY_DNS_HARDENING.md) and [Android Lint triage](NOUS_ANDROID_LINT_TRIAGE.md).
---

## 2026-12-02 — Build210 device feedback and Build211 reliability correction

Build210 was installed on the owner's Android phone. The app upgrade succeeded, but API keys were still not imported by backup restore and PIN entry still required the Unlock button. These are device-confirmed acceptance failures and take priority for correction without pausing the other roadmap tracks.

**Build211 — Backup credential durability (PIN behavior accepted):** save encrypted provider credentials synchronously; decrypt/read back the stored vault immediately; compare the restored nonblank key set after the restore callback; report failure if any credential is absent or changed; add regression tests. PIN behavior is accepted: legacy installs may need one manual submission, then subsequent correct entries auto-unlock. No additional PIN work planned. CI run #448 is pending. The first unlock on an old installation may require one manual verification if no digit-count metadata exists; later unlocks should auto-submit.

**Parallel development continues:** once this reliability patch is validated, resume the planned trusted OpenRouter tool execution and durable agent-job work. Do not treat CI as a substitute for the owner's on-device restore/PIN retest.



## 2026-12-02 — Live verification and Build207 research workspace implementation

### Build205 — verified CI/APK result
- **Version:** NOUS 1.10.159 / versionCode 205.
- **Branch:** `feature/guest-agent-foundation`; commit built: `3dd77f74dd4a9c61a2d18eb1ff7dc8feab1c348c`.
- **Workflow:** [Run #422](https://github.com/rjmjr69/Nous/actions/runs/46962357840) — SUCCESS.
- **Tests:** 38 suites; 158 tests; 0 failures; 0 errors; 0 skipped.
- **APK:** 45,881,418 bytes (43.76 MiB); SHA-256 `8bc54cfd94a964d7f9d530dbb3db7c2aa0568dc2cc6b585b88ad79f8e95b5ac9`.
- **Artifacts:** debug APK ID `15648887369`; patched source ID `15649811417`; diagnostics ID `15648557719`.
- **Signing:** APK v2 certificate fingerprint `2583B6C750F65D4FF7EEDEA07C0393CDB7864EBF17623C26DDE8424E9C113A33`.
- **Scope:** optional screen-lock-only App Lock and keyguard-gated screen-off behavior. The CI patch includes App Lock preference and regression tests.
- **Remaining acceptance:** phone-side restore through Android's document picker, phone lock/unlock with the setting enabled/disabled, app switching and guest expiry.

### Build206 — verified CI/APK result
- **Version:** NOUS 1.10.160 / versionCode 206.
- **Branch:** `feature/build206-capability-manager`; commit built: `6c5e91e13c1b8842f2fd10eac66eda17296368bb`.
- **Workflow:** [Run #423](https://github.com/rjmjr69/Nous/actions/runs/46962457381) — SUCCESS.
- **Tests:** 39 suites; 163 tests; 0 failures; 0 errors; 0 skipped.
- **APK:** 45,897,802 bytes (43.77 MiB); SHA-256 `57ec8499253a7f0237f490cef7d8c9057477e78bf47d5619687fdf6d1a81bee5`.
- **Artifacts:** debug APK ID `15647994438`; patched source ID `15649499035`; diagnostics ID `15650310165`.
- **Signing:** APK v2 certificate fingerprint `2583B6C750F65D4FF7EEDEA07C0393CDB7864EBF17623C26DDE8424E9C113A33`, identical to Build205. This confirms development-signature continuity between those two APKs.
- **Scope limitation:** CapabilityManager is a typed catalog, deterministic gap analyzer and proposal model. It does not install modules, grant permissions, or execute arbitrary tools.
- **Remaining acceptance:** owner/device review of the new capability model and the Build205 App Lock behavior.

### Build207 — Research & Engineering Workspace (implementation in progress)
- **Branch:** `feature/build207-research-workspace`, created from the verified Build206 branch; Build205 and Build206 branches remain unchanged.
- **Target:** NOUS 1.10.161 / versionCode 207.
- Adds an owner-facing Research tab, bounded project/task/source-evidence records, explicit evidence review states, and a prompt handoff into chat.
- Persists project data locally in app-private SharedPreferences and adds that preference file to the existing encrypted System Backup/restore allowlist.
- The workspace warns users not to store passwords, API keys or private tokens; local workspace preferences are not encrypted by this feature.
- The workspace records evidence but does not claim to fetch, validate or independently verify source URLs. It does not execute generated code or activate add-ons.
- Existing `LocalCodeSandbox` was inspected: it supports constrained math, JSON formatting, hashing/encoding and statistics—not arbitrary Kotlin/Python execution. Existing task execution and capability registry remain separate and are not represented as an autonomous research runner.
- Patch script was locally syntax-checked and applied twice to a clean Build206 source snapshot; the second application made no duplicate UI, backup or version edits. This is patcher verification only; Gradle compilation, tests and APK production remain pending CI.


### Build207 scope clarification

Build207 starts the Research & Engineering Workspace with local project/task/evidence organization and a chat handoff. Automated web evidence retrieval, source verification, isolated general-purpose code execution and controlled module promotion remain later work; they must not be inferred from the workspace UI.


### Build207 first CI attempt — run #424 (diagnosis and correction)
- **Run:** [#424](https://github.com/rjmjr69/Nous/actions/runs/46983276163), commit `a1037b4990cc4b843bcf0a9a16042625ad3916ef`.
- **Compilation:** `assembleDebug` succeeded for NOUS 1.10.161 / versionCode 207.
- **APK produced:** 45,946,954 bytes (43.82 MiB); SHA-256 `2ec3e02f31e0b2641b4f57fc3b9d80de1f984dadea94f0abce7d6340ac06d4b1`; artifact ID `15660003698`.
- **Signing:** APK v2 SHA-1 `CF:28:33:3A:F4:82:90:8E:51:61:C6:B9:3B:19:D9:A9:07:9B:2B:C8`; SHA-256 `25:83:B6:C7:50:F6:5D:4F:F7:EE:DE:A0:7C:03:93:CD:B7:86:4E:BF:17:62:3C:26:DD:E8:42:4E:9C:11:3A:33`, matching Build205/206 development signing.
- **Tests:** 170 completed; 169 passed; 1 failed; 0 errors; 0 skipped. The six ResearchWorkspacePolicy tests passed. ResearchWorkspaceStoreTest failed at Robolectric test-class initialization, before its three test methods ran.
- **Exact cause:** Robolectric 4.14.1 supports through API 35, while the app manifest targetSdkVersion is 37: `Package targetSdkVersion=37 > maxSdkVersion=35`. This is a test-runner compatibility problem, not an Android compilation failure or a failing store assertion.
- **Correction:** remove Robolectric from this test and provide a small in-memory implementation of the SharedPreferences interface. This tests the JSON persistence contract without lowering the app target SDK, upgrading a test dependency, or introducing new dependencies.
- **Artifacts:** diagnostics ID `15658629370`; patched source ID `15659783714`; APK ID `15660003698`.
- **Status:** Build207 is not complete. APK exists, but the CI test gate failed. Corrected tests are committed separately and must pass in the next run before the APK is offered for phone installation.


## Parallel Google Workspace integration track

The Build206 source audit found no Gmail or Drive API implementation. The generic HTTPS connector and encrypted token vault are reusable foundations, but Gmail/Drive require dedicated OAuth and typed API adapters. See [Google Workspace Integration Research](NOUS_GOOGLE_INTEGRATION_RESEARCH.md). Build the least-privilege, owner-invoked read-only path first; add sending and Drive mutations only behind separate app-owned confirmations.


### Build207 — CI, test suite and debug APK verified (run #425)
- **Version:** NOUS 1.10.161 / versionCode 207.
- **Branch:** feature/build207-research-workspace.
- **Commit built:** `1debccbbfe3fe7a0f177e87ce5b2b2f09efe59e9`.
- **Workflow:** [Run #425](https://github.com/rjmjr69/Nous/actions/runs/46984617793) — SUCCESS.
- **Build:** Android `assembleDebug` succeeded; unit-test task succeeded.
- **Tests:** 41 suites; 172 tests; 0 failures; 0 errors; 0 skipped.
- **APK:** 45,946,954 bytes (43.82 MiB); SHA-256 `2ec3e02f31e0b2641b4f57fc3b9d80de1f984dadea94f0abce7d6340ac06d4b1`.
- **Artifacts:** debug APK ID `15661314113`; patched source ID `15661915608`; diagnostics ID `15662190447`; original source archive ID `15659814056`.
- **Signing:** APK v2 SHA-1 `CF:28:33:3A:F4:82:90:8E:51:61:C6:B9:3B:19:D9:A9:07:9B:2B:C8`; SHA-256 `25:83:B6:C7:50:F6:5D:4F:F7:EE:DE:A0:7C:03:93:CD:B7:86:4E:BF:17:62:3C:26:DD:E8:42:4E:9C:11:3A:33`. Both match Build205 and Build206, so the development signing identity is continuous.
- **Size comparison:** Build206 was 45,897,802 bytes; Build207 is +49,152 bytes (+48 KiB), with no new runtime dependency.
- **Correction history:** Run #424 had a test-only Robolectric initialization mismatch (API 35 maximum vs targetSdk 37). Run #425 replaced that test runner dependency with an in-memory SharedPreferences fake and passed all 172 tests. The app target SDK was not downgraded.
- **Remaining acceptance:** owner phone install and functional checks for Research navigation, create/save/reopen, source links, chat handoff, guest isolation and encrypted backup/restore. CI success is not phone testing.


### Next active work after Build207

1. Owner phone acceptance of Build207.
2. Build208 Research Source Intelligence: reuse existing WebSearchHelper and DocumentExtractor for evidence discovery/extraction; retain source URLs, retrieval timestamps and provenance; distinguish snippets from independently reviewed evidence.
3. Continue OpenRouter real-device routing/usage acceptance and Gmail/Drive OAuth/API implementation as parallel tracks.
4. Keep agent execution bounded and approval-gated; do not promote arbitrary generated code or self-installed modules.


## 2026-12-02 — Dots capability research and Build208 priorities

OpenAI's December 2 Dots expansion is a useful product benchmark: persistent delegated responsibilities, proactive monitoring, a task activity view, connected-app workflows, multi-channel reachability and subagent delegation. The official announcement lists Plus, Pro and Business plans (with Enterprise availability); Plus rollout is gradual. NOUS must not assume this paid ChatGPT capability is available on the owner's Free plan or make it a dependency.

**NOUS adaptation (free-first and owner-controlled):**
1. Durable job/task records with explicit owner, goal, acceptance criteria, next action, status, timestamps and result references.
2. An activity center showing queued/running/paused/completed/blocked jobs, recent changes, approvals waiting and verified outcomes.
3. Opt-in event-driven monitors with explicit schedules, bounded battery/network use, pause/disable controls and no hidden always-on polling.
4. A connector catalog with scopes, prerequisites, privacy impact, free/paid classification, connection health and last-used time.
5. A persistent approval ledger: exact action, target, scope, expiry, owner decision and post-action verification.
6. Later, bounded specialist subagents that return evidence and proposed actions to the parent task; no independent permission granting or uncontrolled tool execution.
7. Cross-channel notifications only where Android permissions and owner setup explicitly permit them; no cloud service is required for the local job manager.

**Build208 — Research Source Intelligence:** add user-triggered source preview retrieval to saved evidence; capture requested/final URL, retrieval time, excerpt, excerpt hash and retrieval state; bounded response/redirects; reject private/local destinations; preserve legacy records; keep review status separate from retrieval. Reuse existing WebSearchHelper parsing and the existing OkHttp/coroutines dependencies. No new runtime dependency, background polling or paid API.

**Parallel tracks remain active:** OpenRouter route/usage acceptance, Gmail/Drive incremental OAuth and read-only APIs, Android capability discovery, and Build205/206 device acceptance. See `NOUS_CHATGPT_DOTS_RESEARCH.md` and `NOUS_RESEARCH_SOURCE_INTELLIGENCE_DESIGN.md`.


## Existing persistent-work foundation audit — 2026-12-02

Before adding Dots-like background features, Build207 source was audited for existing scheduling and execution infrastructure:

- `androidx.work:work-runtime-ktx:2.12.0` is already included. Do not add another scheduler dependency.
- `NousHeartbeatWorker` already uses WorkManager periodic and one-time work. Scheduled heartbeat is opt-in and defaults off; the interval is clamped to 15–720 minutes. It reads enabled schedule rules and recent notification context, then queues draft actions for owner review. It does **not** autonomously invoke the model or run the AgentTaskExecutor.
- `NousTriggerEngine` persists trigger rules and pending actions as bounded SharedPreferences/JSON. Pending actions are capped at 25 and primarily represent notification replies/connector drafts, not general agent jobs with durable step progress.
- `AgentTaskStateMachine` keeps status/events in memory. `AgentTaskExecutor` validates plans, uses trusted tool registry dispatch, requires app-owned approval for consequential steps and independently verifies results; it has a 5-minute task budget and 30-second per-step default.
- `AgentApprovalGrantManager` grants are process-local, single-use and expire within 2 minutes. They must never be serialized to resume a task. A resumed consequential step must be revalidated and obtain a fresh owner confirmation.
- The app does not currently include Room; avoid adding it until measured transactional/concurrent data requirements justify the dependency. WorkManager itself persists scheduled work in its internal SQLite database.

### Build209 proposal — Persistent Agent Job Center

1. Add a bounded `AgentJobStore` for job metadata, current state, current step, attempt count, timestamps, idempotency key and compact event history. Keep secrets, approval grants and raw private payloads out of the store.
2. Use WorkManager unique one-time work per job. Execute bounded steps and checkpoint after each verified step rather than trying to run an entire long task inside one worker. WorkManager's worker execution limit is finite; it must not be treated as an unlimited cloud computer.
3. On process restart, reload the job, revalidate the plan against the current capability registry and current owner session, and request fresh approval for consequential steps. Never replay a non-idempotent write without a verified idempotency/reconciliation check.
4. Add an Activity Center showing queued/running/paused/blocked/awaiting approval/completed/failed/partial/cancelled, last event, next step, verification and owner decisions. Provide pause/cancel/resume controls.
5. Reuse the existing opt-in heartbeat only for user-configured checks and approval drafts. Keep it disabled by default; do not silently turn on monitoring or send messages.
6. Use WorkManager constraints for network/battery/charging where appropriate, unique work to prevent duplicate scheduling and bounded exponential backoff for transient failures.

Official Android guidance: [persistent background work](https://developer.android.com/develop/background-work/background-tasks/persistent), [defining work and backoff](https://developer.android.com/develop/background-work/background-tasks/persistent/getting-started/define-work), and [managing unique work](https://developer.android.com/develop/background-work/background-tasks/persistent/how-to/manage-work).


## Build208 verification completed — 2026-12-02

Build208 / NOUS 1.10.162 passed run #426: 42 suites / 175 tests, zero failures/errors/skips. APK 45,963,338 bytes (43.83 MiB), SHA-256 `f4af3226a9bfbcd3c70f8704be45e0c4949e461cb52850142215aa1879409801`. The APK v2 certificate matches Build205–207. Device acceptance is pending. See Build History and Master Handoff.

**Next milestone: Build209 Persistent Agent Job Center.** Reuse existing WorkManager 2.12.0 and the opt-in heartbeat rather than adding another scheduler. First add a durable job store and event history; checkpoint bounded steps; revalidate after restart; require fresh owner approval for consequential steps; add pause/cancel/resume and a transparent activity center. Do not turn the existing heartbeat into hidden autonomous execution.


## Build209–211 sequence after the Build208 CI milestone

**Build209 — OpenRouter client tool-calling protocol (in CI):** detect model-specific tool support from the fresh OpenRouter `supported_parameters` catalog; add strict client-defined function schemas; parse non-streaming and streamed `tool_calls`; carry structured calls through router events; cap calls/argument size; force sequential calls; never pass function definitions to non-OpenRouter fallback routes. Tool calls are untrusted proposals and are not executed by this milestone. No OpenRouter hosted/server tools are enabled, avoiding unpriced server-side tool charges and preserving Free Only.

**Build210 — App-owned Agent Runtime:** wire the typed AgentToolRegistry into the chat flow; expose only owner-authorized read-only tools initially (public web search/source fetch and owner-selected local document extraction); validate every argument; treat tool output as untrusted; append proper tool-result messages; enforce owner session and guest isolation; add approval UI before consequential writes; independently verify actions. This follows the audit finding that AgentTaskExecutor and AgentToolRegistry exist but have no app-level runtime instantiation.

**Build211 — Persistent Agent Job Center:** after the execution loop is proven, add durable job/event state, bounded WorkManager checkpointed steps, activity center, pause/cancel/resume, idempotent retry and fresh owner approval after process restart. Reuse WorkManager 2.12.0 and the existing opt-in heartbeat; do not add a second scheduler or hidden monitoring.

The sequence is deliberate: protocol → trusted execution → persistence. Persistent jobs without an operational tool runtime would create a task dashboard that cannot do useful work.

## 2026-12-03 — Build211 verified; Build212 credential hardening underway

**Build211 (NOUS 1.10.165 / 211) CI verified:** run #448 succeeded; 45 suites / 185 tests, zero failures/errors/skips. APK SHA-256: `12091aaae17a6b502c57f93d93dcb6d0e1607c9d1f424d527b33b4cc839946c5`. Owner-side API-key restore acceptance remains pending.

**Build212 (target 1.10.166 / 212):** extends the restore reliability work to linked-account tokens, uses synchronous encrypted persistence and read-back checks, and adds actual encrypted-backup credential round-trip and wrong-passphrase tests. Run #449 is in progress. PIN behavior remains accepted; no further PIN work is planned.

After credential restore is confirmed on-device, return to the planned OpenRouter tool execution integration and durable Agent Job Center. Do not let the backup work block safe parallel documentation/research, but do not claim credential restore is fixed until the phone test passes.

## 2026-12-03 — Build212 CI verified; return to trusted execution roadmap

**Build212 (NOUS 1.10.166 / code 212) passed** GitHub Actions run #451: 46 suites / 187 tests, zero failures/errors/skips. APK SHA-256: `821c832d18d4526df8f23b5fa002089b7c57c4a3bb51da7125a72127bedff51a`. It adds durable encrypted linked-account persistence/read-back, linked-account restore verification, and real encrypted-backup credential round-trip/wrong-passphrase tests.

**Remaining owner acceptance:** install Build212 and test restoring a copy of a backup containing API keys and linked accounts. Keep the original backup and credentials untouched. Do not claim the phone-side issue is fixed until that test succeeds.

**Next engineering milestone:** Build213 owner-session binding and trusted read-only tool runtime foundations, followed by a bounded OpenRouter transcript/tool loop. The source audit is in NOUS_OPENROUTER_RUNTIME_WIRING_AUDIT.md. Consequential actions remain approval-gated; guest sessions cannot invoke tools; paid routes remain owner-authorized only.

## 2026-12-03 — Build213 trusted tool runtime foundations in progress

Build213 target NOUS 1.10.167 / code 213 adds opaque owner-session IDs, strict JSON schema generation from app-owned AgentToolSpec, and an app-owned NousAgentToolRuntime composition root. It registers only bounded read-only public search and safe source preview handlers, with guest-session and owner-session checks. CI run #455 is in progress.

This is not yet the completed OpenRouter chat tool loop: MainActivity does not yet pass tool definitions or consume returned tool calls. Build214 is planned to add transcript roles, bounded execution rounds, structured tool results, progress/cancellation and provider metadata gating. Consequential writes remain unavailable until a separate exact-action approval UI exists.

## Build214 design locked — bounded OpenRouter chat tool execution

The detailed design is recorded in `docs/NOUS_BUILD214_OPENROUTER_CHAT_TOOL_LOOP.md`. The implementation will complete the missing assistant tool-call/tool-result transcript protocol and connect only app-owned read-only handlers through the existing plan validator and executor. It will enforce owner-session/guest rechecks, capability metadata, 2 tool rounds / 4 calls per turn, output bounds, cancellation and visible progress. No external write tools or hosted OpenRouter tools are included. Build213 CI must pass before coding this stage.

## 2026-12-03 — Build213 CI verified

Build213 / NOUS 1.10.167 passed run #457 (47 suites / 190 tests, zero failures/errors/skips). APK SHA-256: `fa1461585ea654f416f0b5d9c47c3d7ff1c70661d7f6f1226863e4b2cba0ccc8`. The app-owned runtime and owner-session/guest gates are now CI-verified. Next is Build214: end-to-end OpenRouter transcript/tool-result loop with bounded read-only execution, as detailed in `docs/NOUS_BUILD214_OPENROUTER_CHAT_TOOL_LOOP.md`.


## Quality engineering and security program — 2026-12-03

The independent quality and security program is now a first-class cross-cutting roadmap item. See [NOUS Quality Engineering & Security Roadmap](NOUS_QUALITY_ENGINEERING_ROADMAP.md) for the detailed rollout and acceptance criteria.

**Planned layers:** existing Gradle/Kotlin/unit-test CI and Android Lint; CodeRabbit PR review; GitHub CodeQL on the actual extracted Kotlin/Java source; Gradle dependency vulnerability alerts and SBOM generation; one selected independent code-quality analyzer (SonarQube or Qodana); and optional Snyk evaluation only if free-tier, privacy and data-sharing terms are acceptable.

**NOUS-specific security gates:** explicit owner consent for paid APIs; no credential or session-token leakage; trusted app-owned tool handlers only; immediate owner/guest/session rechecks; exact-action approval for consequential operations; safe provider failover; memory/backup privacy; and transparent actual provider/model metadata.

**Implementation order:** stabilize Build214 first; add low-cost native checks and patch-script idempotency validation; then CodeQL and dependency scanning after the ZIP-based source pipeline is made analyzable; finally evaluate one external quality analyzer without duplicating tools or creating recurring costs.

No paid service, new subscription, data upload, secret, paid API usage or repository visibility change is authorized by this roadmap.

## 2026-12-03 — Build214 CI verified; next parallel tracks

**Build214 / NOUS 1.10.168 / versionCode 214** passed GitHub Actions run #463. The build and unit tests succeeded: 48 suites / 194 tests, zero failures/errors/skips. APK SHA-256: `92dea4f805e034cf579d9848aac98bf373a19be44c2a4d80b271555fb97d7b89`. The APK signer certificate matches the Build205–213 development signing identity. Physical-device acceptance is still required.

**Next engineering work while owner phone testing is pending:**
- Add a generated Kotlin source sanity check and clean-archive patch idempotency gate.
- Add Android Lint in advisory mode and triage baseline warnings.
- Prepare CodeQL and dependency/SBOM scanning only after CI exposes the actual extracted Kotlin/Java/Gradle source.
- Continue durable Agent Job Center using the existing WorkManager foundation, bounded state, pause/cancel/resume and fresh approval after restart.
- Compare SonarQube and Qodana before selecting one optional analyzer. Snyk remains optional and only after free-tier/privacy review.

The quality/security roadmap is linked at [NOUS_QUALITY_ENGINEERING_ROADMAP.md](NOUS_QUALITY_ENGINEERING_ROADMAP.md). No paid subscription, external data upload or paid API use is authorized by these plans.

**IPv6 source-preview update:** Explicit regression tests reject IANA 2001:2::/48, 2001:20::/28 and 2620:4f:8000::/48, while confirming a public IPv6 literal is normalized and pinned. See [IANA IPv6 Special-Purpose Registry](https://www.iana.org/assignments/iana-ipv6-special-registry).

**Build218 — strict OpenRouter tool-call batches:** branch `feature/build218-strict-openrouter-tool-batches`, target 1.10.172 / code 218. Run #581 passed Build214–218 source validation and idempotency. CodeQL initialization succeeded; APK build and tests are pending. The parser rejects malformed, over-limit, duplicated and non-contiguous tool-call batches without partial execution.


## 2026-12-04 — Build223 Agent Task Center

Build223 (target NOUS 1.10.177 / versionCode 223) extends the encrypted checkpoint-based Tasks destination into an owner-only recent task history. It shows task status, progress summary, verified-step count and last-updated time. On entry, the existing process recovery guard converts stale active/approval-waiting records into interrupted review-only records before history is displayed. No task is replayed or resumed.

History removal is restricted to terminal or interrupted records; active task states cannot be removed through this UI. Guest sessions remain excluded by the existing owner-task access check. The existing encrypted metadata schema and seven-day expiry remain unchanged. The Build223 CI run is the acceptance gate for compilation and regression tests; device acceptance for Keystore persistence and owner/guest isolation remains separate.

## 2026-12-04 — Build223 verified; Build224 durable jobs started

**Build223 / NOUS 1.10.177 / versionCode 223** passed GitHub Actions [run #594](https://github.com/rjmjr69/Nous/actions/runs/47247342032) on branch `feature/build223-agent-task-orchestration`, head `b1618fd375d8eb8cff8b4805959ac00f2bab827a`. The workflow's source validation, Build221–223 patch sequence, Kotlin compilation, unit tests, CodeQL step, advisory Android Lint and APK upload completed successfully. Diagnostics show **54 suites / 258 tests / 0 failures / 0 errors / 0 skipped**. APK SHA-256: `196e47a8fac2170529d7212222f2469ec528d516fc32d9ba7856df80cb5901a9`; size 46,061,554 bytes (43.93 MiB). This is a debug APK; phone acceptance is still pending.

**Build223 artifact archival completed in Dropbox:**
- `/NOUS/Builds/APK/Build223-debug-APK-run594.zip`
- `/NOUS/Builds/Source-Archives/Build223-patched-source-run594.zip`
- `/NOUS/Builds/Diagnostics/Build223-diagnostics-run594.zip`

**Build224 — Durable Agent Job Foundation** started on a separate branch, `feature/build224-durable-agent-jobs`, based on the verified Build223 head. Design/research document: [NOUS_BUILD224_AGENT_JOB_DESIGN.md](NOUS_BUILD224_AGENT_JOB_DESIGN.md). It formalizes a bounded encrypted job store, lifecycle/event history, unique WorkManager scheduling, owner-session rechecks, restart review, and idempotency-aware retry. Existing WorkManager 2.12.0 and Tink 1.24.0 are to be reused; no new runtime dependency or paid service is planned.

**Research informing Build224:**
- UC Berkeley / USENIX OSDI 2023 ExoFlow separates execution from recovery and shows why exactly-once semantics require task semantics and careful treatment of external effects: https://www.usenix.org/system/files/osdi23-zhuang.pdf
- NIST AI 600-1 (2024) grounds lifecycle governance, monitoring, transparency and human oversight: https://doi.org/10.6028/NIST.AI.600-1
- NIST SP 1800-10 applies allowlisting, integrity checks, change control, authentication and authorization to manufacturing ICS: https://doi.org/10.6028/NIST.SP.1800-10
- NIST human-in-the-loop smart-manufacturing architecture reinforces explicit collaboration between operators, software and cyber-physical systems: https://www.nist.gov/publications/conceptual-architecture-digital-twins-human-loop-based-smart-manufacturing
- Android WorkManager supports unique persistent work, constraints and bounded exponential backoff; it is a scheduler, not an unlimited execution environment: https://developer.android.com/develop/background-work/background-tasks/persistent

**Parallel development rule:** do not collapse all work into Build224. Keep and audit the capability manager, research workspace/source intelligence, OpenRouter tool protocol/runtime, backup/restore and quality-engineering branches independently. Prioritize feature delivery while security hardening continues as a separate workstream.

## 2026-12-04 — Build224 durable Agent Job Foundation implementation underway

Branch `feature/build224-durable-agent-jobs`, target NOUS 1.10.178 / versionCode 224, is based on verified Build223 head `b1618fd375d8eb8cff8b4805959ac00f2bab827a`. The design and research record is in [NOUS_BUILD224_AGENT_JOB_DESIGN.md](NOUS_BUILD224_AGENT_JOB_DESIGN.md); implementation status is in [NOUS_BUILD224_STATUS.md](NOUS_BUILD224_STATUS.md).

The initial source patch adds an encrypted Tink/Android Keystore job metadata store with a separate AEAD purpose, bounded job/event retention, explicit lifecycle transitions, bounded attempts, terminal-only deletion and restart-to-review recovery. It adds a unique WorkManager wake-up worker using `ExistingWorkPolicy.KEEP`; the worker only marks a job ready for foreground owner review or waiting for an owner session. It never executes a model plan. The existing WorkManager 2.12.0 and Tink 1.24.0 dependencies are reused.

The patcher, validator and CI workflow integration are committed. GitHub Actions [run #595](https://github.com/rjmjr69/Nous/actions/runs/47251795402) is the first Build224 compile/test gate and was in progress at the time of this update. Do not claim Build224 verified until the run completes and APK/test evidence is inspected.

### Parallel branch review directive

Build224 is not a replacement for the other tracks. Continue separate status and merge-readiness checks for:
- `feature/build206-capability-manager` — capability discovery and gap analysis.
- `feature/build207-research-workspace` and `feature/build208-research-source-intelligence` — saved research, provenance and source retrieval.
- `feature/build209-openrouter-tool-calling`, `feature/build214-openrouter-chat-tool-loop`, and later tool-loop hardening branches — provider protocol and safe tool execution.
- `feature/build210-backup-restore-reliability` through `feature/build212-credential-restore-roundtrip` — restore reliability.
- `feature/quality-engineering-roadmap` — independent review, supply-chain and CI improvements.

Keep security hardening separate from feature delivery. Preserve all existing branches; do not force-push or merge unreviewed work.

The current branch and open-PR inventory is maintained in [NOUS_PARALLEL_BRANCH_AUDIT.md](NOUS_PARALLEL_BRANCH_AUDIT.md). Historical CI success is not a merge approval; all feature branches and open PRs are preserved pending explicit reconciliation.

## Universal Assistant direction and add-on security handoff

The product charter is now recorded in [NOUS_MASTER_HANDOFF.md](NOUS_DEVELOPMENT_HANDOFF.md): **think big in a small package**. NOUS should grow into a modular universal personal assistant that can research, reason, plan, create safe add-ons/workflows, orchestrate tasks and use local/device/service capabilities—while remaining free-first, local-first, efficient and owner-controlled.

A critical security concern is now documented in [NOUS_ADDON_SECURITY_MODEL.md](NOUS_ADDON_SECURITY_MODEL.md): an AI must never be able to create an extension that acts as owner, approves its own work or changes host authorization policy. The host must be the non-bypassable reference monitor. Add-ons are untrusted, least-privilege proposals; approval comes only from a trusted owner-controlled UI and is exact-action, short-lived and single-use. The model includes explicit abuse-case tests.

Build224 run #597 succeeded: 268 tests passed, CodeQL and Android Lint completed, and the 1.10.178 / versionCode 224 debug APK was produced. Its SHA-256 and artifact references are recorded in `NOUS_BUILD224_STATUS.md`. Phone acceptance remains pending.



## 2026-12-04 — Build224 verified, Build225 reliability fix, OpenRouter endpoint routing next

**Build224:** CI run #597 is verified (268 tests, zero failures/errors/skips; CodeQL and Android Lint completed). The tested source head is `9d8fa21882b1c108d31f38c358adc556c46a6c14`; the exact APK hash and artifact links are in [NOUS_BUILD224_STATUS.md](NOUS_BUILD224_STATUS.md). Device acceptance remains a separate gate.

**Build225:** active on `feature/build225-agent-job-store-integrity`, target 1.10.179 / versionCode 225. The test-first run #598 exposed silent eviction of an existing queued job when the 20-job store reached capacity. The fix rejects overflow without mutating existing records; Build225 run #601 is fully CI-verified: 268 tests passed, CodeQL and Android Lint completed (159 advisory warnings), and the 1.10.179 / versionCode 225 debug APK was archived to Dropbox. Its SHA-256 and artifact provenance are recorded in [NOUS_BUILD225_STATUS.md](NOUS_BUILD225_STATUS.md). Phone acceptance remains pending.

**Research-driven next build — Build226 OpenRouter endpoint-aware routing:** the existing model catalog, tool-call parser/coordinator, usage ledger and actual-provider diagnostics are already present. The gap is that Free Only currently classifies model-level pricing while the request sends no provider-level allowlist or price ceiling. Build226 should inspect per-model endpoint records, use the authenticated /models/user catalog when a key exists, admit only verified zero-priced endpoint tags under Free Only, set provider.max_price to zero, disable provider fallbacks and fail closed when endpoint pricing is unknown. The full research is in [NOUS_AGENT_RESEARCH_FINDINGS_DEC2026.md](NOUS_AGENT_RESEARCH_FINDINGS_DEC2026.md).

The separate research-workspace encryption and capability-aware task-intake workstreams remain on their existing branches. Do not let the OpenRouter or security track block their independent progress.


## 2026-12-04 — Build225 verified; Build226 starts OpenRouter endpoint enforcement

**Build225:** [Run #601](https://github.com/rjmjr69/Nous/actions/runs/47258026844) completed successfully. NOUS 1.10.179 / versionCode 225; 268 tests passed with zero failures/errors/skips; CodeQL and Android Lint completed. APK SHA-256: `07057e2fc198cc874404ca07919d8b133bdc8177207ae785aaa35d5426df64e3`. APK, patched source and diagnostics are archived in Dropbox under the Build225 run601 paths documented in [NOUS_BUILD225_STATUS.md](NOUS_BUILD225_STATUS.md). Device acceptance remains pending.

**Build226:** begin from the verified Build225 line. Scope: OpenRouter endpoint-aware model catalog, key-specific `/models/user` discovery, per-model endpoint pricing/capability metadata, strict provider-level Free Only allowlists, zero price ceilings and no paid fallback. Unknown or incomplete endpoint pricing must be ineligible. Preserve existing tool-loop coordination, usage ledger and actual-provider/model diagnostics.

Keep research-workspace encryption and capability-aware task intake as independent workstreams; do not serialize all feature development behind the OpenRouter work.

## Build227 — Action Provenance and Authorization Envelope

**Status:** Implemented in source patch; local targeted regression tests pass; full CI pending.

The first runtime slice of the research-driven Action Provenance and Authorization Envelope is on feature/build227-action-provenance-envelope. It binds each consequential tool action to the original task intent, exact normalized arguments, target, destination, data provenance, estimated cost and paid-use authorization. Verified tool outputs are tagged by host handlers and recorded in an in-memory task-scoped ledger; unverified results are not recorded, and the ledger is cleared in finally.

The approval grant remains owner-session-bound, short-lived and single-use. The action binding changes if intent, target, destination, arguments, provenance or cost changes. External writes, destructive actions and financial actions require owner approval; financial actions fail closed without paid-use authorization. Consequential tool specifications must declare the target and external destination.

31 targeted local tests passed; the patch was SHA-256 pinned, zero-fuzz applied, checked for idempotency and passed a static validator. GitHub Actions run #613 passed full Android compilation/unit tests, CodeQL, Android Lint and APK generation. APK SHA-256: `b224f30315f1397443972ea538def0e583b2d3390876b1bae578b1f536a644cb`. Device acceptance and Dropbox archival remain pending. The current runtime has no new external-write integration or approval screen; provenance covers selected tool outputs, not every Android data surface. See docs/NOUS_BUILD227_ACTION_PROVENANCE_DESIGN.md for limits and next steps.

Every branch and chat must follow docs/NOUS_RESEARCH_STANDARDS.md; preserve relevant individual/community findings and actively seek contradictory evidence.


## Persistent research standard and December 4 findings

Every future chat must read the canonical project-wide research standard: https://github.com/rjmjr69/Nous/blob/main/docs/NOUS_RESEARCH_STANDARDS.md. New primary research on mobile agent permission over-granting, accessibility-layer injection, screen-perception attacks, ADB shell injection and trajectory verification is documented at https://github.com/rjmjr69/Nous/blob/main/docs/NOUS_RESEARCH_REPORT_AGENT_SECURITY_AND_DEVICE_TRUST_2026-12-04.md. The report includes source limitations and community/field evidence.


## Build229 design opened — December 4, 2026

Branch feature/build229-intent-observation-boundary created from verified Build227. Target 1.10.183 / code 229. Design-only; no source changes or APK claimed. Focus: immutable host-owned task intent, untrusted observation provenance, exact action binding and production no-shell guard. Follow with Build230 permission necessity, Build231 trajectory verification, Build232 multi-turn/screen-perception tests, Build233 encrypted export/import and Build234 device-control boundary audit.
\n\n### Additional parallel branch inventory — 2026-12-04\n\n- Build230 workspace export/import run #664 passed independently; compare its implementation with Build231 before integration.\n- Build233 portable Research Workspace backup proposes a v4 authenticated backup envelope but run #712 failed during patch application; diagnose before reuse.\n- Build234 capability explorer and Build234/Build235 capability-aware task-intake branches are parallel lines with pending/failing CI; keep them isolated and verify their base commits.\n- Build231 adds a versioned `nous_research_workspace_portable_v1` envelope, explicit schema/record bounds and unknown-format rejection. Run #716 is in progress.\n

## December 4, 2026 — parallel delivery tracks

The roadmap is being advanced through independent, non-overwriting branches:

1. **Build236 — security and restore integrity:** exact-scope host authorization, separate capability/action/paid approvals, authenticated backup v4 and encrypted startup-recoverable rollback journal.
2. **Build237 — OpenRouter universal provider:** model and endpoint discovery, verified-zero pricing, deterministic provider ordering, no public fallback outside the free allowlist, and a default-off owner BYOK-exclusion confirmation before Free Only routing.
3. **Build238 — lightweight packaging:** retain Full offline inference and add a separate Lite flavor that excludes the LiteRT-LM native runtime; validate real APK savings and side-by-side installation.

These tracks are not yet merged. See the [active parallel workstreams handoff](NOUS_HANDOFF_2026-12-04_ACTIVE_PARALLEL_WORKSTREAMS.md) and each build's status/research report for exact CI and release gates.


## Build236 CI milestone — December 4, 2026

Build236 run #804 passed full CI: 61 suites / 313 tests / zero failures/errors/skips, CodeQL passed and advisory lint completed. APK 46,143,474 bytes; SHA-256 `60e1b4dcfeba566a03ec8ca0cc045a25a5a38cb5ff073d646819f652d9738a37`. This is a debug artifact, not release-signed or device-tested. See Build236 status and research report for evidence and remaining physical acceptance.


## December 4, 2026 — parallel workstreams expanded

Build239 adds account-aware OpenRouter free quota and rate-limit handling as an independent branch after Build237. It reads the documented `free_model_daily_requests` counter, does not infer quota tier from `is_free_tier`, applies a persisted 20-RPM local guard, and stops OpenRouter model rotation after account-scoped 429/402/403 errors while preserving fallback to other eligible providers. It also parses mid-stream SSE errors. Build239 is not yet CI-verified; see `docs/NOUS_BUILD239_STATUS.md` and its research report.

Build237 run #808 passed 64 suites / 306 tests with the 15-minute BYOK attestation expiry. Build238 run #806 passed both Full and Lite test suites (64 suites / 305 tests each) and measured a 24,076,432-byte Lite APK reduction; the corrected upload and current BYOK expiry port are under run #816.

GUI design research remains separate. See `docs/NOUS_GUI_CONCEPT_REVIEW_2026-12-04.md`; no production GUI code has changed.


## Build238 verification milestone — December 4, 2026

Build238 run #816 passed full CI after inheriting Build237's 15-minute BYOK gate and correcting artifact publication. Full and Lite each passed 64 suites / 307 tests; CodeQL and advisory lint passed. Lite saves 24,076,432 bytes (52.2%) and excludes the 22,692,856-byte LiteRT-LM JNI library. APK hashes and artifact IDs are recorded in `docs/NOUS_BUILD238_OPTIONAL_LOCAL_RUNTIME_STATUS.md`. Device acceptance remains pending.

Build239 is a separate quota-intelligence branch; run #827 is validating its account-level daily quota, persisted RPM guard, API-key-bound cache and account-scoped failover.


## Build242 verification milestone — December 4, 2026

Build242 (`1.10.196` / 242) carries Build241's security/OpenRouter stack into separate Full/Lite packages. CI run #842 passed 68 suites / 342 tests in both variants with no failures/errors/skips; CodeQL passed and advisory lint completed. Lite excludes `liblitertlm_jni.so` and saves 24,076,432 bytes (52.1%) versus Full. Device installation, local inference and app-data isolation are still required before release. Research and artifact hashes are recorded in `docs/NOUS_BUILD242_STATUS.md` and `docs/NOUS_RESEARCH_REPORT_BUILD242_OPTIONAL_LOCAL_RUNTIME_2026-12-04.md`.


## GUI tooling resilience and native adaptive implementation research (December 5, 2026)

- MagicPath is optional; a rate limit must never block Android engineering or concept exploration.
- Use existing tldraw boards for low-fidelity screens, interaction flows and design-state maps. Its SDK supports self-contained SVG and raster export; verify hosted-board access before promising an export.
- Evaluate Penpot as the open-source prototype fallback. It supports interactive flows, overlays/transitions, SVG/CSS/HTML inspection, cloud use and self-hosting. Self-hosting requires Linux/Docker and is not required for initial evaluation.
- Native Android implementation should use Compose adaptive patterns only after checking exact dependency compatibility. Android documents dynamic window size classes: compact/medium/expanded widths and layout changes as windows resize or enter split-screen. Keep phone chat single-pane; reveal supporting panes only when useful on larger windows.
- Add compact/medium/expanded screenshot and accessibility tests before any production GUI integration.
- Research details and sources: `docs/NOUS_RESEARCH_REPORT_BUILD243_GUI_TOOLING_ADAPTIVE_LAYOUT_2026-12-05.md`.
- No production GUI code or visual assets are added by this research item. Owner approval remains mandatory before implementation.


## Parallel provider reliability track — Build244 (December 5, 2026)

Build244 is a separate branch based on Build243 and adds explicit OpenRouter `metadata.limit_source` classification to the existing quota manager. The vendor's current documentation distinguishes account-wide free-tier throttling from upstream provider shared-pool capacity; NOUS must honor that distinction while preserving Free Only and never substituting paid models automatically. See `docs/NOUS_RESEARCH_REPORT_BUILD244_OPENROUTER_LIMIT_SOURCE_2026-12-05.md`. Build244 is not verified until its complete CI/test/APK pipeline passes.


GUI design specification: `docs/NOUS_GUI_DESIGN_SYSTEM_DRAFT.md` captures the owner-approved dark visual direction, compact/medium/expanded layout behavior, activity states, explicit presentation modes, accessibility requirements and mockup-only exit criteria. It is a design document only; no production GUI code has been committed.


## GUI tooling / ChatGPT app ecosystem update — December 5, 2026

See `docs/NOUS_CHATGPT_GUI_APP_DISCOVERY_2026-12-05.md` for the latest directory check. MagicPath, Figma and tldraw are already connected. Product Design and Canva were surfaced for owner connection; they are not connected yet. Penpot is a standalone open-source tool, not a ChatGPT app in this directory check. Jetpack Compose is the native Android UI toolkit, not an addon. The GUI remains mockup-only; no production GUI code is authorized.


## Parallel provider reliability track — Build245 (December 5, 2026)

Build245 extends Build244's account/upstream rate-limit classification with robust reset timing. It parses OpenRouter's documented millisecond `X-RateLimit-Reset`, then falls back to `Retry-After` delay seconds or HTTP-date. Invalid/past values are ignored. Full CI/APK acceptance is pending; see `docs/NOUS_RESEARCH_REPORT_BUILD245_RESET_HEADERS_2026-12-05.md`. No paid fallback is added.
- Parallel bridge workstream: `feature/penpot-bridge-diagnostics` now builds a safe, versioned connection diagnostics panel in the standalone plugin. Workflow #1004 passed the upstream plugin tests, TypeScript/Vite build and read-only bundle validator; artifact 15955430541 is uploaded. Pages deployment is still blocked by repository Pages configuration.


## Upstream compatibility check — December 5, 2026

The standalone bridge is pinned to Penpot commit `c69e584129e46293f79561cc5190d004e8cfdd36`. GitHub confirms this was also the `develop` branch HEAD on December 5, 2026 at 15:38 UTC, so the local bridge source is not stale relative to Penpot's current development branch. Its plugin package declares `@penpot/plugin-types` 1.7.0. This does **not** prove the hosted `design.penpot.app` deployment is running that same commit; frontend/backend deployment skew remains possible. Penpot issue #13458 was closed on December 3, but its reported symptoms and discussion did not identify one definitive production root cause. This further supports the decision to expose build identity and actual handshake/close diagnostics instead of repeatedly rotating keys.


## Penpot hierarchical inspection — Build269 (December 5, 2026)

A separate Build269 branch, `feature/build269-penpot-hierarchy-inspection`, has been created from the Build268 source head. The next feature is a typed, read-only hierarchy of the active Penpot page while preserving the existing flat layer inventory. Research found that the documented `penpotUtils.shapeStructure(shape, maxDepth)` helper bounds depth but not breadth; the implementation must therefore use a global node budget, bounded app-authored traversal, explicit metadata allowlists and an independent byte cap. The design and test plan are in `docs/NOUS_BUILD269_PENPOT_HIERARCHY_INSPECTION_DESIGN_2026-12-05.md`. Build269 implementation/CI are not yet claimed. Build268 workflow #1017 remains the dependency and is still pending full Android build/tests, CodeQL, lint and artifact upload. No merge or main-branch change is authorized.


## Build269 implementation progress — December 5, 2026

Build269 branch `feature/build269-penpot-hierarchy-inspection` now contains an initial strict Kotlin hierarchy parser foundation, JVM regression tests, a source patcher, a static validator, and a GitHub Actions branch trigger plus validation steps. Latest known head before this documentation update: `e94ee30b51c5fc833077010555690628e8ec4dd9`. This is groundwork only: no JavaScript hierarchy producer or typed MCP operation/client/skill integration has been added yet, and no Build269 CI result is claimed. Transfer document: `docs/NOUS_HANDOFF_NEXT_CHAT_2026-12-05.md`.


### Build268 verification milestone — December 5, 2026

Build268 workflow #1017 completed successfully: Full/Lite Android build and unit tests, CodeQL, lint and artifact uploads passed. Full/Lite debug APK artifact `15957513986`; diagnostics `15957409261`; source `15956849988`; archive `15956719349`. Artifacts expire January 4, 2027. These are debug APKs, not production-signed release APKs. Build269 parser foundation is now in CI; latest run #1020 is pending. See `docs/NOUS_HANDOFF_NEXT_CHAT_2026-12-05.md`.

## Permanent engineering rule — Dropbox backup authentication boundary (December 6, 2026)

**Decision:** Preserve the existing connected Dropbox integration as the supported post-build archive path. Do not silently replace it with a separate Dropbox developer-app OAuth flow.

### Incident and verified cause
The original successful Build235 workflow did not upload to Dropbox. The quick-link upload experience came from the already-connected Dropbox integration. A later workflow introduced a second uploader that depended on developer-app credentials and a refresh token; its token refresh returned `HTTP 400 invalid_grant`. That failure was incorrectly conflated with the original connection. The existing connector was still usable and successfully uploaded and verified the Build269 archives.

### Prevention controls
1. Keep GitHub Actions artifacts as the authoritative build outputs; never report Dropbox backup complete based only on a successful build.
2. Use the existing connected Dropbox integration for post-build transfer unless a separately approved, tested unattended integration is deliberately introduced.
3. Verify every uploaded artifact by starting a fresh folder listing and matching exact filename, destination, and byte size. Record the verified result.
4. Never ask the owner to create a Dropbox app, paste tokens, or change OAuth permissions for the connected-integration workflow.
5. Never reuse refresh tokens across Dropbox apps or assume a token belongs to the same app/user authorization. Dropbox documents that refresh tokens are issued for a specific authorization and can be revoked.
6. If an automated Dropbox API integration is ever proposed, require explicit architecture approval, a dedicated least-privilege app, secure secret storage, an end-to-end OAuth test, a non-destructive upload-and-verify test, clear recovery instructions, and an independent fallback to GitHub artifacts.
7. Keep the workflow guard that rejects reintroduction of Dropbox developer-app secrets into this connector-based workflow. Review this policy whenever CI backup steps change.

### Operational checklist
- [ ] Build and unit tests pass.
- [ ] GitHub source, diagnostics, and APK artifacts exist and have expected sizes.
- [ ] Connected Dropbox integration upload completes.
- [ ] Fresh Dropbox listings verify each exact destination and file size.
- [ ] Roadmap, build history, Dropbox status, and next-chat handoff are updated.
- [ ] If Dropbox is unavailable, preserve GitHub artifacts and report backup as pending—not complete.

This is a permanent workflow constraint and should be carried into every future handoff.

## December 6, 2026 — Build270 agent approval timeout and cancellation safety (in progress)

- New isolated feature branch: `feature/build270-agent-approval-timeout-recovery`, target 1.10.224 / versionCode 270.
- Code review identified an unbounded owner-approval await and stale task-time budget after approval.
- Implementation adds a bounded owner-approval wait (default 120 seconds), deducts approval time from the task budget, blocks without executing the external action when approval times out, and preserves parent cancellation propagation.
- Regression tests cover timeout/no external side effect and cancellation during approval.
- Dedicated CI patch and validator are wired into the existing build workflow. Run #1039 is validating the feature.
- This feature does not relax owner approval, Free Only, or trusted-intent safeguards.
- Local Gradle could not fetch its distribution due network restrictions; GitHub Actions provides authoritative compile/test verification.
- See `docs/NOUS_BUILD270_AGENT_APPROVAL_TIMEOUT.md`.

## December 6, 2026 — OpenRouter tool-loop research milestone
- Compared NOUS's Build209/214/215/218/237/249 tool-loop implementation against OpenRouter's current official tool-calling and reliable-agent-loop guidance.
- Confirmed alignment on per-model `supported_parameters` gating, indexed streaming delta assembly, multi-call ID/result handling, bounded rounds/calls, and application-owned execution.
- Confirmed that OpenRouter Auto Exacto may reorder provider endpoints for tool requests by default. NOUS's exact provider/model pinning during a tool transcript is a deliberate safety/integrity choice; do not silently introduce mid-loop provider failover.
- Sequential tool execution remains the safe default until tool handlers explicitly declare concurrency safety.
- Candidate Build271 research: semantic duplicate-call fingerprints, route decision telemetry, live catalog capability fixtures, and an optional evaluation of the free Toolcall constrained-decoding model. No automatic provider changes or paid routing are authorized.
- See `docs/NOUS_OPENROUTER_TOOL_LOOP_RESEARCH_2026-12-06.md`.

## Build271 prerequisite — owner approval UX before consequential tools
- Source review confirms `NousAgentToolRuntime.executeReadOnlyCall` deliberately advertises and executes only registered read-only tools; its executor currently supplies `AgentApprovalRequester { null }`. This is fail-closed behavior, not a live external-write approval UI.
- Before enabling any connected-service write, destructive, or financial tool, build an owner-facing approval surface that displays the exact action, target, destination, risk, provenance, and any cost; requires explicit confirm/cancel; and binds a one-time grant to the exact authorization envelope and active owner session.
- TTL coordination must be fixed and tested: the authorization envelope factory defaults to 180 seconds, while approval grants default to 120 seconds. The grant manager rejects a grant whose TTL exceeds the envelope's remaining lifetime. A delayed owner confirmation using the default grant TTL can therefore fail before the envelope itself expires. Clamp the grant TTL to the remaining envelope lifetime (with a safe minimum) and add delayed-confirmation tests before shipping the approval UX.
- Keep all consequential tools unavailable until the approval UX and TTL behavior are verified. Build270's bounded wait does not authorize any new tool or relax current read-only policy.

Build271 approval-surface design brief: `docs/NOUS_BUILD271_OWNER_APPROVAL_UX_SPEC.md`. This is a requirements/spec artifact only; it does not enable consequential tools or change the current read-only runtime.
## December 6, 2026 — Build270 verified; Build271 underway
- Build270 (1.10.224 / code270) passed run #1048 end-to-end: Full/Lite 478 tests each, CodeQL, Android Lint, artifact packaging. Four Build270 artifacts were verified in Dropbox. See `BUILD270_TEST_REPORT.md`.
- Build271 branch: `feature/build271-semantic-tool-loop-guard`, target 1.10.225 / code271. Adds an ephemeral SHA-256 fingerprint over canonicalized tool name + JSON arguments. Repeated semantically identical calls are stopped before execution, including different IDs, key order, and equivalent numeric forms. Raw arguments are not retained by the duplicate detector.
- Regression tests cover duplicates in the same batch and across separate tool rounds. CI validation is pending.
- This is a bounded reliability improvement, not a new permission. Existing read-only tool policy, exact provider/model pinning, owner session checks, Free Only and paid-use authorization remain unchanged.
- Next: verify Build271 Full/Lite compilation and tests, then implement the Build271 owner approval surface and TTL coordination spec before enabling consequential tools.
## December 6, 2026 — Build272 owner task inbox in implementation
- Build270 is verified on run #1048: Full/Lite 478 tests each, CodeQL passed, Lint completed, and four Dropbox artifacts independently verified.
- Build271 semantic duplicate-call loop guard is in a separate branch and CI is running.
- Build272 branch `feature/build272-owner-task-inbox`, target 1.10.226 / code272, connects the existing encrypted AgentJobStore + WorkManager wake-only worker to the Tasks screen. It adds queue, status, cancel/remove and Review in chat.
- The background worker only changes inbox status; it never executes a model or tool. Queueing does not authorize action. Owner-session checks and guest isolation remain enforced.
- Two new AgentJobStore regression tests ensure queued/waiting records can become ready for owner review without incrementing execution attempts.
- CI is pending; physical-device acceptance remains a separate gate.
- Additional Build272 hardening: a process-scoped `AgentJobRecoveryGuard` runs once on first owner inbox access, converting stale READY/RUNNING records to NEEDS_REVIEW after restart. New regression test verifies recovery is not repeatedly applied during the same process.
## Build271 verification milestone — December 6, 2026
- Build271 1.10.225 / code271 passed run #1052. Full/Lite each passed 480 tests across 87 suites; zero failures/errors/skips. CodeQL passed; Android Lint completed. Four artifacts verified in Dropbox.
- Build272 1.10.226 / code272 remains active on `feature/build272-owner-task-inbox`; run #1061 has passed the Build272 patcher and validator and is in environment setup before Full/Lite build/tests.
## Branch integration gate
- Main still reports Build241, while the verified feature line has reached Build271 and Build272 is in CI. GitHub reports the main/Build270 histories as diverged (1,566 ahead / 76 behind). Do not merge directly or assume a successful feature build is already integrated.
- After Build272 passes, create a new cumulative integration branch from verified Build272, port only Build271's code patch/tests, bump to Build273 / 1.10.227, and run the full pipeline.
- Then audit main-only commits and prepare a narrow reviewable integration proposal. Owner approval is required before any main merge or release.
- See `docs/NOUS_BRANCH_INTEGRATION_PLAN_2026-12-06.md`.

## December 6, 2026 — Current verified status and forward plan
- Build271 (1.10.225/code271) passed run #1052; Build272 (1.10.226/code272) passed run #1061.
- Build273 (1.10.227/code273) passed end-to-end CI in run #1067. Follow-up package-import hardening is being checked in run #1075.
- Build274 initial CI passed run #1066. Its corrected dependency parser is being regenerated in run #1073. Build274 is diagnostic-only and does not bump the app version.
- Build275 approval-grant TTL coordination passed patch and validator; run #1070 is at Android Lint.
- Build276 adaptive Signal Loom shell is implemented as a feature patch. Source patch and validator passed in run #1071; Full/Lite compilation and tests are active.
- Build276 uses compact bottom navigation, medium navigation rail, expanded permanent drawer and a large-window context inspector. It reuses existing Compose Material 3 and Android configuration APIs; no new runtime dependency.
- Figma expanded workspace frame `9:48`; owner approval design frame `10:55` (card `10:65`); file key `hTohsme2uru1kP5M3vDXxP`.
- Build277 candidate: reusable owner approval review surface. It remains read-only/fail-closed until Build275 and Build276 pass and exact owner-session/grant/expiry/replay protections are fully tested. No external-write, destructive, financial or paid-provider tool is authorized.
- App-size report: Build274 debug Full 48,889,001 bytes; Lite 26,075,119 bytes; 22,813,882 bytes (~46.7%) saved. The Full-only `liblitertlm_jni.so` is 21.64 MiB. Corrected graph parsing is in run #1073.
- These are separate feature branches, not an integrated release candidate. Main remains untouched; no merges or release signing authorized.

## December 6, 2026 — Build275 CI completion
- Build275 run #1070 (ID `47596668920`) completed successfully: Full/Lite APK builds, unit tests, CodeQL, Android Lint and artifact packaging passed.
- Both Full and Lite `AgentApprovalGrantManagerTest` suites passed 6/6 tests, including delayed owner confirmation clamping to envelope expiry and rejection with less than one second remaining.
- Build275 does not enable consequential tools or implement an approval UI. It fixes grant lifetime correctness only.
- Build273 run #1075, Build274 corrected report run #1073 and Build276 adaptive UI run #1071 are currently in Full/Lite build/test stages.

## Build276 Android test milestone
Run #1071 (ID `47597434483`) has passed the adaptive patch and validator plus Full/Lite Android compilation and unit tests. CodeQL is now running; Android Lint and artifact packaging remain. Do not label the whole workflow complete yet.
