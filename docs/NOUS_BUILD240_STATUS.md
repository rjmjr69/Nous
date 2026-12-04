# Build240 Status — OpenRouter, Backup and Security Integration

**Branch:** `feature/build240-integrated-openrouter-backup-security`  
**Base:** `feature/build239-openrouter-quota-intelligence`  
**Target:** NOUS 1.10.194 / versionCode 240  
**Disposition:** Superseded integration experiment; not a candidate and not merged.

## Source baseline

Build239 is the verified base: OpenRouter first-class endpoint routing, 15-minute BYOK owner-attestation expiry, account-level free quota awareness, persisted 20-RPM guard, account/provider 429 distinction and mid-stream SSE error parsing. Build239 run #827 completed successfully and uploaded APK/source/diagnostics artifacts.

## Integration

- Port Build236 authenticated backup v4 onto Build239.
- Port Build236 exact-scope capability grant checks.
- Port Build236 durable encrypted restore journal and multi-category rollback.
- Preserve Build239 provider routing, quota and BYOK gates.
- Keep Free Only, explicit paid-use authorization and capability grants as separate host-enforced decisions.

## Gates

- Patchers and validators: pending first CI.
- Android compile/unit tests: pending.
- CodeQL/Lint: pending.
- APK and source artifact provenance: pending.
- Device restore/rollback and provider acceptance: not performed.

Do not call Build240 complete until full CI and artifact inspection pass. Do not merge any branch based on version number alone.


## CI correction — run #830

Run #830 reached the Build240 backup-v4 patcher successfully after the preflight MainActivity path was corrected. The next step failed because the full Build240 validator was placed before the exact-scope and transactional-restore patcher, so its expected security files were not yet present. This was a workflow ordering defect, not a Kotlin compile/test failure. The workflow now runs the combined validator after both Build240 patchers. No APK or test result is claimed from run #830. A fresh CI run is required.


## Final disposition — December 4, 2026

Build240 is retained for audit/history only.

- Run #829: preflight failed because the MainActivity path was incorrectly checked under the agent package.
- Run #830: backup-v4 patcher applied, but the combined validator ran before the security patcher.
- Run #832: backup-v4 patcher applied, then the security patcher correctly refused to continue because the Build239 baseline lacks Build231's encrypted ResearchWorkspace restore-method boundaries.

The correct integration base is Build236, not Build239. Build241 was created from Build236 and ports Build237 + Build239 OpenRouter work in sequence. Do not continue implementation on Build240 and do not merge it.
