# Changelog

Notable project changes are recorded here. Entries describe source changes known to have been made; they do not imply that a build passed CI or was verified on a device unless explicitly stated.

## Unreleased

## 1.10.136 — Build 182

- Hardened provider routing so paid routes remain blocked unless **Allow Paid Fallback** is explicitly enabled, even if **Free-Tier Only** is switched off.
- Added credential-aware failover to avoid retrying alternate models after a provider rejects its API key.
- Classified Gemini quota exhaustion, unavailable models, and transient network failures for safe fallback.
- Corrected streaming requests to use the selected routing mode's computed route order and options.
- Added regression coverage for paid authorization, missing credentials, Gemini error classification, and fallback.
- Corrected CI source packaging and produced the patched Build 182 source archive.
- **Validation:** GitHub Actions run 268 succeeded; 21 test suites, 80 tests, 0 failures, 0 errors, 0 skipped. Debug APK generated. Physical-device validation remains pending.


- Repository documentation and contribution guidance.
- GitHub issue and pull-request templates.
- Clearer CI/build-status and release-signing guidance.

## 1.10.132 — Build 178

- Packaged source baseline recorded in the repository as `NOUS-v1.10.132-Build178.zip`.
- Prior source maintenance notes for this archive:
  - Moved Compose state declarations into the `NousApp()` composable.
  - Restored the `@Composable` annotation immediately before `NousApp()`.
  - Corrected the memory-store facts key reference from `KEY_FACTS_JSON` to the existing `KEY_FACTS` constant.
- **Validation status:** archive integrity had been checked previously; a successful Gradle build and physical-device verification are not established by this changelog entry. Consult GitHub Actions for current results.
