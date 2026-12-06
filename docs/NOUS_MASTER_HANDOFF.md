# CURRENT VERIFIED STATUS — December 6, 2026 — Dropbox backup restored

- Build269 CI #1035 / run ID `47584118758` passed. App version 1.10.223 / versionCode 269. Full/Lite debug builds, unit tests, CodeQL and artifact packaging completed.
- **Dropbox backup is working again through the existing connected Dropbox integration.** The owner does not need to create a Dropbox developer app or generate OAuth tokens for this path.
- Root-cause distinction: successful Build235 CI run #753 had no Dropbox uploader in its workflow. The later-added GitHub Actions Dropbox uploader uses a separate developer-app OAuth refresh token and returns `invalid_grant`. This is not evidence that the original Dropbox connector is broken.
- Four Build269 archives were uploaded via the existing connector and verified by fresh Dropbox folder listings. Exact paths and sizes are in `docs/NOUS_DROPBOX_BUILD_ARCHIVE_STATUS_2026-12-06.md`.
- CI correction is isolated on `fix/build270-dropbox-connector-backup`: remove the separate token-based uploader from the workflow and record that the connected Dropbox integration performs post-build sync. Do not merge to main without owner approval.
- Future workflow: build/test/package in GitHub Actions → download artifacts → upload through the connected Dropbox integration → fresh-list all destinations → only then report Dropbox backup complete.
- Continue all other development workstreams independently. GUI remains pre-design only.

---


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

# CURRENT VERIFIED UPDATE — December 6, 2026

- Build269 branch `feature/build269-penpot-hierarchy-inspection`, commit `f97312349e4ef051413aad9ba58fb35f35994be7`, version 1.10.223 / code269. Workflow #1034 / run ID `47581642743` completed successfully. Full/Lite build and unit tests, CodeQL, Lint advisory step, and artifact packaging completed.
- Artifacts through January 4, 2027: APK bundle `15958329722`, source `15959141011`, diagnostics `15959610010`.
- Dropbox is **not current**: run #1034 Dropbox step encountered HTTP 400, masked by `continue-on-error`; fresh listings showed no Build269 files in APK, Source-Archives or Diagnostics. Safe diagnostic repair is on `fix/dropbox-oauth-diagnostics`, latest workflow-fix commit `793840009e9e3432d5c653e790e305814f328911`, workflow #1035 / run ID `47584118758` is in progress. Inspect its exact OAuth error before asking owner to reauthorize.
- GUI work is pre-design only: Signal Loom, Field Station and Constellation directions are documented in `docs/NOUS_GUI_CONCEPT_STUDIO_2026-12-06.md`; editable concept presentation generation was started through Canva. Do not modify production UI until owner approves.
- New current handoff: `docs/NOUS_HANDOFF_NEXT_CHAT_2026-12-06.md`.
- New Dropbox status report: `docs/NOUS_DROPBOX_BUILD_ARCHIVE_STATUS_2026-12-06.md`.

---

## Build268 active — Penpot eead-only API compatibility haedening

- Branch: `feature/build268-penpot-readonly-inspection`, based on Build267. Target 1.10.222 / versionCode 268.
- Research-backed fixes: replace undocumented `page.findShapes()` with official `penpotUtils.findShapes(predicate, root)`; align producer/parser layer limit at 40; replace undocumented `library.tokens` assumptions with documented `penpotUtils.tokenOverview()`.
- Token output is intentionally limited to token name, type and set name. No invented token IDs or unverified resolved values.
- Added Build268 patcher, validator, JVM regression tests, workflow steps and branch trigger. Updated Build264 validator to accept the corrected token helper while preserving legacy validation for the earlier sequential stage.
- Penpot issue #10198 documents empty shape trees for non-active pages; Build268 does not switch pages and only inspects the active page.
- CI pending. Do not claim APK/test success until the run is complete. Live Penpot and device acceptance remain owner-assisted.
- Research: `docs/NOUS_BUILD268_PENPOT_READONLY_API_HARDENING_2026-12-05.md`.

---

## Build267 parallel feature — Penpot install readiness

- New isolated branch: `feature/build267-penpot-install-readiness`, based on the Build266 health workstream. Target 1.10.221 / versionCode 267.
- Adds an owner-invoked, public-only raw GitHub manifest checker in Penpot settings. It validates the immutable commit-pinned HTTPS host/path, exact bridge identity, workspace scope, manifest version, exact read-only permission set, safe relative plugin.js/icon.svg paths, and CORS headers on the manifest and both assets.
- Bounded to a 64 KiB manifest and 8-second connect/read timeouts. It does not use OAuth credentials or the MCP key and does not connect to Penpot or read design data.
- Results distinguish AVAILABLE, NOT_PUBLISHED, ASSET_MISSING, CORS_BLOCKED, INVALID_MANIFEST and NETWORK_ERROR. No Pages setup or personal access token is required.
- The earlier #1003 build passed source validation and unit tests, but the follow-up hardening now checks raw-host CORS and exact asset host. Corrected workflow #1012 passed the Build267 patcher/validator, Full/Lite APK compilation/unit tests, and CodeQL. Android Lint is running; artifact upload is pending. Research report: `docs/NOUS_BUILD267_PENPOT_INSTALL_READINESS_2026-12-05.md`.

---

## Build266 restart — December 5, 2026

- Development restarted at the owner's explicit request after the earlier Stop. Work is isolated on `feature/build266-penpot-connection-health`, based on Build265; no merge to main and no changes to other active branches.
- Build265 was not queued: Android workflow #989 completed successfully on 2026-12-05 at commit `f1cd5f537a8f8579c701598f3e2bc07ef2709dbf`. Version 1.10.219 / versionCode 265. Full/Lite debug APK, source archive and diagnostics artifacts uploaded; artifacts expire 2027-01-04. Workflow: https://github.com/rjmjr69/Nous/actions/runs/47545974702.
- Build266 target: 1.10.220 / versionCode 266. Adds secret-safe Penpot failure classification for plugin/server protocol mismatch, editor/plugin API mismatch, no ready tab, browser suspension, origin rejection, handshake timeout, session replacement and authentication failure. Known failed sessions are marked non-active; unrelated sessions remain selected. Coroutine cancellation is preserved.
- Research update: Penpot issue #13458 describes a misleading connected indicator while the backend has no ready plugin tab. Root causes include cached plugin/server version skew, WebSocket origin rejection, initialization timeout, replaced connections and a possible old token issuer mismatch (not confirmed). Do not assume OAuth success means a design tab is ready.
- Separate branch `feature/penpot-readonly-plugin` has a successful pinned-upstream plugin build/test workflow; manifest is workspace-scoped and requests only `user:read`, `content:read`, and `library:read`. Live WSS, Penpot permission enforcement and read acceptance remain untested.
- No Pages setup is required for the current path: Build267 pins the standalone bridge manifest and assets directly to the public raw GitHub commit, then checks CORS. Do not send MCP keys in chat.
- Build266 workflow #1002 is fully verified: 455 Full + 455 Lite tests, 0 failures/skips, CodeQL success, Lint 186 warnings/0 errors, and Full/Lite APK/source/diagnostics artifacts uploaded. Both APKs share the Build265 development signing certificate; details and hashes are in the Build266 report.
- Full research/recovery matrix: `docs/NOUS_BUILD266_PENPOT_CONNECTION_HEALTH_2026-12-05.md`.

---

## Build265 Penpot key handoff — December 5, 2026

- New isolated branch: `feature/build265-penpot-key-handoff`, based on verified Build264.
- Adds an owner-confirmed copy action for the existing encrypted Penpot bearer token, so it can be pasted into the standalone NOUS Read-Only Bridge plugin.
- Clipboard item is labeled, marked sensitive on Android 13+, and best-effort cleared after 60 seconds only if the same key is still present. Owner lock/guest mode clears the labeled item immediately.
- Adds a copy-manifest-URL action and explains the standalone plugin flow. The UI explicitly warns against Penpot's official integrated global plugin because its permission set includes write and project/team management/delete access.
- Token is never displayed, logged, or persisted by the clipboard helper. The helper reuses the existing encrypted token store.
- Verified version 1.10.219 / versionCode 265. [Workflow #989](https://github.com/rjmjr69/Nous/actions/runs/47545974702) succeeded and uploaded Full/Lite APK, source and diagnostics artifacts.
- Live Penpot install, WSS, session selection, read-only permission and lock/clipboard acceptance remain owner-assisted gates.

---

## Penpot least-privilege bridge progress — December 5, 2026

A separate branch, `feature/penpot-readonly-plugin`, has produced a standalone Penpot MCP plugin built from pinned upstream Penpot source. Workflow #9 passed: 65 upstream tests, TypeScript/Vite production build, and bundle validation. The manifest is file-scoped and grants only `user:read`, `content:read`, and `library:read`; no write, global, project/team management, comment or local-storage permissions.

Pinned manifest URL:
`https://raw.githubusercontent.com/rjmjr69/Nous/cfb882e5ffb9423f833c6e3c14ffd9ee74c26bad/penpot-readonly-plugin/dist/manifest.json`

The bridge requires a user-supplied MCP key in a password field, holds it in memory only, and enforces SHA-256 hashes for the four fixed Build264 read templates. It uses the hosted Penpot WebSocket path. **Live Penpot installation, WebSocket connection, permission enforcement, and NOUS read acceptance are still untested** and require owner action. Keep this branch isolated; do not merge or authorize the official integrated global plugin by default.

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

## Build264 CI progress — December 5, 2026

- Current Android workflow #985: https://github.com/rjmjr69/Nous/actions/runs/47543479196
- Build264 patchers and validators passed, including the four slash-command routes and pinned read-only connector definitions.
- Full/Lite Android APK build and unit-test step passed.
- CodeQL analysis completed successfully.
- Android Lint is still running; APK metadata, source archive, diagnostics and APK artifact uploads are pending.
- Do not call Build264 complete or claim downloadable APKs until the workflow reaches success and artifacts are verified.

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

## December 5, 2026 — Build257 generic MCP client handoff

- **Branch:** `feature/build257-generic-mcp-sdk-client`, based on Build255; target 1.10.211 / code 257.
- **Source audit correction:** NOUS already contains a generic MCP connector in `NousSkillPackEngine.kt`, encrypted bearer-token storage (Tink/Android Keystore), a read-only discovery path and owner-approval plumbing. The current transport is incomplete and manually builds JSON-RPC. Do not create a second Penpot-only connector.
- Build257 upgrades the existing connector using official `kotlin-sdk-client:0.16.0` and Ktor Streamable HTTP. It implements the Context7 resolve-library → query-docs flow and Penpot overview-first read-only discovery. Unknown MCP servers are discovery-only.
- MCP writes are fail-closed until the exact schema-validated arguments can be bound to the owner's approval preview. Penpot `execute_code` remains blocked; remote tool annotations are not trusted as authorization.
- Connector output is explicitly marked untrusted before model injection. Credentials use the existing encrypted token store and Bearer header; no token is accepted in URL/query or chat.
- **Protocol limitation:** Kotlin SDK 0.16.0 supports through MCP 2025-11-25, not 2026-07-28. Penpot's current server includes a legacy compatibility path, but live endpoint testing is still required.
- **CI:** Build257 patcher/validator are staged; no CI run is yet verified. Main's branch filter does not include Build257, so manually dispatch `.github/workflows/build.yml` with branch `feature/build257-generic-mcp-sdk-client`.
- **Build256:** corrected run #884 passed Android build/unit tests and CodeQL; lint and final artifact uploads also passed. Full debug APK: 46.50 MiB; Lite debug APK: 24.74 MiB. Debug artifacts only; no production signing or device acceptance. It remains a compatibility experiment and should not be merged as a duplicate client.
- **Build255:** run #878 remains the memory-encryption verification gate; do not claim its APK is verified until the workflow result is checked.
- **Research:** `docs/NOUS_MCP_GENERIC_CONNECTOR_RESEARCH_BUILD257_2026-12-05.md`.

---

## December 5, 2026 — Build255 encrypted owner-data handoff

- **Branch:** feature/build255-encrypted-owner-memory-conversations (based on Build254 security branch, retaining Build253 source chain).
- **Target:** 1.10.209 / versionCode 255. This is an Android build, unlike Build254's CI-only Scorecard workstream.
- **Scope:** encrypted persistent memory and conversation history using existing SecureKeyVault/Android Keystore/Tink AEAD; purpose-specific associated data; verified legacy migration; fail-closed corruption preservation; owner/guest-gated data hydration; passphrase-encrypted portable backup; device-bound conversation ciphertext excluded from Android Auto Backup.
- **CI:** patch application passed in run #873, but the source validator failed because a stale write reverted the portable-memory backup additions. The stale write was removed; run #878 is pending. Gradle tests, CodeQL, lint and APK build remain unverified. Do not call it a successful build until the workflow completes.
- **Important follow-up:** audit startup provider-key/linked-account hydration, which still decrypts credential data before owner unlock. Also account for the legacy chat_history key until first owner unlock and migration. Build255 does not claim all owner data is withheld from process memory before authentication.
- **Report:** docs/NOUS_RESEARCH_REPORT_BUILD255_ENCRYPTED_OWNER_MEMORY_CONVERSATIONS_2026-12-05.md.
- **Penpot:** existing runbook documents hosted MCP, plugin reuse and the uploaded starter. Important source audit: NOUS already has a generic MCP connector in `NousSkillPackEngine.kt`, encrypted static bearer tokens, read-only `tools/list`, and owner-approved write actions. It is not yet a complete Streamable HTTP/OAuth MCP client (no initialize/session/event-stream/PKCE path). Do not build a Penpot-only client. The next integration should upgrade the existing generic connector using the official `modelcontextprotocol/kotlin-sdk` (0.16.0; Kotlin 2.4.21 matches NOUS) rather than hand-writing MCP transport, then add a Penpot profile/skill pack. First run a dependency-only Ktor/Android compatibility spike; OAuth/PKCE remains separate. ChatGPT Free/mobile has no Penpot MCP connector registered.

---

## December 4, 2026 — Build254 security/CI handoff

### New independent workstream
- **Branch:** feature/build254-openssf-scorecard, based on Build253.
- **Scope:** OpenSSF Scorecard public-repository supply-chain analysis in .github/workflows/scorecard.yml plus docs/NOUS_RESEARCH_REPORT_BUILD254_OPENSSF_SCORECARD_2026-12-04.md.
- **Security posture:** no app runtime code, no paid API, no PAT or repository secret; workflow-level permissions are empty and the job receives only contents read, code-scanning write and OIDC token write.
- **Action pin:** OSSF Scorecard v2.5.0 at full SHA fa7117db83c52d787ae5a89f350999701505d78e. v2.6.0 was not selected because upstream reported a GHCR manifest 404. The v2.5.0 action still references a versioned GHCR image tag internally; this residual is documented.
- **Status:** feature branch only. Scorecard is designed for default-branch events; do not claim a score or findings until owner-approved merge and a successful run. No merge performed.

### Penpot research correction
The standalone penpot/penpot-mcp repository is archived. Current Penpot documentation supports hosted remote OAuth MCP at https://design.penpot.app/mcp/stream, but this ChatGPT mobile tool session cannot register an arbitrary remote MCP server. The uploaded .penpot archive was a valid empty starter workspace; preserve it and do not invent a design. See the Penpot hosted MCP runbook.

### Security research direction
OWASP 2026 Excessive Agency guidance reinforces NOUS's existing host-owned reference-monitor architecture. Continue source-level verification of memory/conversation encryption and notification/data access boundaries; do not duplicate workspace/checkpoint encryption already implemented.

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
## Handoff rules
- Preserve one writer per feature branch; never merge parallel work automatically.
- Read the branch's own status, roadmap and research before editing.
- Keep Free Only and paid-use consent host-enforced.
- Treat model tool calls as untrusted proposals; exact action approval and capability grants remain distinct.
- CI APKs are debug artifacts until independently verified; physical-device tests remain outstanding.
- Continue research, implementation and verification autonomously; stop only for device access, secrets, irreversible owner decisions or approval explicitly required by the task.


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

# NOUS engineering handoff update — 2026-12-04

## Latest verified feature build

- **Build229:** NOUS 1.10.183 / versionCode 229.
- Branch: `feature/build229-intent-observation-boundary`.
- Commit: `4be88ec80b7252f6d22fdc74451a468852c90ae3`.
- CI: [run #653](https://github.com/rjmjr69/Nous/actions/runs/47269269886) — SUCCESS.
- Source validator, Kotlin/Android build, unit tests, CodeQL, advisory Android Lint and artifact uploads passed.
- Debug APK: 46,110,710 bytes; artifact [15810718164](https://github.com/rjmjr69/Nous/actions/runs/47269269886/artifacts/15810718164). Device acceptance pending.

## Parallel active branches

| Workstream | Branch | Current state |
|---|---|---|
| OpenRouter endpoint routing | `feature/build226-openrouter-endpoint-routing` | Run #677 active after duplicate method and endpoint-tagged test fixture fixes; compile/test pending |
| Permission necessity / least privilege | `feature/build230-permission-necessity` | Run #660 passed CI; device acceptance pending |
| Adaptive expressive GUI | `feature/build230-adaptive-expressive-interface-design` | Design-only research and mockups; no production code changes |
| Portable encrypted Research Workspace backup | `feature/build231-encrypted-workspace-backup-portability` | Run #667 hit Robolectric/Maven Central HTTP 429; run #694 active with test-only GCS mirror |
| Capability manager | `feature/build206-capability-manager` | Run #643 passed; further safe task-intake integration remains |
| Action provenance | `feature/build227-action-provenance-envelope` | Run #613 passed |
| Encrypted Research Workspace | `feature/build228-encrypted-research-workspace` | Run #623 passed on separate branch; integrated into Build231 source |

## Build231 details

Build231 is based on the verified Build229 patched source and selectively integrates Build228's encrypted Research Workspace. It adds a portable JSON snapshot inside the existing passphrase-encrypted System Backup, excludes device-bound workspace ciphertext and Keystore keys, and re-encrypts/read-back-verifies the snapshot using the destination device's Keystore. It rejects corrupt/migration-failed local data and malformed/oversized snapshots; it preserves corrupt destination ciphertext. Legacy backups remain importable, but older backups without a Research Workspace snapshot cannot restore that workspace.

Patch SHA-256: `9383005477e3fd668b667e0cbadc419b8410e468bb4e3e03819207000c9167c5`. Local Base64/gzip integrity, SHA-256, zero-fuzz patch application, static validator and idempotency passed. Full Gradle/JUnit CI is pending; local Gradle bootstrap was unavailable because services.gradle.org DNS resolution failed.

## GUI direction and artifact

Owner direction: sleek/minimalist interface, contextual shortcuts that appear as useful, layout/theme/color adaptation based on stable owner habits and current intent, optional expressive NOUS glyph and subtle activity pulse. Figma concepts: [NOUS GUI Concept Studies](https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP/NOUS-GUI-Concept-Studies). Three editable screens (Chat, Task Center, Research) and light/dark tokens. See `docs/NOUS_GUI_ADAPTIVE_EXPERIENCE_CONCEPT.md` and `docs/NOUS_RESEARCH_REPORT_ADAPTIVE_GUI_2026-12-04.md` for the full design brief and source-grounded research. This is a design artifact only; no production GUI code changes.

Adaptive behavior must be transparent, reversible and owner-controlled. No emotion/health inference from camera, microphone, biometrics or message sentiment. Pulse represents app activity, not a physiological heartbeat. A suggested shortcut never grants permission or approval.

## Research plugin use

Scite was used for literature discovery and full-text reading around mobile/adaptive interfaces and GUI agents; Firecrawl was used for targeted research discovery and extraction of official Android accessibility and layout/navigation guidance. Treat metadata/abstracts as discovery only; document full-text access, methods, limits and contradictory evidence. Keep using these tools for primary papers, standards, platform docs, source code and practitioner reports—not merely general website summaries.

## Next actions

1. Verify Build226 run #659 and repair any actual Kotlin/test failure without weakening endpoint-price, SHA, CRC or zero-fuzz controls.
2. Verify Build230 run #660 and expand negative tests for missing capability grants, broad scopes, nested workflows and guest/owner separation.
3. Verify Build231 CI; archive APK, diagnostics and source artifacts in Dropbox after success.
4. Continue encrypted workspace real-device/two-device round-trip acceptance.
5. Keep GUI design-only until owner selects a direction; research accessibility, mode errors, discoverability, adaptive layout stability and privacy.
6. Integrate feature branches only after reviewing base commits, source diffs, overlapping files and security invariants.


# NOUS current engineering handoff — 2026-12-03

## Latest verified CI build — Build219

- **Version:** NOUS 1.10.173 / versionCode 219.
- **Branch:** `feature/build219-combined-openrouter-notification-hardening`; source commit `6ef49505059be0f8c4c23467e53a4df6ce726d2f`.
- **Workflow:** [Run #584](https://github.com/rjmjr69/Nous/actions/runs/47211205534) — SUCCESS.
- **Tests:** 52 suites / 239 tests; zero failures, errors or skips (JUnit XML aggregated from diagnostics artifact).
- **Checks:** source patch validators, idempotency checks, CodeQL workflow, Android Lint, APK build and artifact uploads succeeded.
- **APK:** 46,028,786 bytes (43.90 MiB), debug APK.
- **APK SHA-256:** `119175a9b81432912eebfcfad0da69e1c3fe9db7aa018ae70fa065856f01c1a1`.
- **Artifacts:** APK [15777691947](https://github.com/rjmjr69/Nous/actions/runs/47211205534/artifacts/15777691947) · diagnostics/JUnit [15778875297](https://github.com/rjmjr69/Nous/actions/runs/47211205534/artifacts/15778875297) · patched source [15778880309](https://github.com/rjmjr69/Nous/actions/runs/47211205534/artifacts/15778880309).
- **Scope:** strict OpenRouter tool-batch rejection and 15-minute owner-approved notification reply expiry, including clock-rollback-safe handle invalidation.
- **Device acceptance:** not yet confirmed. Debug signing; do not uninstall existing NOUS if Android reports a signature conflict.

## Active development — Build220

- **Branch:** `feature/build220-restore-navigation-ux`.
- **Target:** NOUS 1.10.174 / versionCode 220.
- **Scope:** show a discovered locked-backup prompt only once per installed version (first launch after install/update), retain manual Restore access in Settings, and keep the primary bottom navigation visible on Chat unless keyboard or explicit chat-focus mode is active.
- **CI:** branch trigger and Build220 patch/validator are being wired; source patch validation and tests are pending.
- **Owner-reported defect:** Build210/Build219 startup restore/import screen reappears after ordinary app relaunch. Root cause candidate is the unconditional `initialLockedVaultJson != null` dialog initialization combined with locked backup discovery when provider keys remain empty. Build220 version-gates the prompt and persists the version handled.
- **Navigation finding:** current source suppresses bottom navigation on Chat via `selectedTab != "Chat"`; Build220 removes that suppression.

# NOUS current engineering handoff — 2026-12-03

## Latest verified build

- **Latest verified APK:** NOUS 1.10.171 / Build217, versionCode 217.
- **Workflow:** [Build217 integrated run #579](https://github.com/rjmjr69/Nous/actions/runs/47176128966) — success.
- **Tests:** 222 passed; zero failures or skips.
- **Checks:** Build214/215/216/217 patch validation and idempotency, APK compilation, CodeQL, advisory Android Lint and all artifact uploads passed.
- **Lint:** 0 fatal findings, 156 warnings (same warning baseline as Build216 #578).
- **APK:** 46,028,786 bytes (43.90 MiB), debug-signed, not release-signed.
- **SHA-256:** `40a5318f8f72b871cff320be94fb9df4a67f2ec9a2a900906827adab8189dd04`.
- **Artifacts:** [Build217 debug APK](https://github.com/rjmjr69/Nous/actions/runs/47176128966/artifacts/15759678766) · [diagnostics and JUnit reports](https://github.com/rjmjr69/Nous/actions/runs/47176128966/artifacts/15761036534) · [patched source archive](https://github.com/rjmjr69/Nous/actions/runs/47176128966/artifacts/15761401276).
- **Device acceptance:** not yet confirmed. The APK is a debug build and may not upgrade an existing installation if its signing certificate differs. Do not uninstall existing NOUS data to resolve a signature conflict; report it first.

## Preserved branches and safe integration

- **Build215:** `feature/build215-tool-loop-coordinator`, head `b552222319dbdb3c0f01306df85812af3b1adbdf`. Run #568 passed 213 tests, CodeQL, Android Lint and artifact upload.
- **Build216:** `feature/build216-free-only-security-hardening`, head `dea581bff66f51fecdb369131a4361dac7ce9248`. Run #578 passed 216 tests and the explicit IPv6 security regression suite.
- **Original Build217:** `feature/build217-notification-owner-session-hardening`, head `653496d1a959b25da1b5bc35b7e36248839933b3`. Preserved unchanged; its run #575 passed 220 tests but used the older Build216 patcher.
- **Integrated Build217:** `feature/build217-integrated-from-build216`, current head `75fae3b64ad89850c108bc072a9842a43f258540`. It was created from Build216 and selectively carries Build217 notification/heartbeat hardening. Run #579 is the authoritative integrated APK.
- Build215 and Build216 contain identical Build215 coordinator, patcher and validator files; no cherry-pick was necessary. Their workflow files differ only in branch-trigger coverage.
- Build215/216 remain divergent (merge base `5e360a729f262bf54174c48be76e1a36a707f2c2`). Build217 is also divergent; do not merge either original Build217 or Build215 wholesale into the integration line.

## Build215 — OpenRouter tool-loop coordinator

- App-owned read-only tool allowlist, owner/guest/session rechecks, untrusted-source labeling, reasoning transcript preservation, exact model pinning, bounded calls/results and cancellation.
- Run #568 passed 213 unit tests, CodeQL, Android Lint and artifact upload.

## Build216 — Free Only and DNS/IPv6 hardening

- Unknown API account billing is UNKNOWN and blocked by Free Only; no static model-name assumption can silently enable billable Gemini/Mistral/Groq/Cerebras/Pollinations routes.
- Source previews resolve once per redirect hop, reject private and special-purpose addresses, disable proxies and pass the validated address set directly to OkHttp.
- Explicit IPv6 regression coverage rejects `2001:2::/48`, `2001:20::/28` and `2620:4f:8000::/48`; public IPv6 literals are normalized before pinning.
- Run #578 passed 216 tests, CodeQL, Android Lint and artifact upload. APK SHA-256: `9a3da1159e2485d711e6a264801aa9ef1a35cfadce99d2422fa8c2c8e6f1263d`.

## Build217 — notification and owner-session privacy

- Bounded, expiring, one-shot notification reply handles; removal/disconnect cleanup; exact active owner-session recheck at the final PendingIntent send boundary; 24-hour pending approval expiry.
- Scheduled heartbeat skips before reading owner rules or notification previews while locked/guest.
- Run #579 passed 222 tests, CodeQL, Android Lint and artifact upload. This integrated candidate retains the Build216 IPv6 controls.

## Build218 — strict OpenRouter tool-batch handling (active)

- Branch: feature/build218-strict-openrouter-tool-batches.
- Target: NOUS 1.10.172 / versionCode 218.
- CI: run #581; all Build214–218 source validators and patch-idempotency checks passed. CodeQL initialization is running; APK compilation and tests are next.
- The parser rejects malformed, duplicated, over-limit, non-contiguous, wrong-type or non-JSON-object tool-call batches as a whole. It no longer truncates arrays, skips malformed entries, clamps stream indexes or silently drops oversized calls.
- The coordinator independently rejects invalid JSON arguments before any handler runs. Full unit tests and artifact verification remain pending.

## Independent quality and security controls

- **CodeRabbit coverage is limited:** PR #5's completed review selected 11 changed workflow, patcher and documentation files; it did not inspect the Kotlin source extracted from the versioned ZIP. PR #4's final review attempt failed because the documentation-only PR was already closed. No full-repository CodeRabbit review has been completed.
- **CodeRabbit permissions are not verified as read-only.** Its GitHub App can post PR review comments/statuses, and its standard integration documentation requests write permissions. Do not enable Autofix or grant Contents: Read & write. Pause further CodeRabbit reviews until the owner confirms the installed permission screen. Independent read-only source review and CI scanning continue meanwhile.
- CodeRabbit's two major OpenRouter findings (reasoning-details transcript preservation and retaining tool schemas after the call budget) plus the aggregate-output budget issue are addressed in the Build215 coordinator patch and regression tests; Build215 run #568 passed.
- Build214's Android Lint baseline had 3 fatal backup-rule findings and 158 warnings. Build216 run #578 now reports zero fatal findings and 156 warnings; Build215 removed redundant Tink keyset exclusions without adding the keyset to backups and hardened the JavaScript-enabled WebViews. See [Android Lint triage](NOUS_ANDROID_LINT_TRIAGE.md).
- Build215 run #568, Build216 run #578 and integrated Build217 run #579 completed CodeQL analysis against the extracted and patched Kotlin/Android source. The code-scanning alert count is not available through the downloaded artifacts; do not interpret scan success as zero alerts.
- The independent source audit found account-billing uncertainty and a DNS-rebinding/TOCTOU gap; Build216 now fails closed on unknown billing and pins validated DNS answers to the actual connection. IPv6 special-purpose exclusions are tested. Remaining findings are tracked in [Build216 security hardening](NOUS_BUILD216_FREE_ONLY_DNS_HARDENING.md).
- Full plan: [NOUS Quality Engineering & Security Roadmap](NOUS_QUALITY_ENGINEERING_ROADMAP.md) · [Security Review Checklist](NOUS_SECURITY_REVIEW_CHECKLIST.md) · [PR template](../.github/pull_request_template.md).

## Owner assistance

No phone-side action is required for the current CI work. The one unresolved account-security check is CodeRabbit: when convenient, open https://github.com/settings/installations, select CodeRabbit, and send a screenshot of its permission list before any further review is run. If Contents is Read & write, uninstall it for a strict no-write policy. This does not block Build215/216 development. Ask for phone-side installation and acceptance only after a successful APK is verified. Never ask the owner to expose API keys, signing secrets or private session tokens in chat.
---

## Build210 device acceptance update — 2026-12-02

Owner installed Build210 and confirmed the upgrade worked. Two failures remain: provider API keys did not import during System Backup restore, and the correct PIN still required a manual Unlock button press. These are confirmed device defects, despite Build210's passing CI tests.

Build211 branch: `feature/build211-restore-keys-pin-autounlock`.
- Encrypted provider key saves now use synchronous persistence and immediate decrypt/read-back validation.
- Restore flow independently reloads the encrypted vault and checks that all restored nonblank credentials are present before claiming credential success.
- Added tests for exact key-map match, missing/changed credentials and blank values.
- PIN behavior is accepted as-is: one manual first unlock on legacy installations, then automatic unlock on subsequent correct entries. No further PIN work planned.
- CI run #448: https://github.com/rjmjr69/Nous/actions/runs/47008308834 — validation pending at handoff update.

Important: first unlock of a legacy installation with no saved PIN-length metadata can still require manual submission; after a successful verification, subsequent entries should auto-submit. If that does not occur on Build211, inspect Compose field event handling separately.

Next after Build211 CI: finish device-feedback fixes, then continue OpenRouter trusted tool execution wiring and persistent agent jobs. Keep owner permissions, guest isolation, paid-route restrictions and independent verification intact.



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


## Immediate Build207 next steps
1. Complete CI integration on `feature/build207-research-workspace`; run the full Gradle compile and unit-test suite.
2. If CI fails, inspect the failing job/log and correct only the Build207 branch; rerun until successful.
3. Inspect JUnit XML, APK metadata, source archive and APK v2 signing certificate; compare with Build205/206 certificate fingerprint.
4. Update Build207 history/changelog/handoff with exact run, test count, APK size, SHA-256 and artifact IDs.
5. Ask the owner only for the required phone-side install and Research/App Lock/backup acceptance tests.
6. Continue the next safe roadmap work while device acceptance is pending; do not merge or overwrite the Build205/206 branches.

**Current repository branch:** `feature/build207-research-workspace`. **Parent:** Build206 commit `6c5e91e13c1b8842f2fd10eac66eda17296368bb`. Build207 CI has not yet run at the time of this handoff update.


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


## Immediate action after run #424

The Build207 debug APK exists, but it must not be offered as a verified install because the CI test gate failed. The failure was precisely identified as Robolectric 4.14.1's SDK 35 ceiling versus app targetSdk 37. The new StoreTest uses an in-memory SharedPreferences fake and avoids Robolectric entirely. Run #425 must confirm all 172 expected tests pass, then re-check APK metadata/signature and update this handoff again. No owner action is needed for this test fix.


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


## Next required owner action

Install the Build207 debug APK from the run #425 artifact and perform the phone acceptance checklist: (1) Research tab visible in owner mode and unavailable in guest mode; (2) create a project, task and source, close/reopen NOUS and confirm persistence; (3) open a saved source and use Continue in chat; (4) export encrypted System Backup and verify research records are restored; (5) verify Build205 App Lock still ignores document-picker/app-switch transitions and only responds to the configured phone-lock behavior. The development certificate matches Build205/206, so Build207 should install as an in-place update over those debug builds.

Do not call Build207 release-ready: this is a debug APK, and no phone test or release-signing step has occurred.


## 2026-12-02 — Current handoff superseding earlier Build207-only status

**Current branch:** `feature/build208-research-source-intelligence`. Build207 remains the last CI-verified APK: NOUS 1.10.161, run #425, 172 tests, APK SHA-256 `2ec3e02f31e0b2641b4f57fc3b9d80de1f984dadea94f0abce7d6340ac06d4b1`. Owner phone acceptance remains pending.

**Build208 target:** NOUS 1.10.162 / code 208. The new Research evidence action fetches a bounded preview only when the owner taps Fetch preview. It stores requested/final URL, retrieval timestamp, excerpt, excerpt SHA-256 and retrieval state. It uses manual redirects with per-hop private/local destination checks, caps response bytes at 1 MiB and preserves the distinction between retrieval and owner review. Existing Build207 JSON records migrate with empty retrieval metadata. No new runtime dependency or background service is introduced.

**Validation:** patcher syntax and two-pass idempotency passed locally against a clean Build207 source archive. The local Gradle wrapper could not fetch Gradle 9.3.1 because `services.gradle.org` DNS/network resolution failed. Therefore Build208 has not yet been compiled, unit-tested or packaged. The new GitHub Actions branch trigger and patch step are included; CI is the next authoritative validation gate.

**New ChatGPT benchmark research:** OpenAI's December 2 Dots announcement highlights persistent responsibilities, proactive monitoring, task activity visibility, connected apps, multiple access channels and delegation. These are product-design references only. The owner's current ChatGPT Free plan is not listed among Dots eligible plans; NOUS remains free-first and must not depend on Dots or paid cloud infrastructure. See `NOUS_CHATGPT_DOTS_RESEARCH.md`.

**Next engineering actions:** inspect Build208 workflow, run CI, inspect failing logs rather than guessing, fix only the Build208 branch, then verify JUnit XML, APK hash/size/signature and source archive. Continue OpenRouter, Gmail/Drive and Android capability tracks in parallel. Do not merge or overwrite Build205/206 branches. Device installation/acceptance remains an owner-only step.


### Build208 live CI status — 2026-12-02

Workflow [run #426](https://github.com/rjmjr69/Nous/actions/runs/46991301735), triggered by source/CI commit `d9130fc1489a1326aaa7ac3b0740b4507ac442f3`, has successfully applied the Build208 patch, recognized NOUS 1.10.162 / code 208 and completed Java/Gradle setup. At the time of this note, `assembleDebug` / unit tests are still running; no result or APK is claimed yet. Later commits on this branch are documentation-only and do not alter the source built by run #426.

A further source audit for the Dots benchmark found that NOUS already has WorkManager 2.12.0 and an opt-in `NousHeartbeatWorker`, but the heartbeat only queues approval drafts. The agent task state machine and approval grants are process-local. See `NOUS_PERSISTENT_AGENT_JOBS_RESEARCH.md`; this informs a later Build209 durable job store/activity center rather than duplicating the existing scheduler.


## Build208 final CI handoff — run #426

**Verified:** NOUS 1.10.162 / versionCode 208, [GitHub Actions run #426](https://github.com/rjmjr69/Nous/actions/runs/46991301735), source commit `d9130fc1489a1326aaa7ac3b0740b4507ac442f3`. Gradle build and unit tests succeeded. JUnit XML independently totals **42 suites / 175 tests / 0 failures / 0 errors / 0 skipped**.

**APK:** 45,963,338 bytes (43.83 MiB), SHA-256 `f4af3226a9bfbcd3c70f8704be45e0c4949e461cb52850142215aa1879409801`. APK v2 certificate SHA-1 `CF:28:33:3A:F4:82:90:8E:51:61:C6:B9:3B:19:D9:A9:07:9B:2B:C8`; SHA-256 `25:83:B6:C7:50:F6:5D:4F:F7:EE:DE:A0:7C:03:93:CD:B7:86:4E:BF:17:62:3C:26:DD:E8:42:4E:9C:11:3A:33`. Both match Build205/206/207. Build208 is +16 KiB versus Build207 and introduces no runtime dependency.

**Artifacts:** APK `15665181032`; patched source `15664607925`; diagnostics/JUnit reports `15664573010`; source archive `15663219106`.

**Device acceptance remains outstanding:** install as an in-place debug update; create a source record; tap Fetch preview; confirm title/excerpt/final URL/retrieval time/excerpt hash; confirm status remains UNREVIEWED; test offline/failure behavior; restart and verify persistence; test backup/restore. This remains a debug build, not release-signed.

**Next engineering milestone:** Build209 Persistent Agent Job Center. Reuse WorkManager 2.12.0 and the existing opt-in heartbeat. Audit confirms the heartbeat queues drafts only; AgentTaskStateMachine is in-memory and approval grants are process-local. Add durable job state/event history, checkpointed bounded steps, fresh approvals after restart, and an activity center. See `NOUS_PERSISTENT_AGENT_JOBS_RESEARCH.md`.


## Build209 active handoff — OpenRouter tool-call protocol

**Branch:** `feature/build209-openrouter-tool-calling`; source commit `61f0190f9e717f917ef83a5d8877372a2e8e0847`; target NOUS 1.10.163 / code 209. GitHub Actions run #427 has started; compile/test/APK result is pending.

Build209 adds provider tool definitions (empty by default), a structured ProviderToolCall representation, bounded parsing of OpenRouter non-stream and SSE tool calls, stream-router propagation including tool-only responses, and model capability detection from fresh `supported_parameters`. Only client-defined function tools are supported; definitions are routed only to OpenRouter models whose catalog advertises tool support. Calls are sequential (`parallel_tool_calls=false`), max 8 per response, max 16 KiB arguments. Non-stream tool requests fail explicitly. No server-hosted OpenRouter tools are enabled, no tools are executed by the app yet, and no UI currently passes tool definitions. This is protocol groundwork, not a claim that NOUS can execute tools end-to-end.

Build209 tests cover message tool-call parsing, SSE delta accumulation, function-schema validation/uniqueness, function-tool payload shape and catalog capability detection. Expected +5 tests over Build208 (175 → 180) if all pass; CI is authoritative.

**Next:** Build210 wires the app-owned typed registry and a constrained read-only tool loop into chat, with proper tool-result message roles, owner-session/guest isolation and approvals for writes. Build211 then persists jobs and adds the activity center using existing WorkManager. See `NOUS_OPENROUTER_TOOL_CALLING_DESIGN.md` and `NOUS_PERSISTENT_AGENT_JOBS_RESEARCH.md`.

## Current handoff — 2026-12-03

### Build211 verified
- NOUS 1.10.165 / versionCode 211; branch `feature/build211-restore-keys-pin-autounlock`.
- GitHub Actions [run #448](https://github.com/rjmjr69/Nous/actions/runs/47008308834) succeeded.
- 45 suites / 185 tests; zero failures, errors or skipped tests.
- APK: 45,979,722 bytes; SHA-256 `12091aaae17a6b502c57f93d93dcb6d0e1607c9d1f424d527b33b4cc839946c5`; artifact 15673432828.
- Download delivered to owner. The API-key restore behavior still requires real-device confirmation. PIN first-unlock behavior is accepted; do not revisit absent a regression.

### Build212 CI/APK verification completed successfully; owner phone restore acceptance remains pending.nch: `feature/build212-credential-restore-roundtrip`; target NOUS 1.10.166 / versionCode 212.
- Adds durable encrypted linked-account credential writes, post-restore linked-account read-back verification, and Robolectric encrypted backup round-trip/wrong-passphrase tests with dummy keys only.
- CI run #451: https://github.com/rjmjr69/Nous/actions/runs/47011134722.

### Next engineering priorities
1. Complete and inspect Build212 CI and its new tests; download and hash the APK only after success.
2. Owner phone retest: restore a copy of a backup containing API keys; verify provider IDs/keys appear without exposing key values. Keep original backup and keys safe.
3. Continue OpenRouter trusted tool execution: wire advertised client tools to the app-owned AgentToolRegistry/AgentTaskExecutor, preserve guest isolation and owner session binding, enforce paid-route/Free Only policy, and require approval for consequential writes.
4. Continue durable Agent Job Center using WorkManager and bounded local JSON state; approval grants remain process-local and must be renewed after restart.

## Current handoff — 2026-12-03 (Build212 verified)

### Latest verified APK
- **NOUS 1.10.166 / Build212 / versionCode 212**.
- Branch: feature/build212-credential-restore-roundtrip.
- Workflow [run #451](https://github.com/rjmjr69/Nous/actions/runs/47011134722) — SUCCESS; source SHA f7e70a8c39cd46c6929164e07ac4d55bac945cb1.
- Tests: 46 suites / 187 tests; zero failures, errors or skipped.
- APK: 45,979,722 bytes; SHA-256 `821c832d18d4526df8f23b5fa002089b7c57c4a3bb51da7125a72127bedff51a`.
- APK artifact 15674259019; diagnostics 15674986310; patched source 15674139199.
- Download: [NOUS Build212 APK](https://github.com/rjmjr69/Nous/actions/runs/47011134722/artifacts/15674259019).

### What Build212 changes
- Provider API-key encrypted storage remains synchronous and read-back verified from Build211.
- Linked-account credentials now use synchronous encrypted persistence and immediate decrypt/read-back verification.
- Restore independently verifies provider API-key values and linked-account IDs before credential success can be reported.
- Added two cryptographic backup regression tests using synthetic test credentials only: successful credential round-trip and incorrect-passphrase rejection.

### Required owner phone test
Install Build212 as an upgrade. Use a COPY of the existing encrypted System Backup, select the API keys/linked accounts category, restore with its passphrase, and check that the configured providers/accounts appear. Do not delete the old backup or manually expose/copy API key values. Report the exact success or error text; a screenshot of the restore result is useful, but must not show any secrets.

### Next engineering priorities
1. Await and record owner device acceptance of Build212 backup restore.
2. Implement Build213 owner-session ID binding and app-owned trusted read-only tool runtime; follow docs/NOUS_OPENROUTER_RUNTIME_WIRING_AUDIT.md.
3. Implement the OpenRouter tool-call transcript loop only after the app-owned tool registry, owner session binding, guest gate and bounded result handling are tested.
4. Continue durable Agent Job Center with WorkManager and bounded local state. Approval grants remain process-local and require fresh owner approval after restart.

## Build213 active engineering handoff — 2026-12-03

- Branch: feature/build213-trusted-tool-runtime; target NOUS 1.10.167 / versionCode 213.
- Current CI run #455: https://github.com/rjmjr69/Nous/actions/runs/47012186423.
- Adds random opaque owner-session IDs bound to the current authenticated session and cleared on lock; strict app-owned function-schema generation; runtime composition of registry, approval manager, plan validator and executor; two read-only tools (bounded public search and safe source preview).
- The runtime is instantiated by MainActivity but is not yet connected to the OpenRouter chat tool-call loop. No model-requested tool is executed in chat yet.
- Build214 is planned for the bounded transcript/tool-result loop, visible progress and cancellation. External writes remain disabled until exact-action owner approval UI is implemented.

### Build213 CI retry update — 2026-12-03

- Run #455 failed one new schema test because the test expected required argument insertion order; production schema intentionally sorts keys. The test now expects deterministic alphabetical order.
- Run #456 was cancelled by CI concurrency while the follow-up workflow file change triggered the newer run.
- Run #457 is currently running: https://github.com/rjmjr69/Nous/actions/runs/47014268348.
- Build212 remains the latest verified APK. Do not install the failed-run Build213 APK artifact.

### Build214 design

The bounded OpenRouter chat tool-call loop is specified in `docs/NOUS_BUILD214_OPENROUTER_CHAT_TOOL_LOOP.md`. Key requirements: backward-compatible ChatMessage transcript roles; proper assistant tool_calls/tool result serialization; exact route supportsTools gating; max two rounds/four calls; strict JSON/size limits; owner-session and guest rechecks immediately before each execution; trusted registry/plan executor; independent provenance-aware result verification; cancellation and visible progress. If no eligible tool-capable model exists, ordinary provider routing must still work. No external writes.

### Build213 final verified result — 2026-12-03

- NOUS 1.10.167 / versionCode 213; CI run #457 SUCCESS: https://github.com/rjmjr69/Nous/actions/runs/47014268348.
- Tested source SHA: `5817f74951f0dda903dd913857fe62989e09de6d`.
- 47 suites / 190 tests; 0 failures/errors/skips.
- APK artifact 15675078572; size 45,996,106 bytes; SHA-256 `fa1461585ea654f416f0b5d9c47c3d7ff1c70661d7f6f1226863e4b2cba0ccc8`.
- Verified APK download available as NOUS-Build213.apk in the current conversation.
- Device acceptance remains pending for the Build212 backup restore and Build213 owner/guest read-only tool controls.

### Build214 current implementation

Branch: `feature/build214-openrouter-chat-tool-loop`. The patch now adds assistant tool-call/tool result transcript serialization, bounded recent-history handling, app-owned read-only call execution via the plan validator/executor, owner-session/guest rechecks, capability preflight and a bounded two-round/four-call chat loop. Run #458 is the first validation attempt; later queued commits tighten four-call parser limits, duplicate IDs and aggregate result size. Do not call Build214 complete until the final queued run passes and its APK is verified.

### Build214 compile correction

Build214 run #458 failed at Kotlin compile because the new transcript/runtime symbols were not imported in MainActivity and NousAgentToolRuntime. The missing imports are now included in the patcher. Additional queued corrections enforce a four-call parser cap, unique per-turn call IDs, aggregate result-output bounds and OpenRouter-only routing after a tool transcript has begun. Latest queued CI run #462: https://github.com/rjmjr69/Nous/actions/runs/47015760111. Build213 remains latest verified APK.


## Current handoff — 2026-12-03 (Build214 CI verified)

### Latest verified APK
- **NOUS 1.10.168 / Build214 / versionCode 214**.
- Branch: `feature/build214-openrouter-chat-tool-loop`.
- Workflow [run #463](https://github.com/rjmjr69/Nous/actions/runs/47036046238) — SUCCESS.
- Tests: 48 suites / 194 tests; zero failures, errors or skipped.
- APK size: 45,996,106 bytes (43.87 MiB).
- APK SHA-256: `92dea4f805e034cf579d9848aac98bf373a19be44c2a4d80b271555fb97d7b89`.
- APK artifact: `15685443730`; diagnostics `15685289122`; patched source `15686094455`.
- APK signing certificate SHA-256: `2583B6C750F65D4FF7EEDEA07C0393CDB7864EBF17623C26DDE8424E9C113A33`, matching Build205–213.
- Download: [NOUS Build214 APK](https://github.com/rjmjr69/Nous/actions/runs/47036046238/artifacts/15685443730).

### Build214 feature boundary
The chat loop now connects OpenRouter client tool calls to NOUS's app-owned runtime. It is limited to two read-only research tools, bounded tool rounds/calls/output, owner-session/guest checks, capability metadata, progress/cancellation and structured transcript messages. It does not enable email, messaging, file writes, purchases, destructive actions or Android device control.

### Required owner phone acceptance
Install the Build214 debug APK as an upgrade and test:
1. OpenRouter model with client tool support: ask a question requiring a public search, then inspect source-preview behavior.
2. Confirm visible progress and actual provider/model attribution.
3. Switch to guest mode and confirm tools are unavailable.
4. Cancel a tool request and confirm it does not resume.
5. Select a model without tool support and confirm normal chat still works.
6. Confirm Free Only / paid-provider settings were not changed.

Do not expose API keys or other secrets in screenshots or messages. Keep the existing backup intact.

### Next engineering priorities — proceed while phone acceptance is pending
1. Add a generated-source sanity check for patcher output and verify patch idempotency on clean source snapshots.
2. Add Android Lint in advisory mode, capture the report, then triage existing warnings before making new high-confidence findings blocking.
3. Prepare CodeQL for actual extracted Kotlin/Java source; do not claim ZIP metadata scanning is source analysis.
4. Add dependency inventory/SBOM and vulnerability scanning after manifests/lockfiles are discoverable to the CI tools.
5. Continue the durable Agent Job Center design/implementation using existing WorkManager and the owner-approved execution model.
6. Evaluate either SonarQube or Qodana first; do not install both or incur recurring costs without explicit owner approval.

## Build221 — planned assistant availability foundation

- The owner approved implementing a reliable, low-battery assistant availability experience.
- Existing WorkManager heartbeat is opt-in and disabled by default; it supports 15–720 minute intervals, skips when the owner session is inactive, and queues approval drafts rather than executing external actions.
- Build221 will focus on durable task resumption, status transparency, event-driven triggers, and narrowly scoped foreground execution only for genuinely long-running owner-started tasks. No permanent always-on foreground service or network polling.
- See [Build221 Assistant Availability](NOUS_BUILD221_ASSISTANT_AVAILABILITY.md).


## Latest verified CI build — Build220 (2026-12-03)

- **Version:** NOUS 1.10.174 / versionCode 220.
- **Branch:** `feature/build220-restore-navigation-ux`; workflow built source SHA `3bacf2545cab317879c300915e0ff6bd6c9fc5c2`.
- **Workflow:** [Run #585](https://github.com/rjmjr69/Nous/actions/runs/47213132649) — SUCCESS.
- **Tests:** 52 suites / 245 tests; 0 failures, 0 errors, 0 skipped.
- **CodeQL:** analysis completed successfully. Do not infer zero alerts from workflow success.
- **Android Lint:** 157 advisory warnings, zero fatal findings.
- **APK:** 46,028,786 bytes (43.90 MiB); SHA-256 `09dd06148013ef94e69e86d9274366766ab8bad3757a2e8becacb90f24193cff`; debug-signed.
- **Artifacts:** APK [15777946993](https://github.com/rjmjr69/Nous/actions/runs/47213132649/artifacts/15777946993) · diagnostics/JUnit/Lint [15778896665](https://github.com/rjmjr69/Nous/actions/runs/47213132649/artifacts/15778896665) · source [15779071591](https://github.com/rjmjr69/Nous/actions/runs/47213132649/artifacts/15779071591).
- **Phone acceptance:** pending. Specifically test restore prompt once on first install/update, no repeat on ordinary relaunch, manual Restore from Settings, and visible Chat navigation. If Android reports a signature conflict, do not uninstall the existing app.
- **Next engineering phase:** Build221 assistant availability and durable task resumption, documented in `NOUS_BUILD221_ASSISTANT_AVAILABILITY.md`. This will preserve safe progress but never persist reusable owner approvals or keep a permanent background service alive.


## Current development branch — Build221

- Branch: `feature/build221-durable-task-checkpoints`, based on verified Build220.
- Target: 1.10.175 / versionCode 221.
- First-stage implementation adds Tink/Android-Keystore-encrypted task checkpoints and records verified step IDs at executor state transitions.
- Process restart converts all active/approval states to `INTERRUPTED_NEEDS_REVIEW`; no auto-resume, no persisted approvals, credentials, owner-session IDs, arguments or tool outputs.
- Patch and static/idempotency validator are integrated into CI; build/test/CodeQL/Lint/APK results are pending.
- Local patch application and validator passed twice against the exact Build220 source archive. Local Gradle execution could not run because this environment cannot resolve `services.gradle.org`; GitHub Actions is the authoritative build/test check.
- Phone acceptance and WorkManager/UI integration remain later steps. Do not call Build221 installable until its artifact is independently inspected.


# Authoritative development handoff — 2026-12-04

This section supersedes earlier historical checkpoints above. Preserve the older sections as build history; use this section for the current working state.

## Latest verified build — Build224

- **Version:** NOUS 1.10.178 / versionCode 224.
- **Branch:** `feature/build224-durable-agent-jobs`; tested source head `9d8fa21882b1c108d31f38c358adc556c46a6c14`.
- **Workflow:** [Run #597](https://github.com/rjmjr69/Nous/actions/runs/47254632197) — SUCCESS.
- **Tests:** 268 passed, zero failures, zero errors, zero skipped.
- **Checks:** CodeQL and Android Lint completed; Lint reported 159 advisory warnings. Workflow success is not proof of zero CodeQL alerts.
- **APK:** 46,077,938 bytes (43.94 MiB); SHA-256 `1cba18e941e986e4d6d91b7fd5b1cb79008b62d43ab33459660817120dcd1d0b`.
- **Artifacts:** APK [15803234150](https://github.com/rjmjr69/Nous/actions/runs/47254632197/artifacts/15803234150) · diagnostics [15803373953](https://github.com/rjmjr69/Nous/actions/runs/47254632197/artifacts/15803373953) · patched source [15802064304](https://github.com/rjmjr69/Nous/actions/runs/47254632197/artifacts/15802064304).
- **Phone acceptance:** still pending. This is a debug APK. Do not uninstall an existing install if Android reports a signature conflict.

## Active follow-on — Build225 job-store integrity

- **Branch:** `feature/build225-agent-job-store-integrity`.
- **Target:** NOUS 1.10.179 / versionCode 225.
- **Defect:** Build224's bounded store silently retained only the newest 20 jobs, which could discard a still-queued or active job.
- **Test-first evidence:** run #598 ([workflow](https://github.com/rjmjr69/Nous/actions/runs/47257129697)) failed exactly the new regression test: 268 tests completed, one failure, `capacityLimitRejectsOverflowWithoutEvictingExistingJobs`. This confirmed the bug.
- **Correction:** Build225 now rejects overflow before writing, preserves all existing records and retains explicit terminal-job deletion. The Build225 patcher and validator passed; the Build224 test asset was restored and the changed test is kept under `ci/build225`.
- **Current CI:** [Run #601](https://github.com/rjmjr69/Nous/actions/runs/47258026844) — SUCCESS. 268 tests passed; CodeQL and Android Lint completed (159 advisory warnings). APK SHA-256: `07057e2fc198cc874404ca07919d8b133bdc8177207ae785aaa35d5426df64e3`. APK, patched source and diagnostics uploads completed to the three Build225 paths in Dropbox. See [NOUS_BUILD225_STATUS.md](NOUS_BUILD225_STATUS.md) for exact artifact IDs, paths and verification.
- Runs #599 and #600 were cancelled by subsequent commits; they are not failed builds.

## Research and next engineering priority — Build226

- Full research memo: [NOUS_AGENT_RESEARCH_FINDINGS_DEC2026.md](NOUS_AGENT_RESEARCH_FINDINGS_DEC2026.md).
- Key security direction: authorization is derived only from owner intent; app content and tool output remain untrusted; read access is not disclosure permission; host-observed effects determine completion; generated add-ons use the same host admission boundary as downloaded add-ons.
- **OpenRouter is the next major feature track.** Build224 already contains a model catalog, usage ledger, tool-call parser/coordinator and actual-provider/model diagnostics. The remaining gap is endpoint-level routing: current Free Only classifies model-level prices and does not send provider-level allowlists or price ceilings. Build226 should use authenticated `/models/user` when available, inspect per-model endpoints, allow only verified zero-priced endpoint tags, send `provider.only`, `allow_fallbacks: false`, `require_parameters: true` and zero `max_price` ceilings in Free Only, and fail closed when pricing is unknown.
- Preserve the separate Build206 capability manager, Build207/208 research workspace/source intelligence, Build209/214/215 OpenRouter protocol/tool-loop, Build210/212 backup/restore, and Build216/217 security-hardening branches. Do not merge or overwrite without branch reconciliation.
- Build225 is now CI-verified; create Build226 from the verified Build225 line. Research Workspace encryption migration and capability-aware task-intake integration remain independent follow-on tracks.

## Research-tool status and reminder

- Firecrawl and Scite are available and have been exercised on primary documentation and research papers. Current Firecrawl balance: 1,026 credits against a 1,000-credit plan allocation.
- Scite reports 238 of 250 trial uses remaining, pay-as-you-go disabled and estimated cost $0; its trial status resets 11 December 2026.
- Superpowers development skills are available and test-first/verification practices are being applied.
- Context7 still reports as not installed in the current connected-tool registry, despite the installation attempt; do not claim it was tested. Firecrawl developer documentation search is being used for current API references.
- Firecrawl cancellation reminder is scheduled for **9 December 2026, 9:00 a.m. Eastern**, ahead of the seven-day deadline.

## Operating requirements

- One active writer per branch. Parallel work uses separate branches.
- Keep source commits and documentation-only commits clearly distinguished; a CI result proves only the exact source head tested.
- Never claim a build, merge, Dropbox upload or device acceptance unless independently confirmed.
- Workers may wake and update job state; they do not approve actions or act as owner.
- Paid provider usage requires explicit owner authorization. Free Only must be enforced at provider-endpoint level, not only by model labels.

## Build227 continuation — December 4, 2026

- New independent branch: feature/build227-action-provenance-envelope, based on verified Build225 rather than unfinished Build226.
- Target: NOUS 1.10.181 / versionCode 227.
- Feature: host-generated Action Provenance and Authorization Envelope, verified-output provenance ledger, exact approval binding, owner/guest/paid-use policy checks and task-finally cleanup.
- 31 targeted local regression tests passed; patch SHA-256 is 788847483acd4bf8c81890976a02ba4db867c6b8710c75f9033f523a7edaff3d; zero-fuzz apply, idempotency and static validator passed.
- Full Android CI has not yet been confirmed. Build227 is not yet CI-verified or phone-tested.
- Known limitations: no new external-write handler or approval screen; provenance covers selected verified tool outputs only; exact-value matching does not detect every paraphrase; this is not an OS-enforced executable add-on sandbox.
- Required next: trigger/inspect full CI, fix compile/test issues, archive APK/source/diagnostics to Dropbox, then build a host-owned approval review UI and broaden provenance coverage.
- Mandatory persistent research protocol: docs/NOUS_RESEARCH_STANDARDS.md. Research report: docs/NOUS_RESEARCH_REPORT_MOBILE_AGENT_SECURITY_2026-12-03.md.


## Persistent research standard and December 4 findings

Every future chat must read the canonical project-wide research standard: https://github.com/rjmjr69/Nous/blob/main/docs/NOUS_RESEARCH_STANDARDS.md. New primary research on mobile agent permission over-granting, accessibility-layer injection, screen-perception attacks, ADB shell injection and trajectory verification is documented at https://github.com/rjmjr69/Nous/blob/main/docs/NOUS_RESEARCH_REPORT_AGENT_SECURITY_AND_DEVICE_TRUST_2026-12-04.md. The report includes source limitations and community/field evidence.


## Build229 continuation

Branch feature/build229-intent-observation-boundary was created from the CI-verified Build227 source. Target 1.10.183 / code 229. It is design-only; no runtime source changes or APK are claimed. First audit the actual Build227 source for task-intake/plan lifecycle, provenance ledger, action envelope and command/shell entry points. Then write failing tests before implementation. Scope: immutable host-owned task intent, untrusted observation provenance, exact action binding and production no-shell static guard. See docs/NOUS_BUILD229_INTENT_OBSERVATION_BOUNDARY_DESIGN.md and BUILD229_TEST_PLAN.md. Read the canonical research standard and report on main before code work.


Security architecture references on the canonical main branch: docs/NOUS_ADDON_SECURITY_MODEL.md, docs/NOUS_AGENT_EXECUTION_DESIGN.md and docs/NOUS_SECURITY_REVIEW_CHECKLIST.md. These include the December 4 requirements for untrusted observations, immutable task intent, permission necessity, no model-facing shell and trajectory verification.
\n\n## Additional parallel branches discovered during handoff refresh\n\n- **Build230 workspace export/import** `feature/build230-workspace-export-import`: run #664 passed CI on its own branch. It is a separate implementation and should be compared against Build231 before integration.\n- **Build233 portable Research Workspace backup** `feature/build233-portable-research-workspace-backup`: run #712 failed during the patch-application stage; its proposed v4 authenticated backup envelope is a separate advanced line. Do not merge until the patch failure is diagnosed and the design is compared with Build231's device-key re-encryption/read-back checks.\n- **Build234 capability explorer** and **Build234/Build235 capability-aware task-intake** branches are separate workstreams. Their current runs include failures/in-progress work; inspect each branch's latest run before adopting changes. Do not assume feature branches are mutually compatible or share a common baseline.\n\nBuild231's portable envelope is now explicitly versioned as `nous_research_workspace_portable_v1`; it remains nested inside the existing passphrase-encrypted system backup and is re-encrypted by the destination device Keystore. Run #716 is pending.\n

## December 4, 2026 — active workstream handoff

Use [NOUS_HANDOFF_2026-12-04_ACTIVE_PARALLEL_WORKSTREAMS.md](NOUS_HANDOFF_2026-12-04_ACTIVE_PARALLEL_WORKSTREAMS.md) as the current handoff for Build236, Build237 and Build238. It contains exact branch heads, CI evidence, research reports, owner/device acceptance gates and the no-merge/no-overwrite rules. Build236 implementation direction is owner-approved; merging any branch into main remains a separate decision.


## December 4, 2026 — active parallel development

Use `docs/NOUS_HANDOFF_2026-12-04_ACTIVE_PARALLEL_WORKSTREAMS.md` for the current Builds236–239 status, branch heads, CI evidence, research reports and owner/device gates. The GUI concept review is `docs/NOUS_GUI_CONCEPT_REVIEW_2026-12-04.md`. No merges are authorized.


## December 4, 2026 — Build242 verified Full/Lite branch

Use `docs/NOUS_HANDOFF_BUILD242_GUI_2026-12-04.md` for the latest Build242 status, artifact IDs, research and GUI direction. Build242 run #842 passed 68 suites / 342 tests in each variant, CodeQL and advisory lint. Lite excludes LiteRT-LM native runtime and is 24,076,432 bytes smaller; Full preserves offline inference. Physical device acceptance remains outstanding. Do not merge without owner approval.
- A second independent branch now advances the bridge: `feature/penpot-bridge-diagnostics`. Workflow #1004 succeeded on 2026-12-05, building the pinned Penpot plugin, validating its read-only permission manifest, and uploading artifact `15955430541` (22,291 bytes). The new panel reports bridge build/upstream commit, WebSocket ready state, completed plugin initialize handshake, session-presence boolean, close code/category, version mismatch flag, reconnect count and tab visibility. It deliberately omits the MCP key, raw close reason, actual session ID and design contents.
- GitHub Pages deployment was skipped because the repository Pages site is not enabled/configured (the configure-pages API returned 404). The artifact is built and validated but not installable by the documented public manifest URL yet.
- Build266 workflow #1001 found a missing `isError` check in explicit session verification; fixed in commit `24d4f01a10896cc5d268f6edfa080d6d5f2b7f75`. In workflow #1002, all Build265/266 patchers and validators passed and the Android APK/unit-test step completed successfully. CodeQL is running; Lint and artifact upload remain pending. No downloadable Build266 APK is claimed until artifact upload completes.


## Upstream compatibility check — December 5, 2026

The standalone bridge is pinned to Penpot commit `c69e584129e46293f79561cc5190d004e8cfdd36`. GitHub confirms this was also the `develop` branch HEAD on December 5, 2026 at 15:38 UTC, so the local bridge source is not stale relative to Penpot's current development branch. Its plugin package declares `@penpot/plugin-types` 1.7.0. This does **not** prove the hosted `design.penpot.app` deployment is running that same commit; frontend/backend deployment skew remains possible. Penpot issue #13458 was closed on December 3, but its reported symptoms and discussion did not identify one definitive production root cause. This further supports the decision to expose build identity and actual handshake/close diagnostics instead of repeatedly rotating keys.


**Consolidated current report:** `docs/NOUS_PENPOT_STATUS_REPORT_2026-12-05.md` — Build266 verified APKs, standalone bridge workflow #19, Build267 direct raw-GitHub/CORS solution, current CI status, and owner acceptance steps.


## December 5, 2026 — Build268 / Build269 Penpot continuation handoff

- Build268 branch: `feature/build268-penpot-readonly-inspection`, source commit `3672db157ffb6bc72be6c9a809e3397e53de708d`, workflow #1017 / run ID `47578701382`. Penpot patcher, validator, CodeQL initialization and environment setup passed. At last check, **Build APK and run unit tests** was still in progress; CodeQL analysis, Android Lint, metadata and artifact uploads were pending. A source archive artifact exists (`15956719349`, expires January 4, 2027); no Build268 APK is claimed yet.
- Build269 branch: `feature/build269-penpot-hierarchy-inspection`, created independently from Build268 source commit. Design document: `docs/NOUS_BUILD269_PENPOT_HIERARCHY_INSPECTION_DESIGN_2026-12-05.md`. Roadmap updated. The feature is a new typed read-only hierarchy operation, retaining flat layer inventory compatibility.
- Key research correction: Penpot's documented `shapeStructure(shape, maxDepth)` bounds depth only; the helper recursively maps all children at included levels. A separate global node budget and byte cap are mandatory. Proposed design uses bounded app-authored traversal and `shapeStructure(shape, 0)` only for per-node allowlisted metadata.
- Keep Build268 and Build269 isolated. No merges, main-branch edits, release signing changes or device acceptance are authorized/claimed. Complete and verify Build268 before treating it as a usable base for Build269 implementation. Physical owner assistance will be needed only for live Penpot tab authorization and device acceptance.


## December 5, 2026 — next-chat transfer and Build269 parser foundation

The current transfer document is `docs/NOUS_HANDOFF_NEXT_CHAT_2026-12-05.md`. Build269 branch `feature/build269-penpot-hierarchy-inspection` now has a strict bounded Kotlin parser foundation, JVM regression tests, patcher, validator and CI trigger/steps. Latest branch head at handoff creation: `e94ee30b51c5fc833077010555690628e8ec4dd9`; the handoff document commit follows. This is not yet an integrated app feature: the bounded JS producer, closed operation enum, typed client dispatch and skill connector/slash command remain to be implemented. Build268 workflow #1017 had passed Android compile/unit tests and CodeQL was running/completing; lint was in progress, APK artifact uploads pending. Recheck live workflow before reporting final status. No merge/main changes or device acceptance are authorized/claimed.


## Build268 verified — December 5, 2026

Build268 workflow #1017 (run ID `47578701382`) completed successfully. Full/Lite compilation and unit tests, CodeQL, Android Lint and artifact uploads passed. Full/Lite debug APK artifact `15957513986`; diagnostics `15957409261`; source `15956849988`; source archive `15956719349`. Artifacts expire January 4, 2027. Not production-signed. Build269 parser foundation is on `feature/build269-penpot-hierarchy-inspection`; latest head before this doc refresh `fdef836f90e24055a087433f59ea27f2c0b5e2f8`, with latest workflow #1020 pending. Detailed transfer: `docs/NOUS_HANDOFF_NEXT_CHAT_2026-12-05.md`.

## Permanent Dropbox backup rule — do not regress
The December 6, 2026 incident was caused by conflating two separate authentication paths: the already-connected Dropbox integration (the original quick-link path, which still worked) and a later-added GitHub Actions Dropbox developer-app OAuth uploader (which failed with `invalid_grant`). The historical Build235 workflow had no Dropbox upload step; Build269 archives were successfully uploaded and verified through the existing connected integration.

**Required future process:** GitHub Actions build/test/package → retain GitHub artifacts → transfer through the existing connected Dropbox integration → start fresh Dropbox folder listings → verify exact names, destinations, and byte sizes → update records. A successful CI run alone is never proof of Dropbox backup.

Do not ask the owner to create a Dropbox app, hunt for team/OAuth settings, or paste tokens for this path. Do not reintroduce developer-app secrets into this workflow. Any future unattended Dropbox API integration requires separate owner-approved design, least-privilege authorization, secure secret storage, an end-to-end test, and a tested fallback. If Dropbox transfer fails, leave GitHub artifacts intact and report the backup as pending. See `docs/NOUS_DROPBOX_BACKUP_PREVENTION_POLICY_2026-12-06.md`.

## Build270 active feature track — bounded approval waits
- Branch `feature/build270-agent-approval-timeout-recovery`, target 1.10.224 / versionCode 270.
- Adds bounded owner approval waits, includes approval time in the task-wide budget, prevents external action after approval timeout, and ensures parent cancellation is not swallowed by timeout handling.
- Tests and dedicated source validators are wired into CI. Run #1039 is the active validation run.
- See `docs/NOUS_BUILD270_AGENT_APPROVAL_TIMEOUT.md`.
- Dropbox recovery policy is permanent and documented at `docs/NOUS_DROPBOX_BACKUP_PREVENTION_POLICY_2026-12-06.md`; do not regress to the separate developer-app OAuth uploader.

## Build271 owner-approval UI prerequisite
The chat runtime remains read-only and consequential tools fail closed. Before any write/destructive/financial tool is enabled, implement the owner approval surface defined in `docs/NOUS_BUILD271_OWNER_APPROVAL_UX_SPEC.md`. Coordinate approval-grant TTL with the remaining authorization-envelope lifetime (envelope default 180s; grant default 120s) and test delayed confirmations. Build270 only adds bounded waits; it does not authorize new tool categories.
## Latest verified build — Build270
Build270 1.10.224 / code270 passed GitHub Actions run #1048. Full and Lite each passed 478 tests / 87 suites with zero failures/errors/skips. CodeQL passed; Android Lint completed. Both debug APKs and supporting artifacts were uploaded and verified in Dropbox. See `BUILD270_TEST_REPORT.md`.

## Active feature — Build271
Branch `feature/build271-semantic-tool-loop-guard`, target 1.10.225 / code271. It adds semantic duplicate tool-call loop detection without persisting raw arguments or changing permissions. CI verification is pending. Build271 owner approval UI remains a separate prerequisite before consequential tools are enabled.
## Active Build272 — Owner-controlled task inbox
Branch `feature/build272-owner-task-inbox`, target 1.10.226 / code272. Connects the existing encrypted AgentJobStore and WorkManager wake-only worker to the Tasks screen. Owner can queue a request, review it in chat, cancel eligible records and remove terminal records. Background worker does not execute models or tools. CI pending; physical-device acceptance required.
Build272 also adds a process-scoped job recovery guard: stale READY/RUNNING records become NEEDS_REVIEW on first owner inbox access after restart; a regression test ensures recovery runs only once per process.
## Build271 verified
Run #1052 passed Full/Lite 480 tests each, CodeQL and Lint. Four artifacts independently verified in Dropbox. Full APK SHA-256 `0e4fa57bebf290da809310cc02d9b8e8d03d2cf06571a6f2171ac7b629381e03`; Lite SHA-256 `f26639c27d91a455917580f96e6295b6af89ffefee04f21f2c9f598403584954`.

## Build272 CI
Run #1061 has passed the Build272 source patcher and dedicated validator. Full/Lite build and unit tests are pending.
## Branch integration warning
Main still identifies Build241. GitHub reports main and the Build270 feature line as diverged (1,566 ahead / 76 behind). Build271 and Build272 are isolated branches; neither is integrated into main. After Build272 passes, create a cumulative Build273 integration branch from verified Build272 and port only Build271's source patch/tests. Audit main-only commits separately. No direct merge or release without owner approval. Full plan: `docs/NOUS_BRANCH_INTEGRATION_PLAN_2026-12-06.md`.

## December 6, 2026 — New handoff snapshot
- Build271 and Build272 are individually CI-green (runs #1052 and #1061).
- Build273 full CI passed run #1067. A follow-up hardening run #1075 is active after changing JSON import insertion to tolerate BOM/spacing/package variations.
- Build274 initial CI passed run #1066; corrected Full/Lite dependency comparison is running in #1073. Full/Lite debug APK sizes are 48,889,001 and 26,075,119 bytes; the 21.64 MiB LiteRT-LM JNI library explains nearly all of the size difference.
- Build275 TTL patch/validator passed; run #1070 is at lint.
- Build276 adaptive Signal Loom patch and validator passed; run #1071 is at Full/Lite build and unit tests. Target 1.10.230/code276.
- Figma file key `hTohsme2uru1kP5M3vDXxP`: expanded workspace frame `9:48`; approval sample frame `10:55`, card `10:65`.
- Build277 research: `docs/NOUS_BUILD277_OWNER_APPROVAL_REVIEW_RESEARCH_2026-12-06.md`. Owner approval UI remains a proposal. Runtime still registers only READ_ONLY tools and passes a null approval requester; do not enable consequential actions.
- Full handoff: `docs/NOUS_HANDOFF_NEXT_CHAT_2026-12-06_BUILD276.md`.
- Keep branches isolated; no main merge, release signing, Dropbox OAuth secrets, paid provider activation or external-write tools without separate owner authorization.

## Build275 final verification update
Build275 run #1070 (ID `47596668920`) is fully green. Full/Lite APKs, unit tests, CodeQL, Android Lint and packaging passed. The new approval grant TTL regression tests passed 6/6 in both flavors. This fixes a delayed-confirmation expiry edge case; it does not enable external actions.
At the latest poll, Build273 #1075, Build274 #1073 and Build276 #1071 had reached Full/Lite build and test stages, with no failures reported yet.
