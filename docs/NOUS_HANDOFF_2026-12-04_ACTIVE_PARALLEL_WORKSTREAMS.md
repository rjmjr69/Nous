# NOUS Active Development Handoff — December 4, 2026

**Owner approval:** The owner explicitly approved creating and implementing Build236 as a new isolated branch.  
**Repository:** https://github.com/rjmjr69/Nous  
**Canonical start point:** `docs/NOUS_START_HERE.md`  
**Research authority:** `docs/NOUS_RESEARCH_STANDARDS.md`

## Parallel workstreams — one writer per branch

| Build | Branch | Current head | Latest CI evidence | Status |
|---|---|---|---|---|
| 236 | `feature/build236-integrated-security-backup-capability` | `6e43d19a2ad90b86345a123d9be80e027129769d` | Run #791 / `47341309235` in progress; prior #783 failed only at Robolectric SDK initialization | Integrated security, authenticated backup v4 and crash-recovery journal |
| 237 | `feature/build237-openrouter-universal-provider` | `bd71029b9d623fe1fe092a82024dc048c2056854` | Run #774 / `47339227393` passed: 301 tests / 63 suites, CodeQL and lint passed; BYOK gate code added after that run, not yet CI-verified | OpenRouter first-class provider; Free Only endpoint controls; BYOK gate pending CI |
| 238 | `feature/build238-optional-local-runtime` | `d77302b76f48c3f82e9d3cc15433f971937955b2` | Run #793 / `47341321881` in progress; earlier #781 found an orphaned comment after the source split | Separate Full and Lite APK flavors; LiteRT-LM dependency scoped to Full |

**Do not merge any of these branches simply because a CI run passes.** Compare branch bases and heads, inspect patch order, and replay the final patch set on a fresh verified source archive before proposing integration. No existing branch or other chat's work may be overwritten.

## Build236 — security, capability and backup recovery

- Integrates Build231 backup baseline, Build233 authenticated v4 envelope, Build230 exact-scope capability requirements, Build227 provenance, Build229 trusted intent and Build235 cost-aware capability planning.
- Capability grant, exact-action approval and paid-use authorization remain separate.
- UNKNOWN and PAID costs fail closed under Free Only; transient failure cannot silently escalate to broader or paid tools.
- New exports use PBKDF2-HMAC-SHA256 at 600,000 iterations; import parameters are bounded for compatibility.
- Multi-category restore uses an encrypted local rollback journal in `noBackupFilesDir`, durable commit marker, startup recovery, exact preference snapshots and pre-restore conversation-ID snapshot.
- Run #783 exposed a Robolectric test configuration mismatch (app targetSdk 37 vs Robolectric max API 35); the test is now pinned to API 35. Run #791 is the current validation.
- Research: `docs/NOUS_RESEARCH_REPORT_BUILD236_LEAST_PRIVILEGE_AND_TRANSACTIONAL_RESTORE_2026-12-04.md`.
- Status: `docs/NOUS_BUILD236_STATUS.md`.

## Build237 — OpenRouter first-class provider

- Endpoint catalog uses OpenRouter's model and per-model endpoint APIs.
- Free endpoint eligibility is fail-closed: all returned price fields must be parseable and zero; stale or unknown pricing does not qualify.
- Requests use deterministic `provider.order`, allowlist `provider.only`, disabled public fallback and zero `max_price`.
- Response metadata is used to report actual provider/model rather than assuming the request order was selected.
- Research found a separate BYOK cost path: an account's own provider key can be tried before shared OpenRouter capacity, and private endpoints may remain eligible even when public fallbacks are disabled.
- A default-off owner attestation is now in the Build237 patcher: it stores only a SHA-256 fingerprint of the current NOUS OpenRouter API key, requires confirmation that no BYOK key applies (or is restricted to exclude it), and blocks OpenRouter under Free Only until confirmed. Changing the API key invalidates the confirmation. Paid-use authorization remains separate.
- This gate is not yet CI-verified and must not be described as production-safe until tests pass.
- Research: `docs/NOUS_RESEARCH_REPORT_OPENROUTER_FREE_ENDPOINT_ROUTING_2026-12-04.md`.
- Status: `docs/NOUS_BUILD237_STATUS.md`.

## Build238 — optional local inference runtime

- APK inspection of Build237 found `liblitertlm_jni.so` at 22,692,856 bytes (uncompressed) in the 46,127,090-byte debug APK; no local model weights were bundled.
- Full flavor retains the current `com.aetherai.app` package and offline local inference.
- Lite flavor uses `com.aetherai.app.lite`, excludes LiteRT-LM, and can be installed side-by-side without sharing app data.
- The shared provider contract is runtime-neutral; flavor-specific `LocalEngineHolder` implementations isolate the native dependency.
- CI must build/test both variants, prove the Lite APK has no `liblitertlm_jni.so`, and demonstrate at least 15 MB actual APK savings.
- Build238 must also inherit the Build237 BYOK gate before any strict Free Only claim.
- Research: `docs/NOUS_RESEARCH_REPORT_OPTIONAL_LOCAL_RUNTIME_PACKAGING_2026-12-04.md`.
- Status: `docs/NOUS_BUILD238_OPTIONAL_LOCAL_RUNTIME_STATUS.md`.

## Separate GUI workstream

The adaptive GUI MagicPath board remains a research/mockup option only. No production GUI code was changed as part of Builds236–238. Keep the existing board and design concepts isolated; do not silently apply a redesign. The board is at https://www.magicpath.ai/files/479465882926596096.

## Research requirements

Follow `docs/NOUS_RESEARCH_STANDARDS.md`: primary university/lab and peer-reviewed sources, standards/government documents, original APIs/source code, exact citations and concrete NOUS design consequences. Use Context7 for version-sensitive library/API work. Distinguish peer-reviewed work from arXiv preprints and vendor material. Do not treat prompt-only defenses as security boundaries.

## Remaining owner/device gates

1. **Build236:** physical restore/rollback test, process-death interruption, Keystore invalidation behavior and PBKDF2 timing.
2. **Build237:** owner must inspect OpenRouter BYOK settings and confirm no BYOK key can apply to the NOUS API key (or restrict BYOK to exclude it) before enabling the confirmation. Do not ask for or store an OpenRouter management key just to enable ordinary inference.
3. **Build238:** install Full and Lite side-by-side; verify Full offline inference, Lite cloud routing, clear local-runtime-unavailable behavior, separate data directories and independent uninstall.
4. Confirm debug APK installation only after verifying artifact hashes. Debug APKs are not release-signed and are not device-tested until physical acceptance.

## Global invariants

- Never use paid providers automatically; explicit owner authorization required.
- Do not expose arbitrary shell/command execution to the model.
- Untrusted web/app/accessibility/notification/screenshot content never overrides owner intent.
- Verify actual outcomes before claiming completion.
- Keep each branch isolated, maintain exact commit/CI/artifact provenance, and never claim tests or device checks that did not run.
- Keep NOUS lightweight, free-first, modular and owner-controlled.


## Build236 final CI update — December 4, 2026

Run #804 (`47428809360`) completed successfully on implementation commit `d2c767325fe088899b16ff78930a4d83c5ef2a83`: 61 suites / 313 tests / zero failures, errors or skips; CodeQL passed; advisory Android Lint completed; APK, source and diagnostics artifacts were uploaded. APK size 46,143,474 bytes; SHA-256 `60e1b4dcfeba566a03ec8ca0cc045a25a5a38cb5ff073d646819f652d9738a37`. Debug only, not release-signed or device-tested. Four restore transaction tests passed, including the committed-marker retention regression. Physical restore, power/process interruption and Keystore invalidation remain owner-device gates.
