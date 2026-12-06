# NOUS Build222 — Agent Task Runtime Recovery

Version: 1.10.176 | versionCode: 222

## Scope
- Wire the existing encrypted task checkpoint recorder into the production `NousAgentToolRuntime` executor.
- Recover interrupted task metadata once per app process, only when an authenticated owner session opens Tasks.
- Keep recovery notes encrypted with the existing purpose-separated SecureKeyVault/Tink AEAD storage.
- Show interrupted goal, safe progress summary and verified-step count on a dedicated Tasks bottom-navigation destination.
- Allow owner dismissal of the recovery note only. No automatic retry, resume, replay, tool payload restoration, credential restoration or approval restoration.
- Guest sessions cannot read or dismiss owner task recovery records.

## Validation status
The CI workflow runs the Android debug APK build, unit tests, Android Lint and CodeQL analysis. Build success and device testing are recorded separately; this changelog does not pre-claim either result.
