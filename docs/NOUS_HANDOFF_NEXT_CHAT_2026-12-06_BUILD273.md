# NOUS — Next Chat Handoff (December 6, 2026)
**Repository:** https://github.com/rjmjr69/Nous  
**Active branch:** `feature/build273-pollinations-quest-only-guard`  
**Current verified feature builds:** Build271 and Build272  
**Do not merge to main. Do not release-sign.**

## Executive summary
NOUS is a substantial Android assistant project with provider routing, OpenRouter tool-call groundwork, owner-controlled agent runtime, encrypted job storage, Full/Lite packaging, Penpot read-only inspection foundations, and CI build/diagnostics automation. It is not yet a finished universal assistant. Engineering estimate: about 65–70% toward a dependable first usable release; planning range about 6–10 weeks assuming continued parallel development and timely owner/device acceptance. This is a subjective engineering estimate, not a measured completion metric.

The goal for the next chat is to keep progressing on multiple independent workstreams. Do not block every feature on one external service, one OAuth setup, or a device test. Maintain isolated branches, validate each, and integrate only after compatibility checks.

## Verified milestones
### Build270 — verified baseline
- NOUS 1.10.224 / versionCode 270.
- GitHub Actions run #1048 passed: Full and Lite each 478 tests / 87 suites, zero failures/errors/skips; CodeQL and Android Lint completed.
- Full debug APK 48,889,001 bytes; Lite debug APK 26,075,115 bytes; Lite saves 22,813,886 bytes (~46.7%).
- Four Build270 artifacts were transferred through the existing connected Dropbox integration and verified by exact names and sizes.
- Dropbox prevention policy: see below and `docs/NOUS_DROPBOX_BACKUP_PREVENTION_POLICY_2026-12-06.md`.

### Build271 — verified feature branch
- Branch: `feature/build271-semantic-tool-loop-guard`.
- Target 1.10.225 / code271.
- Run #1052 / ID 47594612314 passed end-to-end: source patch/validator, Full/Lite build and unit tests, CodeQL, Android Lint, APK packaging.
- Adds bounded ephemeral SHA-256 semantic duplicate-call detection across tool-call rounds; raw arguments are not retained by the detector.
- No new permissions or automatic provider switching.
- Run: https://github.com/rjmjr69/Nous/actions/runs/47594612314

### Build272 — verified feature branch
- Branch: `feature/build272-owner-task-inbox`.
- Target 1.10.226 / code272.
- Run #1061 / ID 47595247036 passed end-to-end: patch/validator, Full/Lite build and unit tests, CodeQL, Android Lint, APK packaging.
- Connects existing encrypted AgentJobStore and WorkManager wake-only worker to Tasks screen.
- Owner can queue, review in chat, cancel or remove eligible items. Review fills the composer only; it does not send.
- WorkManager only wakes the inbox; it never invokes a model or tool. Process-death recovery requires owner review.
- Artifacts: Full/Lite APK bundle 15963994602; source 15964203343; diagnostics 15964517575; source archive 15963634328. GitHub artifact expiry Jan 5, 2027.
- Run: https://github.com/rjmjr69/Nous/actions/runs/47595247036

### Build273 — current Pollinations billing guard
- Branch: `feature/build273-pollinations-quest-only-guard`.
- Target 1.10.227 / code273, based on Build270; not yet integrated with Build271/272.
- Research found Pollinations is prepaid; a normal secret key can spend paid balance when Quest credits are insufficient. Quest-only key restrictions are the intended safeguard for Free Only.
- First CI run #1062 failed because the patcher had a malformed Python string. That was fixed.
- Run #1063 applied the source patch but validator found missing `JSONObject` import. That was fixed in commit `37b9c23732`.
- Current CI run #1064 / ID 47596183302 must be checked first. Do not claim Build273 compile/tests passed until a green full run.
- Research docs: https://gen.pollinations.ai/docs and https://gen.pollinations.ai/

## Dropbox: permanent incident prevention
The earlier outage was caused by conflating the existing connected ChatGPT Dropbox integration with a separate GitHub Actions developer-app OAuth uploader. The original connection still worked; the later refresh-token path failed with `invalid_grant`. Build235 did not use an Actions uploader. Build269 backup was recovered via the existing connected Dropbox integration.

**Required process:** CI build/test/package → retain GitHub artifacts → transfer through existing connected Dropbox integration → start fresh folder listings → verify exact filenames, destinations and byte sizes → update roadmap/handoff. A successful CI run alone is never proof of Dropbox backup.

Do not ask the owner to create a Dropbox developer app, hunt for Teams/OAuth settings, or paste tokens for this backup route. Do not reintroduce developer-app secrets into the connector workflow. Fully unattended API sync would be a separate owner-approved project with least-privilege auth, secure secret storage and tested fallback. If Dropbox transfer is pending, say so clearly and retain GitHub artifacts.

## Size and modularity are mandatory
- Build270 baseline: Full debug APK 48.89 MB; Lite 26.08 MB. Lite saves ~46.7%.
- Build271/272 measured roughly the same. They are debug APKs, not optimized release download sizes.
- New canonical policy: `docs/NOUS_APP_SIZE_AND_MODULAR_DELIVERY_POLICY_2026-12-06.md`.
- Prefer Android platform APIs, existing dependencies and small shared HTTP adapters. Keep model inference remote unless the user explicitly chooses a Full/local-runtime profile.
- Do not add SDKs just to access a small feature; avoid duplicate HTTP/JSON/image/crypto/coroutines stacks. Audit transitive dependencies.
- Release-only R8 + resource shrinking must be verified against the actual AGP version and tested for reflection/serialization.
- Compress assets (WebP/vector where appropriate), remove unused resources, and measure APK/AAB/DEX/native libs.
- Evaluate App Bundles and Play Feature Delivery for genuinely optional heavy features.
- Do not download and execute arbitrary DEX/JAR/native code from external servers. Android security guidance discourages it and Play policy restricts it.
- Keep Lite free of local inference native binaries.

## Current research-backed next workstreams
1. **Build273 Pollinations safeguard:** complete CI, confirm the exact account-key response field and key restriction semantics against current Pollinations docs, test chat + image routes, verify fail-closed behavior and 402 handling. Do not assume a Quest-only flag field without source/docs evidence.
2. **Build274 integration candidate:** after Build273 is verified, build an integration branch from Build270 and reapply/merge Build271, Build272, Build273 in controlled order; resolve version numbers and test the combined stack. Do not merge to main.
3. **OpenRouter reliability:** continue provider catalog and supported_parameters handling, exact model IDs, tool-loop bounds, route metadata and diagnostics. Keep provider/model pinned during a tool transcript unless explicit safe policy says otherwise.
4. **Agent owner approval UX:** current tools are read-only/fail-closed. Before enabling write/destructive/financial tools, implement exact-action approval UI and fix grant/envelope TTL coordination (180s envelope vs 120s grant defaults). Never enable consequential actions until owner approval UX and tests are done.
5. **Living Interface:** keep Signal Loom adaptive GUI in pre-design until owner approves production UI. Context-responsive, owner-directed, reversible; never hide owner/security/paid-provider/backup controls.
6. **Image generation:** test Pollinations after billing guard; verify actual image bytes and display path, not placeholder success. Continue a fallback research track independent of Build273.
7. **Size audit:** add dependency graph and APK Analyzer breakdown to CI; test release optimization separately from debug builds. No broad dependency additions.

## Owner/device gates
- Owner must test the new task inbox on Android (queue, app restart, cancel, review in chat, guest isolation).
- Pollinations owner reconnection may be required only if the existing key is not Quest-only; never request the secret in chat. User must approve the key's Quest Pollen only consent scope.
- Penpot live-tab acceptance remains owner-gated; read-only bounded operation only.
- Device acceptance and release signing are not claimed.
- No merges to main, no production UI implementation, no release signing, no publishing, no paid-provider use without explicit authorization.

## Working style
User works primarily from Android phone and expects parallel workstreams, detailed research, meaningful milestone reports, and documents updated. Do not ask repetitive questions or make the user perform developer-console tasks unless truly unavoidable. Continue coding while waiting on external acceptance. Ask for owner assistance only for a real device/consent action or an explicit product decision.

## Additional parallel workstream — Build274 size audit
- Branch: `chore/build274-size-audit`, based on verified Build270 commit `317db74dfc8530e327a86b84cdb518ea0959f7b7`.
- CI-only diagnostics; no app source, dependency, permission or version changes.
- Adds Full/Lite Gradle runtime dependency graph capture and a Python standard-library comparison report. Existing APK size report remains the source for packaged-size measurements.
- Current run #1066 / ID 47596313751 is running; recheck before claiming the audit passed.
- Design note: `docs/NOUS_BUILD274_SIZE_AUDIT.md`.

## Pollinations research clarification
- Current Pollinations API docs specify `GET /account/key` returns a top-level `questPollenOnly` boolean, in addition to validity, type, expiry, permissions and budget. This field means the key spends only Quest balance and never paid balance. See https://gen.pollinations.ai/docs and the current endpoint schema: https://skmtc.dev/pollinations/apis/pollinations-api/docs/account/key/get
- Pollinations docs also state Quest-only keys stop when Quest balance is exhausted and cannot use paid-only models. A 402 `QUEST_POLLEN_ONLY` response is therefore an expected safeguard signal, not a reason to retry through a paid provider.
- Pollinations mobile/browser apps should use the Pollinations Pay BYOP OAuth authorization-code flow with PKCE or supported device flow: the `pk_` App Key identifies the app but does not authenticate generation requests; the user authorizes a scoped `sk_` secret key. Keep that credential protected and out of logs. See https://gen.pollinations.ai/docs.
- `GET /account/key` is an authenticated account operation. Pollinations documents a shared account allowance of 120 account operations per 60 seconds; Build273 checks the key before each request and fails closed on verification failure. Monitor 429 behavior and consider a safe bounded throttle without weakening the paid-balance guarantee.
## Additional parallel workstream — Build275 approval TTL coordination
- Branch: `feature/build275-approval-ttl-coordination`, target 1.10.228 / code275, based on verified Build270.
- Fixes the documented mismatch between 180-second authorization envelopes and 120-second approval grants. A delayed owner confirmation now clamps the one-time grant to the remaining envelope lifetime using one monotonic-clock reading.
- If less than one second remains, it rejects the approval and requires a fresh request; it never extends the envelope.
- Two regression tests cover delayed clamping and near-expiry rejection.
- Runtime remains read-only/fail-closed. No approval UI or consequential tool is enabled.
- CI run #1068 / ID 47596522360 is in progress; recheck before claiming validation.
## APK size investigation — concrete findings
Build272 diagnostics artifact `15964517575` was downloaded and its APK Analyzer reports inspected:
- Full debug 48,905,385 bytes. DEX 23.10 MiB (49.6%); native libraries 21.65 MiB (46.5%); resources 1.77 MiB; assets 0.05 MiB.
- Lite debug 26,091,499 bytes. DEX 23.00 MiB (92.5%); resources 1.77 MiB; assets 0.05 MiB; native libraries 0.01 MiB.
- The Full-only `liblitertlm_jni.so` is 21.64 MiB and explains almost all the Full/Lite size delta. Lite correctly excludes it.
- Both variants retain about 23 MiB of compressed DEX. Further savings need R8/dependency/DEX analysis, not just image compression.
- Existing release build configuration already enables `isMinifyEnabled=true` and `isShrinkResources=true`; debug artifacts do not show how much release shrinking saves. Build274 dependency graph capture and a separate unsigned optimized-release/AAB measurement are the next steps. Do not use production signing for size experiments.
- Detailed policy: `docs/NOUS_APP_SIZE_AND_MODULAR_DELIVERY_POLICY_2026-12-06.md`.

