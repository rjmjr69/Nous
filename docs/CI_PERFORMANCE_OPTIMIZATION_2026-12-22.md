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


## Measured results — 2026-12-23

Two same-head warm-cache runs completed on the exact PR #301 head `f834f66e4ffa10682ca8e8d10edf442c9dbe24b5`:

| Run | Gradle duration | Cache restored | Tasks invoked | UP-TO-DATE | FROM-CACHE | Dependency downloads |
|---|---:|---:|---:|---:|---:|---:|
| `51198444824` | 12m26s | yes | 201 | 9 | 0 | 0 |
| `51198412112` (rerun attempt) | 15m23s | yes | 201 | 9 | 0 | 0 |

Both runs report `GRADLE_BUILD_ACTION_CACHE_RESTORED=true` and cache hits for Gradle User Home/dependency state. The second warm run was 2m57s slower than the first. The canceled initial attempt did not retain logs, so there is no valid cold-cache timing sample. A pre-cache run on PR #280 took 21m48s but has a materially different source tree and is not a controlled comparison.

**Conclusion:** the dependency cache is demonstrably restored and eliminates observed dependency downloads in these warm runs, but end-to-end build-time improvement is not established. Both runs invoked the same 201 tasks and had zero `FROM-CACHE` task outcomes. Do not claim a percentage speedup or merge this PR on performance grounds alone.

A separate experiment, PR #305, enables `org.gradle.caching=true` without changing parallelism or worker limits to test task-output reuse. Keep configuration cache and parallelism as separate experiments. The current PR #301 change remains limited to dependency/User Home caching.

## Exact-head cache evidence and decision — 2026-12-23

PR #301 head `eb9d039942d5693635822a6d62af35f2ddf8b10c` passed Android CI `51207271812`, docs hygiene `51207271715` and continuity `51207271600`.

Two same-head warm samples:
- `51198444824`: 12m26s.
- `51198412112` rerun: 15m23s.
- Both restored Gradle User Home cache (12 restore indicators), observed 201 tasks, 9 UP-TO-DATE, 0 FROM-CACHE and zero dependency downloads.

This proves dependency-cache restoration and avoided dependency downloads; it does not prove end-to-end speedup. No controlled cold-cache baseline exists and runner load varies. Separate task-output cache experiment PR #305 is closed as inconclusive (9m43s then 16m06s despite 21 FROM-CACHE hits). Do not import `org.gradle.caching=true` from #305. Keep PR #301 Draft pending owner decision whether dependency-cache restoration/reproducibility alone justifies maintenance. No speedup percentage is claimed.
