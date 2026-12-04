# NOUS Development Handoff — December 4, 2026

## Current active branch
`feature/build241-secure-openrouter-unified`

Base: Build236 / 1.10.190 / versionCode 236. Target: Build241 / 1.10.195 / versionCode 241.

Current CI run: https://github.com/rjmjr69/Nous/actions/runs/47449222005 (run #838, pending).

## Why Build241 is the correct integration line
Build236 already contains encrypted Research Workspace persistence, portable workspace backup, authenticated backup v4, exact-scope capability grants, and durable multi-category restore. Build237 and Build239 add OpenRouter endpoint routing and account-quota intelligence.

The initial Build240 route was based on Build239. That branch did not include Build231's encrypted ResearchWorkspace store/restore methods, so the Build236 transactional patcher correctly refused to continue. Build240 is retained as a failed isolated experiment, not a release candidate.

## Patch order on Build241
1. Existing Build231/Build235/Build236 pipeline.
2. Build237 endpoint-aware OpenRouter routing, adapted to accept Build236 as baseline.
3. Build239 account quota intelligence.
4. Build241 version stamp and integration validator.
5. Android compile/unit tests, CodeQL, Android Lint, APK/source/diagnostic artifacts.

## Verified candidates
- Build236 run #804: 61 suites / 313 tests, zero failures/errors/skips.
- Build237 run #808: 64 suites / 306 tests, zero failures/errors/skips.
- Build238 run #816: Full 307/307 and Lite 307/307 tests. Lite APK saves 24,076,432 bytes.
- Build239 run #827: 66 suites / 316 tests, zero failures/errors/skips.

All are debug builds, not production-signed or device-accepted.

## Parallel boundaries
- Build236: secure workspace/backup/restore and exact-scope permissions.
- Build237 + Build239: OpenRouter provider routing and quota protection.
- Build238: optional local runtime and Full/Lite packaging.
- Build241: isolated combined candidate.
- Do not merge or overwrite any existing branch.
- Do not let a second chat edit the same branch concurrently.

## Research and security requirements
- Free Only remains default; paid providers/models/tools require explicit owner authorization.
- Account-level 429 must stop futile model rotation; upstream-provider 429 can be handled separately.
- BYOK owner attestation expires after 15 minutes.
- Capability grant, exact action approval and paid-use authorization are distinct.
- Model-generated tool calls are untrusted; only app-owned handlers execute.
- Backup v4 uses PBKDF2-HMAC-SHA256 (600,000 iterations for new exports) and AES-256-GCM with authenticated metadata.
- Restore uses an encrypted journal, commit marker, startup recovery and rollback.
- No device-bound Keystore private key is exported.

## Next actions
Inspect run #834. If it fails, read the exact failing step/log, correct only the verified cause, and rerun on Build241. Then inspect test XML and artifact hashes. Update this handoff, README, roadmap and build history with actual results. Physical-device acceptance remains a separate gate.

## Owner assistance required only for
- Physical Android device installation/restore/provider acceptance.
- Any secret/API-key setup or release signing material.
- Irreversible decisions or approvals not already granted.


## Latest CI correction
Run #836 passed all Build236, Build237 and Build239 patchers/validators, then the final Build241 validator failed on an over-specific expectation for a separate ResearchWorkspacePortableBackup.kt file. Build236 stores portable export/restore APIs in ResearchWorkspace.kt; the separate file is not part of this implementation. The validator now checks the actual store APIs. Run #838 is the latest queued attempt. No Build241 Android test/APK pass is claimed yet.
