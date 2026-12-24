# NOUS build infrastructure research — 2026-12-19

## Purpose and conclusion

Research compared independent hosted Android CI and reproducible-build resources for the public `rjmjr69/Nous` Kotlin/Gradle project. This was a research-only external assignment; no third-party accounts were created and no signing keys or credentials were transferred.

**Recommendation:** keep GitHub Actions as the authoritative primary builder. CircleCI Open Source is the strongest optional independent Linux builder. Appcircle is a low-volume mobile-specific option. F-Droid's build server is a later reproducibility lane, not daily CI. Do not expose a persistent self-hosted runner to public pull-request code.

## Provider comparison (verified 2026-12-19)

| Provider | Confirmed free allowance / limits | Android / Java / Gradle | Artifact / security notes | NOUS fit |
|---|---|---|---|---|
| GitHub Actions hosted | Public-repo standard hosted runner usage is free; per-job hosted limit 6 hours. | JDK 21 + Android SDK + wrapper can be explicitly provisioned. | Workflow artifacts downloadable; default retention 90 days, configurable. Fork PRs do not receive secrets; release signing must be isolated. | **Primary**: lowest friction and existing source of truth. |
| CircleCI Open Source | Up to 400,000 Linux open-source credits/month for public repos; 30-day artifact maximum. | Gradle docs document Android images/orbs and JDK 21. | Public build/log exposure; never expose signing secrets in PR jobs. Exact OSS concurrency should be checked in account. | **Best secondary builder** if build duration/credit use fits. |
| Appcircle Starter | 20 builds/month, 1 concurrent build, 30-minute max per build. | Android native workflows; Java 21 installed and selectable. | Android keystore support; artifacts auto-cleaned monthly and retention not customizable on Starter. | Useful mobile-focused secondary/distribution lane; too constrained for frequent PRs. |
| Codemagic individual | 250 free macOS M2 minutes/month; 1 parallel build; no collaborators; 30-day artifact retention. No free Linux minutes on this plan. | Native Android Gradle workflow; explicitly configure/pin JDK 21. | Android keystore upload supported; keep independent keystore backups. | Occasional release experiment, not economical primary Android CI. |
| GitLab CI Free | 400 compute minutes/month; public OSS program may reduce compute cost if accepted; 3-hour hosted job timeout. | Linux runner can install pinned Android SDK/JDK 21 and use wrapper. | Artifacts downloadable; package registry is more durable. Existing GitHub repo needs mirror/import. | Capable but more friction and low free quota. |
| F-Droid buildserver | Not a hosted free CI tier; self-provisioned reproducible build infrastructure. | Android-native reproducible build environment; check exact JDK support per image/recipe. | Throwaway isolated VMs; signing separated from build. | Strong later independent reproducibility lane, not daily PR CI. |
| GitHub self-hosted runner | No GitHub runner-minute charge; owner pays hardware, storage, network and maintenance. Hosted/self-hosted job limits differ; self-hosted max 5 days. | Full control over SDK/JDK/Gradle. | Persistent runners are dangerous for public fork PRs; use disposable ephemeral VMs and no secrets. | Defer until isolated infrastructure is available. |

## Gradle performance rollout

1. Measure cold and warm build duration, task execution, APK size and cache hit/miss first.
2. Pin JDK 21, Gradle wrapper/checksum, Android Gradle Plugin and Android SDK/build-tools.
3. Use Gradle's official `gradle/actions/setup-gradle@v6` to cache Gradle User Home (wrapper, dependencies and local build cache) in GitHub Actions.
4. Trial `--build-cache` on non-release CI. Do not allow untrusted PRs to populate a shared writable remote cache.
5. Trial `--configuration-cache` only after compatibility checks; keep problems fail-closed and fix incompatibilities rather than suppressing them.
6. Separate unsigned PR build/test artifacts from protected tag/release signing. PR jobs must never receive release keys.

## Ranked adoption recommendation

1. GitHub Actions hosted — primary, no migration.
2. CircleCI Open Source — strongest independent hosted build, optional pilot.
3. Appcircle Starter — secondary mobile workflow only if the 20-build / 30-minute limits fit.
4. Codemagic — occasional experiment; free Linux economics weak.
5. GitLab CI — reconsider if GitLab becomes a source-of-truth or OSS program qualifies.
6. F-Droid buildserver — later independent reproducibility proof.
7. Persistent self-hosted runner — avoid until disposable isolation exists.

## Build381 finding and correction

The Build381 Android workflow run `50429839162` failed during Gradle configuration while resolving `org.cyclonedx.bom:org.cyclonedx.bom.gradle.plugin:3.6.1`. This is not a Kotlin compilation result and no APK was assembled. The Gradle Plugin Portal lists 3.6.1 (created 2026-11-13) and the CycloneDX project documents the same plugin DSL. The candidate's `AetherAI/settings.gradle.kts` has therefore been changed to prioritize `gradlePluginPortal()` before Google/Maven fallback repositories.

- Fix commit: `ccc6f2c378d22cf0c756d4bf988638f0aa916d9b`.
- Exact-head Android CI still must run and pass. No new APK is claimed.
- Process-death run `50429839221` was still running emulator boot/test at last check; do not mark passed until conclusion is success.
- PR #238 remains Draft. Build380 remains protected. Build381 signing mismatch and owner-device acceptance gates remain unchanged.

## Primary references

- GitHub Actions billing: https://docs.github.com/en/actions/concepts/billing-and-usage
- GitHub Actions limits: https://docs.github.com/en/actions/reference/limits
- GitHub Actions artifacts: https://docs.github.com/en/actions/concepts/workflows-and-actions/workflow-artifacts
- GitHub Actions security: https://docs.github.com/en/actions/reference/security/secure-use
- CircleCI open-source credits: https://circleci.com/docs/guides/plans-pricing/credits/
- CircleCI Android/Gradle: https://docs.gradle.org/current/userguide/circleci.html
- CircleCI artifacts: https://circleci.com/docs/guides/optimize/artifacts/
- Appcircle pricing: https://appcircle.io/pricing
- Appcircle Android builds: https://docs.appcircle.io/build/platform-build-guides/building-android-applications
- Codemagic pricing: https://docs.codemagic.io/billing/pricing/
- Codemagic Android: https://docs.codemagic.io/yaml-quick-start/building-a-native-android-app/
- GitLab compute minutes: https://docs.gitlab.com/ci/pipelines/compute_minutes/
- GitLab job artifacts: https://docs.gitlab.com/ci/jobs/job_artifacts/
- F-Droid reproducible builds: https://f-droid.org/docs/Reproducible_Builds/
- F-Droid build server: https://f-droid.org/docs/Build_Server_Setup/
- Gradle build cache: https://docs.gradle.org/current/userguide/build_cache.html
- Gradle configuration cache: https://docs.gradle.org/current/userguide/configuration_cache.html
- Gradle GitHub Actions: https://docs.gradle.org/current/userguide/github-actions.html
- CycloneDX Gradle Plugin Portal: https://plugins.gradle.org/plugin/org.cyclonedx.bom
- CycloneDX Gradle plugin source: https://github.com/CycloneDX/cyclonedx-gradle-plugin

Research status: completed by independent Firecrawl research job `01a28c17-d142-753a-9aaa-efafd2d3b0bd` on 2026-12-19. All provider allowances are time-sensitive and should be rechecked before adoption.
