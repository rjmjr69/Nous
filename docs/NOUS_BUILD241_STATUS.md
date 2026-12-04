# Build241 Status — Secure OpenRouter Unified Integration

**Branch:** `feature/build241-secure-openrouter-unified`  
**Base:** verified Build236 / 1.10.190 / versionCode 236  
**Target:** NOUS 1.10.195 / versionCode 241  
**State:** isolated integration branch; first CI pending.

## Why this base

Build236 is the verified branch that already contains Build231 encrypted Research Workspace storage and portable backup, Build233 authenticated backup v4, Build235 capability planning, Build227 provenance, Build229 trusted intent, and Build236 exact-scope grants plus durable transactional restore. Build239 is based on Build237/235 and does not contain the encrypted ResearchWorkspace store/restore APIs required by Build236's transaction patch. The initial Build240 attempt exposed that baseline mismatch; it is retained as a failed integration experiment and is not a release candidate.

## Integrated OpenRouter scope

- Build237 endpoint-aware universal provider routing and owner-attested BYOK gate.
- Strict endpoint allowlist and free/zero-price constraints.
- Deterministic provider ordering and model capability checks.
- Build239 API-key-bound daily free-quota cache.
- Account-level vs upstream-provider 429 distinction.
- Persisted 20 requests/minute guard.
- Mid-stream SSE error handling and quota-aware failover.

## Preserved security and restore scope

- Build236 exact-scope host-owned capability grants.
- Capability grant remains distinct from exact-action approval and paid-use authorization.
- Build236 authenticated backup v4 and bounded legacy v2/v3 import.
- Encrypted Research Workspace portable export/import.
- Durable encrypted restore journal, fsync and commit marker.
- Startup recovery and multi-category rollback.

## Validation

- Build236 source integration and validator: inherited from verified base.
- Build237 patcher adapted to Build236 as its input baseline.
- Build239 patcher applied after Build237.
- Build241 version stamp and cross-feature validator.
- Full Android compilation, unit tests, CodeQL, Android Lint, artifact and hash inspection required.
- Device acceptance remains separate and outstanding.

## Prior candidate evidence

- Build236 run #804: 61 suites / 313 tests, zero failures/errors.
- Build237 run #808: 64 suites / 306 tests, zero failures/errors.
- Build238 run #816: Full 307/307 and Lite 307/307 tests; Lite APK saves 24,076,432 bytes.
- Build239 run #827: 66 suites / 316 tests, zero failures/errors.
- All listed APKs are debug artifacts, not production-signed or device-accepted.


## CI correction — run #834

Build236, Build237 and Build239 patchers/validators all completed successfully. The final Build241 integration validator then failed because the new OpenRouter Kotlin sources are in the `com.aetherai.app.data` package, while the validator initially looked under `agent`. The validator also checked the portable codec marker in the store file rather than its separate source file. Both checks are corrected against the actual patched source archive. No Android compilation or test result is claimed from run #834; run #835 is required.
