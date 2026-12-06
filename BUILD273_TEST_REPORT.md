# Build273 test report

**Target:** NOUS 1.10.227 / versionCode 273  
**Branch:** `feature/build273-pollinations-quest-only-guard`

## Required checks
- Python patcher syntax and source validator.
- PollinationsBillingGuard unit tests.
- Full and Lite Android builds and unit tests.
- CodeQL and Android Lint.
- APK metadata, hashes, and artifact packaging.

## Security acceptance
- Free Only and paid-disabled requests require a valid server-confirmed `questPollenOnly=true` key.
- A missing, invalid, or unverifiable key blocks before the generation request.
- The chat router may safely fail over to another eligible provider.
- Direct image generation reports the reason and does not retry through paid balance.
- Paid Pollinations use is allowed only when Free Only is disabled and Allow Paid API is explicitly enabled.

## Current status
Run #1067 completed successfully. The current follow-up hardening run #1075 must finish before calling the latest branch head green.

## Owner/device acceptance
- Reconnect Pollinations and enable Quest Pollen only on the consent screen.
- Confirm Settings shows Pollinations as Quest-only in Free Only.
- With Quest balance exhausted, verify image generation returns a clear blocked message and does not spend paid balance.
- With a non-Quest-only key, verify chat routing falls back to another eligible provider.
- Only test paid mode after the owner explicitly enables Allow Paid API and disables Free Only.

## Release status
Debug validation only. No release signing, publishing, merge to main, or automatic paid usage is authorized.

## Verified CI result — run #1067
- Run ID: `47596332425`
- Full/Lite APK build and unit tests passed.
- CodeQL, Android Lint, APK metadata and artifact packaging passed.
- Artifacts: APK bundle `15965520673`, patched source `15964899542`, diagnostics `15964849645`, source archive `15964593734`.
- Build273 is verified at this commit. Follow-up hardening run #1075 (ID `47597629500`) is active after changing package import insertion to tolerate BOM/whitespace variations; it must finish before calling the latest branch head green.

## Follow-up hardening run #1075
- Run ID: `47597629500`
- Package/BOM-tolerant JSON import patcher and dedicated validator passed.
- Full/Lite Android compilation and unit tests passed.
- CodeQL passed.
- Android Lint is active; APK metadata and artifacts remain pending.
