## Build267 — install readiness check

A second Android feature branch, `feature/build267-penpot-install-readiness`, adds an owner-invoked check that verifies the public read-only bridge manifest and both static assets, including exact permissions and pinned host. It uses no Penpot key and does not connect to a design file. The Build267 patcher/validator and Full/Lite APK compilation/unit tests passed in workflow #1003. CodeQL is running; Lint/artifact upload pending.

---

## Current restart — Build266 (December 5, 2026)

Development has restarted on the isolated branch `feature/build266-penpot-connection-health`. Build265 is already verified; workflow #989 succeeded and uploaded Full/Lite debug APKs plus source and diagnostics artifacts. Build266 is the next Android feature and is not yet verified.

Penpot connection failures now have a documented recovery matrix. OAuth success and a successful MCP transport do not prove that the browser plugin tab is ready. Build266 adds safe diagnoses for known version mismatch, tab readiness, browser suspension, origin, timeout, session replacement and authentication failures.

**No GitHub Pages setup is needed.** Build267 copies a manifest URL pinned to an immutable raw GitHub commit and checks CORS for the manifest and both assets. Do not paste the Penpot MCP key into ChatGPT, issues or screenshots.

Start with `docs/NOUS_MASTER_HANDOFF.md`, then the Build266 research report.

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

## December 5, 2026 — Build260 Penpot session lifecycle foundation

- **Branch:** `feature/build260-penpot-session-registry`; base is the exact successful Build259 CI head `8cb7c369ace7c483db74c3daba8ebc6ae9c4ef3c`; target NOUS 1.10.214 / versionCode 260.
- Adds an in-memory, bounded Penpot session registry, explicit owner selection, per-tab session state and reconnect/authentication distinctions. No implicit target selection or cross-session fallback.
- Patcher, validator, Full/Lite build and tests, CodeQL, Lint and artifact packaging all completed successfully in workflow #921. See the verified Build260 report above.
- Build259 is verified: workflow #920 passed Android build/unit tests, CodeQL, Android Lint and Full/Lite debug APK packaging. [Run #920](https://github.com/rjmjr69/Nous/actions/runs/47499247401).
- New research correction: Penpot's tool reference says deep design reads and mutations both use `execute_code`; it accepts a Penpot `sessionId` argument. NOUS will never expose raw model-authored JavaScript. A future typed host-owned read adapter must construct fixed reviewed templates and serialize validated arguments. See `docs/NOUS_PENPOT_SAFE_READ_ONLY_EXECUTION_DESIGN_2026-12-05.md`.
- No live Penpot session discovery, OAuth exchange, token persistence, design read/write, or device acceptance is included in Build260. Build261 metadata discovery passed CI. Build262 implements the OAuth callback/token vault; Build263 adds explicit session verification and owner selection.

---

## December 5, 2026 — Build259 parser correction and CI rerun

- Build259's first two CI attempts (#913 and #914) stopped at the source validator due to a Python quoting/syntax defect in the validator itself; they did not reach Kotlin compilation. The validator was repaired and its quote-detection expression now matches the actual Kotlin source syntax.
- During manual source review, found and corrected a separate parser cursor defect: after recognizing a comma-separated Bearer parameter, the parser advanced beyond the next parameter name. It now resumes at the parameter name so `resource_metadata` and `scope` are parsed rather than silently skipped. Existing tests cover quoted commas, multiple parameters, mixed Basic/Bearer challenges and unsafe metadata rejection.
- Runs #915–#919 were superseded or cancelled during validator/parser correction. **Run #920 succeeded** on commit `8cb7c369ace7c483db74c3daba8ebc6ae9c4ef3c`; Android build/unit tests passed, CodeQL and Android Lint completed, and Full/Lite debug APK plus source/diagnostic artifacts were uploaded. Live Penpot OAuth and physical-device acceptance remain outstanding.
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

## Latest integration work — Build257 generic MCP client

- Branch: `feature/build257-generic-mcp-sdk-client`; target 1.10.211 / code 257; based on Build255.
- Upgrade NOUS's existing generic MCP connector with the official Kotlin SDK. Do not add a separate Penpot-only MCP transport.
- Context7 read-only docs flow is resolve-library → query-docs. Penpot profile is overview-first and read-only; raw `execute_code` and all generic MCP writes remain blocked until typed, exact-argument approvals are implemented.
- SDK 0.16.0 supports MCP through 2025-11-25 only; Penpot's legacy compatibility path needs live validation. OAuth and GUI are not in Build257.
- Build257 CI is pending manual dispatch on this branch. Read `docs/NOUS_MCP_GENERIC_CONNECTOR_RESEARCH_BUILD257_2026-12-05.md`.
- Build256 corrected run #884 passed Android build/unit tests and CodeQL; lint and artifact uploads passed; Full debug APK 46.50 MiB, Lite debug APK 24.74 MiB. Debug artifacts only. Build255 run #878 still needs verification.

---

## Latest security build — Build255 (December 5, 2026)

- Branch feature/build255-encrypted-owner-memory-conversations; target 1.10.209 / versionCode 255.
- Patch application passed; run #873 exposed a validator failure in portable-memory backup patch persistence. The patcher is corrected and run #878 is pending. Gradle/unit tests and remaining CI stages are not yet verified. See docs/NOUS_RESEARCH_REPORT_BUILD255_ENCRYPTED_OWNER_MEMORY_CONVERSATIONS_2026-12-05.md.
- Do not duplicate Research Workspace/agent-job encryption. Build255 encrypts the separate memory and conversation stores using existing SecureKeyVault primitives.
- Continue source-level audit of provider-key hydration before owner unlock; this is a separate residual risk.
- Penpot updates are in the existing hosted MCP runbook; no new GUI code or plugin runtime should be written before evaluating the existing Penpot plugin/MCP APIs.

---

## Latest security workstream — December 4, 2026

- Build254 Scorecard workflow is isolated on feature/build254-openssf-scorecard; CI-only, no app version bump. Review docs/NOUS_RESEARCH_REPORT_BUILD254_OPENSSF_SCORECARD_2026-12-04.md before any merge. No default-branch Scorecard result exists yet.
- Read docs/NOUS_RESEARCH_STANDARDS.md and docs/NOUS_SECURITY_REVIEW_CHECKLIST.md before new implementation.
- Penpot: prefer hosted OAuth MCP through a compatible client; this ChatGPT mobile session cannot attach that MCP directly. Keep using native .penpot export/import bridge for this conversation.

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

# NOUS current project state — 2026-12-04

**Latest CI-verified feature build:** Build229 / NOUS 1.10.183 / versionCode 229, run [#653](https://github.com/rjmjr69/Nous/actions/runs/47269269886) passed source validation, Kotlin/Android build, unit tests, CodeQL, Android Lint and artifact uploads. APK is a debug build (46,110,710 bytes); device acceptance pending.

## Active parallel workstreams

- **Build226 — OpenRouter endpoint routing:** branch `feature/build226-openrouter-endpoint-routing`, run #677 active after fixing duplicate catalog insertion and endpoint-tagged test fixtures. Verify compile, tests and actual endpoint allowlist behavior before calling it complete.
- **Build230 — least-privilege capability necessity:** branch `feature/build230-permission-necessity`, run #660 passed CI; physical-device acceptance remains pending.
- **Build230 GUI design:** branch `feature/build230-adaptive-expressive-interface-design`, design-only. Figma mockups: https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP/NOUS-GUI-Concept-Studies. Research and design rules: `docs/NOUS_GUI_ADAPTIVE_EXPERIENCE_CONCEPT.md` and `docs/NOUS_RESEARCH_REPORT_ADAPTIVE_GUI_2026-12-04.md`. No production UI changes.
- **Build231 — portable encrypted Research Workspace backup:** branch `feature/build231-encrypted-workspace-backup-portability`, run #667 had 13 Robolectric tests blocked by Maven Central HTTP 429; run #694 is active after configuring a test-only GCS mirror. Integrates Build228 encryption into the Build229 line and re-encrypts the workspace with the destination device's Keystore key during restore.
- **Build206 capability manager:** run #643 passed; capability gap analysis still needs safe task-intake integration.
- **Build227 provenance:** run #613 passed.
- **Build228 encrypted workspace:** run #623 passed on its own branch; portable export/import and physical-device Keystore tests were outstanding and are addressed by Build231 source work.

## Owner priorities / invariants

- Free-first and local-first; paid API use requires explicit owner authorization.
- Adaptive shortcuts and layout may learn stable habits but never create action permission or owner approval.
- AI add-ons cannot approve themselves, access owner credentials or modify the host authorization reference monitor.
- Keep Android app lightweight. Preserve familiar ChatGPT-like chat, response-only pinch zoom, disappearing empty-state greeting and readable persistent tips.
- No mood inference from face, voice, biometrics or message sentiment. Expressive icon/pulse states are optional metaphors for NOUS app activity, not human feelings or a physiological heartbeat.

Read `docs/NOUS_RESEARCH_STANDARDS.md` before research and `docs/NOUS_MASTER_HANDOFF.md` before making changes. Never assume parallel feature branches are integrated.


# NOUS current project state — 2026-12-03

**Latest verified APK:** NOUS 1.10.168 / Build214 (versionCode 214), GitHub Actions run #463 — 48 suites / 194 tests, zero failures/errors/skips. APK SHA-256: `92dea4f805e034cf579d9848aac98bf373a19be44c2a4d80b271555fb97d7b89`. Debug build; phone acceptance remains pending.

**Build215 active:** branch `feature/build215-tool-loop-coordinator`, target 1.10.169 / code 215. Run #568 completed successfully with 213 unit tests, CodeQL and advisory Android Lint. Scope includes the OpenRouter read-only tool-loop coordinator, exact tool allowlisting, owner/guest/session checks, reasoning transcript integrity, exact model pinning, bounded outputs, cancellation and WebView/backup hardening.

**Build216 active in parallel:** branch `feature/build216-free-only-security-hardening`, target 1.10.170 / code 216. Run #578 passed source validation, APK compilation, 216 unit tests, CodeQL, advisory Android Lint and artifact upload. Debug APK SHA-256 `9a3da1159e2485d711e6a264801aa9ef1a35cfadce99d2422fa8c2c8e6f1263d`. See [Build216 security hardening](NOUS_BUILD216_FREE_ONLY_DNS_HARDENING.md).

**CodeRabbit review scope:** completed PR #5 review covered 11 changed workflow/patcher/documentation files, not the extracted Kotlin application source. PR #4's review attempt failed after that docs-only PR was closed. CodeRabbit's GitHub App permissions are not verified as read-only; do not enable Autofix or Contents write. Independent source review and CodeQL/Android Lint CI work continue. See [Quality Engineering & Security Roadmap](NOUS_QUALITY_ENGINEERING_ROADMAP.md).

**Owner action:** none is required for CI. The CodeRabbit permission screenshot is the only outstanding security-settings check; it does not block development. Phone-side install and acceptance will be requested only after a successful APK and artifact are independently verified.

---



## Current active engineering documents
- [Research & Engineering Workspace design](NOUS_RESEARCH_WORKSPACE_DESIGN.md) — Build207 scope, local data model, backup behavior, limitations and acceptance criteria.
- [Capability engineering design](NOUS_CAPABILITY_ENGINEERING_DESIGN.md) — safe capability discovery and controlled self-development.

As of 2026-12-02, Build205 and Build206 have successful CI/APK outputs; Build207 is the active feature branch. Always re-check the live Actions run and artifact state before claiming completion.


- [Google Workspace integration research](NOUS_GOOGLE_INTEGRATION_RESEARCH.md) — existing-code audit, Android authorization approach, Gmail/Drive scopes and owner setup requirements.


Latest verified CI build: Build207 / 1.10.161, run #425, 172 tests passed. Phone acceptance is pending. See NOUS_MASTER_HANDOFF.md for the install/test checklist and NOUS_RESEARCH_WORKSPACE_DESIGN.md for the feature boundary.


## Current active milestone — Build208
- [Research Source Intelligence design](NOUS_RESEARCH_SOURCE_INTELLIGENCE_DESIGN.md) — user-triggered source capture, provenance, redirect/response limits, migration and evidence-state semantics.
- [ChatGPT Dots capability research](NOUS_CHATGPT_DOTS_RESEARCH.md) — OpenAI's December 2 agent capabilities translated into NOUS product and architecture priorities.

Current branch: `feature/build208-research-source-intelligence`. Latest verified APK remains Build207 / 1.10.161 / run #425. Build208 awaits GitHub Actions compile/test/APK verification; phone acceptance remains pending.


- [Persistent agent jobs research](NOUS_PERSISTENT_AGENT_JOBS_RESEARCH.md) — audit of existing WorkManager heartbeat, task executor, approval grants and Build209 durable job/activity-center design.


## Latest verified milestone — Build208
- [Build208 Research Source Intelligence](NOUS_RESEARCH_SOURCE_INTELLIGENCE_DESIGN.md) — CI-verified source capture, provenance and migration.
- [ChatGPT Dots capability research](NOUS_CHATGPT_DOTS_RESEARCH.md) — persistent agent patterns and NOUS adaptation.
- [Persistent Agent Jobs research](NOUS_PERSISTENT_AGENT_JOBS_RESEARCH.md) — existing WorkManager audit and Build209 design.

Latest verified APK: NOUS 1.10.162 / Build208, run #426, 42 suites / 175 tests passed, SHA-256 `f4af3226a9bfbcd3c70f8704be45e0c4949e461cb52850142215aa1879409801`. Phone acceptance pending; debug build only.


## Active development — Build209
- [OpenRouter client tool-calling design](NOUS_OPENROUTER_TOOL_CALLING_DESIGN.md) — protocol, model capability detection, streaming parser, security boundaries and Build210 runtime integration.
- Build209 CI run #427 is in progress. Latest verified APK remains Build208 / 1.10.162 / 175 tests passed.

## Current verified and active milestones — 2026-12-03
- Build211 / NOUS 1.10.165 is CI verified (run #448, 45 suites / 185 tests); owner phone API-key restore acceptance remains pending.
- Build212 / NOUS 1.10.166 is active on feature/build212-credential-restore-roundtrip; run #451 validates encrypted backup credential round-trip tests and linked-account read-back hardening.
- [OpenRouter runtime wiring audit](NOUS_OPENROUTER_RUNTIME_WIRING_AUDIT.md) — source-confirmed gap between protocol parsing and actual trusted tool execution; Build213 scope and safety acceptance gates.
- [Persistent agent jobs research](NOUS_PERSISTENT_AGENT_JOBS_RESEARCH.md) and [ChatGPT Dots capability research](NOUS_CHATGPT_DOTS_RESEARCH.md) — durable job/activity center and opt-in automation design.

Latest verified APK: Build211 / NOUS 1.10.165. Do not call Build212 complete until run #451 succeeds and the APK artifact is independently verified. PIN legacy first-unlock behavior is accepted by the owner.

## Latest verified and active milestones — 2026-12-03
- Build212 / NOUS 1.10.166 is CI verified: run #451, 46 suites / 187 tests, zero failures/errors/skips. APK SHA-256 821c832d18d4526df8f23b5fa002089b7c57c4a3bb51da7125a72127bedff51a. Owner phone restore acceptance is still pending.
- Build213 / target NOUS 1.10.167 is active on feature/build213-trusted-tool-runtime. It adds opaque owner-session IDs, strict tool schema generation and an app-owned runtime with two fixed read-only research tools. Run #455 is the current validation attempt.
- [Build213 implementation notes](NOUS_BUILD213_TRUSTED_TOOL_RUNTIME.md) — scope and explicit limitations.
- [OpenRouter runtime wiring audit](NOUS_OPENROUTER_RUNTIME_WIRING_AUDIT.md) — why provider protocol support alone is not end-to-end execution.
- [Persistent agent jobs research](NOUS_PERSISTENT_AGENT_JOBS_RESEARCH.md) and [ChatGPT Dots capability research](NOUS_CHATGPT_DOTS_RESEARCH.md) — durable job/activity center and opt-in automation design.

Latest verified APK remains Build212. Do not call Build213 complete until run #455 succeeds and its APK is independently verified. PIN legacy first-unlock behavior remains accepted.

### Build213 validation correction — 2026-12-03

Run #455 found one failed assertion in the new schema-builder test (the implementation sorts required field names; the test expected insertion order). The assertion was corrected. Run #456 was cancelled due to the CI branch concurrency policy; run #457 is the active retry: https://github.com/rjmjr69/Nous/actions/runs/47014268348. Build212 remains the latest verified APK until run #457 passes.

### Next implementation design

The Build214 end-to-end OpenRouter client tool-call loop is now specified in [NOUS_BUILD214_OPENROUTER_CHAT_TOOL_LOOP.md](NOUS_BUILD214_OPENROUTER_CHAT_TOOL_LOOP.md). It covers transcript roles, bounded tool rounds, owner/guest/session checks, strict validation, cancellation, visible progress, capability-aware routing and tests. Build213 CI must pass before implementation proceeds.

### Build213 verified — 2026-12-03

Build213 / NOUS 1.10.167 passed run #457: 47 suites / 190 tests, zero failures/errors/skips. APK size 45,996,106 bytes; SHA-256 `fa1461585ea654f416f0b5d9c47c3d7ff1c70661d7f6f1226863e4b2cba0ccc8`; artifact 15675078572. See [Build213 implementation notes](NOUS_BUILD213_TRUSTED_TOOL_RUNTIME.md). The next engineering milestone is Build214's bounded OpenRouter chat tool-call loop, specified in [Build214 design](NOUS_BUILD214_OPENROUTER_CHAT_TOOL_LOOP.md).

### Build214 implementation active

Build214 is now under development on `feature/build214-openrouter-chat-tool-loop`. It connects the OpenRouter client tool-call protocol to NOUS's owner-bound trusted read-only runtime, including transcript roles, capability-aware routing and bounded execution. First CI attempt: [run #458](https://github.com/rjmjr69/Nous/actions/runs/47015399637). Build213 remains the latest verified APK until Build214 CI passes.

### Build214 validation note

Initial run #458 failed at compile due to missing imports in the new Build214 code. The patcher was corrected; the latest queued validation is [run #462](https://github.com/rjmjr69/Nous/actions/runs/47015760111). Do not install any Build214 artifact until the latest run passes and its APK is verified.


## Quality engineering and security roadmap — 2026-12-03

- [NOUS Quality Engineering & Security Roadmap](NOUS_QUALITY_ENGINEERING_ROADMAP.md) — independent CodeRabbit/CodeQL review, Android Lint, dependency and SBOM checks, patch-script validation, security regression tests, and release gates. Includes NOUS-specific rules for paid-use consent, credential secrecy, owner/guest isolation and explicit approval of consequential actions.
- CodeRabbit integration is verified; use it on substantive PRs rather than creating more probe PRs.
- CodeQL and dependency scanning are planned after CI reliably exposes the actual extracted Kotlin/Gradle source. Do not claim ZIP-only repository scanning as source coverage.
- Current active implementation branch: `feature/build214-openrouter-chat-tool-loop`. Latest verified APK remains Build213 / NOUS 1.10.167 / run #457 (47 suites / 190 tests). Build214 run #462 failed Kotlin compilation; the CI log identifies malformed/misplaced imports and unresolved Build214 tool transcript/runtime symbols. Build214 must be repaired and pass the complete test/build gate before installation.
- The quality-roadmap documentation is staged on `feature/quality-engineering-roadmap`, based on the latest Build214 branch tip. It does not change application source or `main`.


## Latest verified milestone — Build214 (2026-12-03)

- **Latest CI-verified APK:** NOUS 1.10.168 / Build214 / versionCode 214.
- **Branch:** `feature/build214-openrouter-chat-tool-loop`.
- **Workflow:** [GitHub Actions run #463](https://github.com/rjmjr69/Nous/actions/runs/47036046238) — SUCCESS.
- **Tests:** 48 suites / 194 tests; zero failures, errors or skipped.
- **APK SHA-256:** `92dea4f805e034cf579d9848aac98bf373a19be44c2a4d80b271555fb97d7b89`.
- **APK artifact:** `15685443730`; diagnostics artifact `15685289122`; patched source artifact `15686094455`.
- **Development signer:** certificate fingerprint matches Build205–213.
- **Build214 feature notes:** [NOUS_BUILD214_OPENROUTER_CHAT_TOOL_LOOP.md](NOUS_BUILD214_OPENROUTER_CHAT_TOOL_LOOP.md).
- **Quality and security:** [NOUS_QUALITY_ENGINEERING_ROADMAP.md](NOUS_QUALITY_ENGINEERING_ROADMAP.md), now merged into this development branch and reviewed by CodeRabbit with no actionable comments.
- **Next owner action:** physical-device acceptance of the read-only OpenRouter tool loop, guest isolation, cancellation and ordinary provider fallback. Build214 is CI-verified, not yet phone-verified.
- **Next engineering work continues in parallel:** establish Android Lint/patch validation gates, prepare source-aware CodeQL/dependency scanning, and proceed with the durable Agent Job Center design. No paid services are authorized by the roadmap.

**Build217 integration:** `feature/build217-integrated-from-build216` is the current combined candidate. Run #579 passed Build214–217 patch validation, APK compilation, 222 unit tests, CodeQL, Android Lint and artifact packaging. APK SHA-256 `40a5318f8f72b871cff320be94fb9df4a67f2ec9a2a900906827adab8189dd04`.

## Build227 active security feature — December 4, 2026

Build227 is active on feature/build227-action-provenance-envelope, targeting NOUS 1.10.181 / code 227 from the verified Build225 baseline. It implements the first runtime Action Provenance and Authorization Envelope, including exact intent/target/destination/provenance/cost binding, verified-output provenance tracking and task-scoped cleanup.

- Status: docs/NOUS_BUILD227_STATUS.md
- Design: docs/NOUS_BUILD227_ACTION_PROVENANCE_DESIGN.md
- Changelog: BUILD227_CHANGELOG.md
- Targeted test report: BUILD227_TEST_REPORT.md

31 targeted local regression tests passed. GitHub Actions run #613 passed patch/validator, Kotlin/Android compilation, full unit-test task, CodeQL, Android Lint and APK generation. APK SHA-256: `b224f30315f1397443972ea538def0e583b2d3390876b1bae578b1f536a644cb`. Build227 is CI-verified, but not yet phone-tested; Dropbox archival remains pending.

Read docs/NOUS_RESEARCH_STANDARDS.md before every research or code task. The canonical copy is also on main so new chats and other branches can retrieve it.


## Persistent research standard and December 4 findings

Every future chat must read the canonical project-wide research standard: https://github.com/rjmjr69/Nous/blob/main/docs/NOUS_RESEARCH_STANDARDS.md. New primary research on mobile agent permission over-granting, accessibility-layer injection, screen-perception attacks, ADB shell injection and trajectory verification is documented at https://github.com/rjmjr69/Nous/blob/main/docs/NOUS_RESEARCH_REPORT_AGENT_SECURITY_AND_DEVICE_TRUST_2026-12-04.md. The report includes source limitations and community/field evidence.


## Build229 active design

Branch feature/build229-intent-observation-boundary, target 1.10.183 / code 229, based on verified Build227. Design-only at this stage; no runtime code or APK is claimed. Read docs/NOUS_BUILD229_INTENT_OBSERVATION_BOUNDARY_DESIGN.md, docs/NOUS_BUILD229_STATUS.md and BUILD229_TEST_PLAN.md. The canonical research standard and December 4 report are on main and linked from the design document.


## December 4, 2026 — active parallel workstreams

The current development state is tracked in [NOUS_HANDOFF_2026-12-04_ACTIVE_PARALLEL_WORKSTREAMS.md](NOUS_HANDOFF_2026-12-04_ACTIVE_PARALLEL_WORKSTREAMS.md). It records the Build236/237/238 branch heads, CI runs, research reports, remaining gates and strict branch-isolation rules. Read the linked research reports before changing architecture. No feature branch is approved for merge merely because CI passes.


## Build236 verification update — December 4, 2026

Build236 run #804 passed full CI on implementation commit `d2c767325fe088899b16ff78930a4d83c5ef2a83`: 61 suites / 313 tests / zero failures, errors or skips; CodeQL passed; advisory lint completed; debug APK/source/diagnostics uploaded. See `docs/NOUS_BUILD236_STATUS.md` for exact artifact IDs and SHA-256. Device acceptance and release signing remain pending.


## December 4, 2026 — current build status and new workstream

- Build236 run #804: full CI passed, 61 suites / 313 tests, CodeQL passed, APK/source/diagnostics uploaded.
- Build237 run #808: full CI passed, 64 suites / 306 tests, CodeQL and advisory lint passed. BYOK attestation now expires after 15 minutes; remote workspace BYOK configuration remains unobservable to an inference key.
- Build238 run #806: both variants passed 64 suites / 305 tests each; CodeQL/lint passed; Lite measured 24,076,432 bytes smaller. APK upload glob and latest BYOK TTL inheritance are being revalidated in run #816.
- Build239: new independent quota-intelligence workstream; account daily counter, persisted 20 RPM guard, HTTP/SSE account-vs-provider 429 classification, fail-closed stale quota. Run #814 is in progress.
- GUI review is documentation-only: `docs/NOUS_GUI_CONCEPT_REVIEW_2026-12-04.md`. MagicPath remains untouched.

See `docs/NOUS_HANDOFF_2026-12-04_ACTIVE_PARALLEL_WORKSTREAMS.md` for exact branch heads, CI links and owner/device gates.


## Latest CI update — December 4, 2026

Build238 run #816 passed: Full and Lite each 64 suites / 307 tests, CodeQL and advisory lint passed, and both APK artifacts were published. Lite is 24,076,432 bytes smaller (52.2%) and excludes `liblitertlm_jni.so`. Build239's latest run #827 has passed patcher/validator steps and is in Android build/test. See per-build status reports and the active handoff for artifact IDs and hashes.
The standalone bridge now has its own versioned safe-diagnostics build on `feature/penpot-bridge-diagnostics`. CI plugin workflow #19 passed and uploaded artifact 15955430541. GitHub Pages deployment was skipped, but Build267 now uses a pinned raw GitHub URL; Pages is optional.

Build266 workflow #1002 has passed its patchers/validators and Full/Lite APK build/unit-test step. CodeQL is running; Lint and APK uploads are still pending.


**No GitHub Pages setup is required for the current install path.** Build267 uses the public raw GitHub manifest pinned to a commit and checks the CORS headers on the manifest and both assets. If CORS fails, the app will show a specific fallback-host message; do not create a personal access token.


**Penpot owner acceptance after Build267:** open a design file → Plugin Manager → Load from URL → paste the manifest URL copied from NOUS. Confirm the permission prompt contains only workspace-scoped `user:read`, `content:read`, and `library:read`. Install/open the bridge, enter the MCP key only in its password field, click Connect, copy the session ID, and verify/select that exact session in NOUS. Keep the Penpot tab and plugin open. If the permission prompt shows any write/global/manage permission, cancel and report it.


**Latest Penpot status report:** `docs/NOUS_PENPOT_STATUS_REPORT_2026-12-05.md`.
