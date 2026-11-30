# Changelog

Notable project changes are recorded here. Entries describe source changes known to have been made; they do not imply that a build passed CI or was verified on a device unless explicitly stated.

## Unreleased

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
