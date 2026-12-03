# NOUS Android Lint Baseline and Triage

Date: 2026-12-03  
Baseline: Build214 / NOUS 1.10.168, GitHub Actions run #467  
Report: diagnostics artifact `15686662288` (includes `lint-results-debug.xml` and HTML report)

## Baseline result

- 161 total findings.
- 3 fatal findings.
- 158 warnings.
- Lint was deliberately advisory at this stage; it did not block the verified Build214 APK.

## Latest result — integrated Build217 run #579

- Report artifact: `nous-diagnostics-run-579` from [CI run #579](https://github.com/rjmjr69/Nous/actions/runs/47176128966).
- **0 fatal findings; 156 warnings.** The three backup-rule fatal findings from the Build214 baseline remain cleared.
- Warning breakdown: UseKtx 104; IconLauncherShape 10; HardcodedText 8; GradleDependency 7; IconDuplicates 5; DefaultLocale 4; UnusedAttribute 4; NewerVersionAvailable 4; ObsoleteSdkInt 3; ApplySharedPref 2; UnusedResources 2; AndroidGradlePluginVersion 1; ChromeOsAbiSupport 1; DataExtractionRules 1.
- The two synchronous SharedPreferences warnings remain intentional because the current persistence sequence relies on synchronous completion; do not replace mechanically with `apply()`.
- The remaining `DataExtractionRules` warning is informational while `android:allowBackup="false"` remains in force. Build218 should assess adding the manifest `android:dataExtractionRules` reference while preserving platform backup disablement and keeping the Tink keyset excluded.
- Lint remains advisory until a baseline-aware no-new-fatal gate is implemented. No new fatal findings appeared in #579; warning count is unchanged from #578.

## Fatal findings — fix in Build215

All three fatal findings were the same configuration issue: the backup XML excludes `aether_tink_keyset_prefs.xml` even though the allowlists only include `aether_settings.xml`, `conversations` and `AetherAI`. An exclude outside the include set is redundant and fails Android's `FullBackupContent` validation.

**Fix:** remove only the redundant Tink keyset exclusion from `backup_rules.xml` and both cloud/device-transfer sections of `data_extraction_rules.xml`. Preserve the explicit include allowlist. Do not add the Tink keyset to any backup. The encrypted keyset must remain outside platform backups.

## Security-sensitive warnings — reviewed and hardened in Build215

### WebView JavaScript (2 findings)

JavaScript is intentionally required for the interactive social login view and local NOUS Canvas preview. The warning was not dismissed without mitigation.

- **Social login:** centralize WebView setup in `SocialHubHelper.configureSecureSocialWebView`; require HTTPS navigation to the known social/auth host allowlist; disable file/content access, mixed content, third-party cookies, automatic JS windows and multiple windows; enable Safe Browsing; do not expose a JavaScript bridge.
- **Canvas:** centralize setup in `CodeCanvasExporter.configurePreviewWebView`; block network loads, file/content access, mixed content, external navigation, automatic JS windows and multiple windows; enable Safe Browsing; do not expose a JavaScript bridge.
- Add a restrictive Content Security Policy to generated and user-supplied Canvas HTML: no network connections, frames, forms, objects or remote resources. Inline scripts/styles remain available for the explicit local preview use case.
- Suppress the narrow `SetJavaScriptEnabled` warning only at the reviewed helper methods, not globally.

These controls reduce exposure but do not make arbitrary generated code inherently trustworthy. Canvas code remains untrusted and is executed only in the isolated WebView preview.

### Synchronous SharedPreferences commits (2 findings)

- MainActivity settings are synchronously committed before the encrypted-vault mirror is updated. Changing this to asynchronous `apply()` could race the mirror.
- OwnerAccessController session creation checks the boolean result of `commit()` before treating the owner session as established. Synchronous persistence is intentional for this security boundary.

Keep these commits unless the persistence sequence is redesigned and tested. Do not mechanically replace them with `apply()`.

## Remaining warning groups

| Group | Count | Triage |
|---|---:|---|
| UseKtx | 104 | Maintainability/style; refactor gradually, no bulk rewrite. |
| IconLauncherShape | 10 | Visual asset quality; inspect before release. |
| HardcodedText | 8 | Localization/accessibility improvement. |
| GradleDependency | 7 | Candidate updates only after compatibility, security and size review. |
| IconDuplicates | 5 | Asset cleanup; low risk. |
| DefaultLocale | 4 | Fix formatting/parsing with explicit Locale where behavior is deterministic. |
| UnusedAttribute | 4 | Remove only after verifying runtime compatibility. |
| NewerVersionAvailable | 4 | Informational; do not upgrade automatically. |
| ObsoleteSdkInt | 3 | Review API guards against minSdk/targetSdk. |
| ApplySharedPref | 2 | Intentional synchronous commits; see above. |
| SetJavaScriptEnabled | 2 | Reviewed and hardened in Build215; local suppressions only. |
| UnusedResources | 2 | Remove only after resource/reference search. |
| AndroidGradlePluginVersion | 1 | Toolchain update requires separate compatibility build. |
| ChromeOsAbiSupport | 1 | Packaging compatibility review. |
| DataExtractionRules | 1 | `allowBackup=false` is intentional; Android platform backup remains disabled. Keep the legacy attribute for older Android versions. |

## Enforcement policy

- Keep Lint advisory until the fatal backup-rule issue is cleared and the remaining warnings are reviewed.
- Do not create a broad baseline that hides new findings.
- Preserve the full XML/HTML report as a CI artifact for every candidate APK.
- Build216 run #578 confirms zero fatal findings. Next, implement a baseline-aware CI gate that blocks new fatal findings while keeping the 156 reviewed warnings advisory.
