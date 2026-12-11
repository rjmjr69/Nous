# NOUS Project Map — December 11, 2026

## Product architecture
NOUS is a native Kotlin/Jetpack Compose Android assistant with a ChatGPT-like conversation interface and an owner-controlled task execution engine.

- **Conversation/UI:** Chat surface, adaptive navigation, Signal Loom Work Center, Tasks screen, provider/model settings, image generation and diagnostics.
- **Provider layer:** Gemini, OpenRouter and compatible providers; catalogs, capability/price metadata, streaming/tool calls, quota-aware routing and actual provider attribution.
- **Privacy/routing:** Free Only provider allowlists, zero-price caps, explicit paid authorization, OpenRouter strict request privacy and safe diagnostics.
- **Agent execution:** Host-owned plans, exact-action approval, idempotency journal, pre-dispatch policy checks, independent result verification, provenance and owner review for unknown outcomes.
- **Secure storage:** SecureKeyVault, Android Keystore-backed AEAD, encrypted DataStore checkpoints/journal and owner/guest data isolation.
- **Integrations:** Penpot remote MCP OAuth/PKCE, encrypted token storage, explicit tab-session verification/selection and five bounded read-only inspection operations are on main.
- **Image generation:** Pollinations device authorization, Quest-only key policy, live model catalog, MIME/output validation and credential-safe diagnostics.

## Mainline truth
Main is Build305 / 1.10.292 / code305 at `3a0ebf814a9b633072a39132e47e5adbdfaa4eda`. PR #54 merged. Build305 push #1921 and later exact-head PR #1938 passed. No Build306–330 feature PR is merged.

## Agent/security
- #69 Build318 — clean-mainline dispatch, Tasks shortcut and owner outcome review; PR #2116 passed.
- #70 Build319 — external/derived provenance acknowledgement; PR #2171 passed.
- #72 Build320 — strict privacy on actual OpenRouter requests; code PR #2173 passed.
- #74 Build321 — host-controlled Android process-death no-replay proof; host push #65 failed before app test during APK installation (emulator StorageManagerService/PackageManagerInternal NPE); host PR #67 remains in progress; Android PR #2361 passed Full/Lite, Lint and APK assembly. No pass claimed.
- #81 Build328 — DataStore journal corruption fail-closed; push #2332 / PR #2333 passed.

## GUI
- #75 Build322 — compact-phone Tasks history; #2226/#2227 passed.
- #76 Build323 — adaptive Work Center breakpoints; #2234/#2235 passed.
- #77 Build324 — accessibility semantics; #2254 passed.
- #80 Build327 — width/font/compact-window regression tests; #2328/#2329 passed.
- #82 Build329 — compact-height owner-attention priority; #2355/#2356 passed; documentation-only refresh PR #2370 is queued.

## Providers
- #78 Build325 — cache-aware OpenRouter Fastest; #2278/#2279/#2291 passed.
- #79 Build326 — Pollinations sk_ redaction; #2264 passed.

## Penpot
- #83 Build330 — manifest pin consistency and OAuth-first setup clarity; PR #2359 passed; push #2358 remains in progress on earlier code commit.
- Main already contains OAuth/PKCE, encrypted token store, explicit tab selection, five bounded read-only commands and raw model execute_code blocking.
- Owner-device OAuth/tab/read/write-denial/revoke acceptance remains outstanding.

## Integration topology
- Agent/security: #69 → #70 → #72 → #74.
- GUI: #75/#76 siblings from #69; #77 → #80 → #82.
- Providers: #78/#79 siblings from #72.
- Journal corruption: #81 stacked on #74.
- Penpot: #83 based on main.
- Docs: #56 documentation-only, based on main.
- Earlier #55–68 are historical/intermediate; do not merge blindly.

## Backup/restore
- Main Build305 includes authenticated V4 encrypted system backup, legacy V2/V3 import, destination-key re-encryption, preference allowlists, secret exclusions from preference import, and transactional rollback journal.
- Build331 PR #84 adds consistency checks for authenticated V4 manifest product/type metadata. Push #2375 in progress; PR #2376 pending.
- Restore transaction journals remain in `noBackupFilesDir`; they are device-local recovery state, not portable backup content.

## Safety boundaries
Build305 journal alone is not proof of remote at-most-once effects. Build321 process-death proof remains pending. WorkManager is not an autonomous agent runner. Unknown external outcomes remain owner-review-only. Paid providers are never activated automatically. No secret logging, release signing, distribution or feature merge without owner authorization.
