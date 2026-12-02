# Contributing to NOUS

Thank you for helping improve NOUS.

## Before changing code

- Read the root [README](README.md).
- Confirm which source archive/build is the intended baseline.
- Keep work on a feature branch; avoid direct commits to `main`.
- Preserve the Android application ID `com.aetherai.app` unless a deliberate migration is approved.
- Do not change release signing configuration or rotate keys as part of routine development.

## Security requirements

- Never commit API keys, access tokens, OAuth secrets, keystores, signing passwords, or personal data.
- Do not add a paid-provider route that can run without explicit user authorization.
- Keep free-only mode enabled by default and preserve quota-aware fallback behavior.
- Do not log prompts, credentials, or private conversation contents unnecessarily.

## Change process

1. Make one focused change at a time.
2. Add or update tests for behavior changes.
3. Run the NOUS Android CI workflow.
4. Review the complete workflow log and test reports.
5. Open a pull request with a clear summary and validation evidence.

## Pull request checklist

- [ ] The change is scoped and documented.
- [ ] No secrets or private data are included.
- [ ] Existing provider consent and free-only rules are preserved.
- [ ] App ID and signing compatibility have not been changed accidentally.
- [ ] Tests were added or updated where appropriate.
- [ ] GitHub Actions results and remaining limitations are reported honestly.
- [ ] User-facing documentation/changelog is updated when needed.

## Reporting build status

Use precise terms:
- **Packaged:** source files were placed in an archive.
- **Static checks passed:** specified static/archive checks completed.
- **Compiled:** Android Gradle build completed successfully.
- **APK generated:** the expected APK artifact exists.
- **Device verified:** the APK was installed and exercised on a physical device.

These are different milestones. Do not describe one as another.
