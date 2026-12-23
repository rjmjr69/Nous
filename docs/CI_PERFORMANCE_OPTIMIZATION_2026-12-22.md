# NOUS CI performance optimization — 2026-12-22

## Scope

This change introduces Gradle User Home caching into the committed-source Android CI workflow without changing build tasks, test coverage, APK variants, signing, source selection, security checks, or release gates.

## Verified baseline

- Workflow: `.github/workflows/build.yml` on `main`.
- One Ubuntu job performs source verification, Full/Lite unit tests, four lint variants, Full/Lite R8 minification, Full/Lite debug APK assembly, CycloneDX SBOM generation, supply-chain evidence, and OSV scanning.
- The Gradle invocation uses `--no-daemon --max-workers=2` and has a 90-minute job timeout.
- No Gradle cache action is configured in the inspected workflow before this change.
- The build workflow only triggers on changes under `AetherAI/**`, `ci/**`, or its own workflow file; the most recent main push inspected (40a2357c6f42c8086fbd89515502a6fa19c1250c) did not run this Android build workflow, so it is not a valid Android build timing sample. A proper before/after timing comparison requires a comparable full Android CI run.

## Change

Add the pinned Gradle-maintained `gradle/actions/setup-gradle@017a9effdb900e5b5b2fddfb590a105619dca3c3` (v4.4.2) action immediately after Java setup. Its documented default behavior caches Gradle distributions and reusable Gradle User Home state, including downloaded dependencies and local build cache data. This action version is pinned to the exact SHA used in GitHub's official Gradle workflow documentation. This is the fully open-source v4.4.2 line; do not silently switch to the v6 enhanced caching provider because its current documentation describes a proprietary component and different licensing terms.

## Measurement plan

1. Capture a clean or cold-cache baseline from the first exact-head run of this branch; record total workflow duration and Gradle task duration.
2. Run the same exact head again to measure warm-cache duration and cache hit/miss summary.
3. Compare with a recent full Android CI run only if task set, runner image, source size and workflow steps are materially equivalent.
4. Keep the change only if the second run demonstrates useful cache reuse without integrity or correctness regressions.
5. Do not split Full/Lite into separate jobs until cache results and runner-time data justify the extra runner and artifact-transfer costs.

## Safety constraints

- No tests, lint, minification, SBOM, OSV, APK size checks or artifacts are removed.
- No signing or release identity is changed.
- No configuration cache or parallel Gradle worker increase is enabled in this change; those need separate compatibility and performance evidence.
- PR must pass exact-head Android CI and documentation/continuity gates before merge.

## References

- GitHub dependency caching: https://docs.github.com/en/actions/concepts/workflows-and-actions/dependency-caching
- Gradle setup-gradle documentation: https://github.com/gradle/actions/blob/main/docs/setup-gradle.md
- GitHub's pinned Gradle action example: https://github.com/github/docs/blob/main/content/actions/tutorials/build-and-test-code/java-with-gradle.md

## Gradle cache experiments — final disposition (2026-12-23)

- PR #301 dependency/User Home cache: exact-head CI passed twice. Gradle durations 12m26s and 15m23s; both restored the cache, logged 12 cache-restore indicators, 201 tasks observed, 9 UP-TO-DATE, 0 FROM-CACHE and no dependency downloads. This proves dependency-cache restoration, not a controlled end-to-end speedup.
- PR #305 task-output cache: two same-input runs passed all Android gates. First: 9m43s; second: 16m06s. Both restored the cache and produced 174 actionable tasks (153 executed, 21 FROM-CACHE), 9 UP-TO-DATE and 8 NO-SOURCE. The second run was 6m23s slower despite identical cache-hit counts.
- **Conclusion:** no repeatable end-to-end speedup is proven. PR #305 is closed as inconclusive and not merged. Do not claim a percentage improvement or enable task-output cache in product configuration on these samples. PR #301 remains a draft pending owner decision on whether dependency-cache restoration alone is worth integrating for reduced network downloads/reproducibility.
- Keep Gradle parallelism and worker limits unchanged until a controlled matched-run experiment justifies a change.
