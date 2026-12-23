# Gradle task-output cache experiment — 2026-12-23

## Hypothesis

The dependency/User Home cache in PR #301 restores Gradle dependencies successfully, but the two exact-head warm runs showed zero `FROM-CACHE` task outcomes and executed 201 tasks each. The repository's `AetherAI/gradle.properties` had `org.gradle.parallel=false` and no `org.gradle.caching=true` setting.

This isolated experiment enables Gradle's local build cache while leaving parallelism and worker limits unchanged. It does not change Android source, tests, signing, APK variants, lint, R8, SBOM or OSV gates.

## Experiment branch

- Base: PR #301 dependency-cache head `f834f66e4ffa10682ca8e8d10edf442c9dbe24b5`.
- Branch: `experiment/gradle-task-cache-20261223`.
- Change: add `org.gradle.caching=true` to `AetherAI/gradle.properties`.
- Product impact: none intended; no Android application source changes.
- This is an experiment only. Do not merge without measured cache hits and repeatable timing.

## Measurement protocol

1. First exact-head build: record Gradle duration, cache restore status, task counts, `FROM-CACHE` count and test/build outcomes.
2. Second build on the same task inputs: rerun the same source or add only an inert marker outside the Gradle project to trigger another run; record the same metrics.
3. Compare task-output reuse and end-to-end duration. Dependency-cache restoration alone is not sufficient.
4. Keep the setting only if cacheable tasks show useful `FROM-CACHE` reuse without stale outputs, test skips, integrity regressions or increased APK size.
5. Keep `org.gradle.parallel=false` and `--max-workers=2` for this experiment. Test parallelism separately only if build-cache results justify it.

## Prior evidence

- PR #301 run 51198444824: 12m26s, cache restored, 201 tasks invoked, 9 UP-TO-DATE, 0 FROM-CACHE.
- PR #301 same-head rerun 51198412112: 15m23s, cache restored, 201 tasks invoked, 9 UP-TO-DATE, 0 FROM-CACHE.
- The two warm timings differ by 2m57s; no cold-cache baseline exists. The earlier PR #280 21m48s run is not a controlled comparison because its source tree is materially larger.


## First task-cache run — 2026-12-23

- Exact-head Android CI run: `51207214678` — success.
- Gradle duration: `9m43s`.
- Gradle User Home/dependency cache restored: yes (`GRADLE_BUILD_ACTION_CACHE_RESTORED=true`).
- Tasks invoked: 201; `FROM-CACHE`: 21; `UP-TO-DATE`: 9; `NO-SOURCE`: 8; dependency downloads: 0.
- Full/Lite tests, lint, APK assembly, R8, SBOM/OSV and other workflow gates completed successfully.

This is promising: compared with the two dependency-cache-only warm runs (12m26s and 15m23s), this run was faster and demonstrated 21 task-output cache hits. It is still only one task-cache-enabled sample and runner load is uncontrolled. A second same-input run is required before claiming repeatable improvement. The second run is triggered by an inert marker outside the Gradle project; no build inputs or product code change.

## Second same-input task-cache run and decision — 2026-12-23

- Second exact-head run: `51209220325`, job `158171347129`, success.
- Gradle duration: **16m06s**, compared with first task-cache run `51207214678` at **9m43s**.
- Both runs restored the Gradle User Home cache (12 restore indicators each) and completed the same Gradle task summary: **174 actionable tasks (153 executed, 21 FROM-CACHE), 9 UP-TO-DATE, 8 NO-SOURCE**. No dependency downloads were observed.
- Both full Android workflows passed Full/Lite tests, lint, R8, APK assembly, SBOM/OSV and release gates.

**Decision: inconclusive; close PR #305 without merging.** The second run was 6m23s slower than the first despite the same 21 task-output cache hits. It was also slower than the dependency-cache-only warm samples (12m26s and 15m23s). Runner load was uncontrolled, so this does not prove the cache regresses performance, but it does not establish repeatable end-to-end speedup either. Do not carry `org.gradle.caching=true` into product builds on this evidence. Keep `org.gradle.parallel=false` and the two-worker limit unchanged.

If task-output caching is revisited, use a controlled matched-run experiment with stable runner conditions and record actual actionable task summaries and elapsed time. Do not create another open experimental PR until a controlled measurement plan is available.
