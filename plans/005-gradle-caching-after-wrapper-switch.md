# Plan 005: Restore Gradle caching after the wrapper switch, without a second version pin

> **Executor instructions**: Follow this plan step by step. Run every verification command and confirm the expected result before moving to the next step. If anything in the "STOP conditions" section occurs, stop and report — do not improvise. When done, update the status row for this plan in `plans/README.md` — unless a reviewer dispatched you and told you they maintain the index.
>
> **This plan assumes PR #156 has merged.** It replaces an earlier version that switched CI from `gradle -p .` to the committed wrapper. #156 already did that, so the switch is out of scope here; what remains is what the switch removed along with it.
>
> **Drift check (run first)**: `git diff --stat 48409d7a..HEAD -- .github/workflows/build.yml`
> If `build.yml` changed since #156's head, compare the "Current state" excerpts against the live file before proceeding; on a mismatch, treat it as a STOP condition.

## Status

- **Priority**: P3
- **Effort**: S
- **Risk**: LOW
- **Depends on**: no other plan; requires PR #156 merged (planned against its head `48409d7a`)
- **Category**: dx
- **Planned at**: commit `48409d7a`, 2026-12-12

## Why this matters

Before #156 the build job ran `gradle/actions/setup-gradle` with `gradle-version: '9.3.1'`. That step was doing two jobs: it put a `gradle` binary on `PATH` (the thing we did not want, because it bypassed the wrapper's `distributionSha256Sum` check) and it configured caching of Gradle's user home and the wrapper distribution. #156 removed the step and switched the build to `bash ./gradlew`, which fixes the version-pin problem but also removes the only cache.

On a clean runner, `./gradlew` now downloads the full Gradle 9.3.1 distribution (see `AetherAI/gradlew`, which fetches `distributionUrl` and verifies it against `distributionSha256Sum` before extracting) and re-resolves dependencies on every job. That is not a correctness problem — it is the price of the wrapper being the only entry point, and it is worth paying — but it is avoidable: `setup-gradle` caches without supplying a version, so the wrapper stays authoritative and the download happens once per cache lifetime.

If the maintainer prefers no caching action at all, this plan can be marked REJECTED. It should not be "fixed" by putting `gradle-version` back.

## Current state

Verified on `48409d7a`. `.github/workflows/build.yml` after the Java step, with no Gradle setup step in between:

```yaml
      - name: Set up Java 21
        uses: actions/setup-java@b6effb05e454b25005698d916606bdc6ffcbf961 # v5
        with:
          distribution: temurin
          java-version: '21'

      - name: Verify repository Gradle bootstrap
        run: |
          set -euo pipefail
          test -s AetherAI/gradle/wrapper/gradle-wrapper.properties
          grep -q '^distributionSha256Sum=' AetherAI/gradle/wrapper/gradle-wrapper.properties
          echo "Build will use the repository-pinned Gradle distribution and checksum."
```

The build step invokes the wrapper, from inside `AetherAI`:

```yaml
      - name: Run Full and Lite unit tests, Android Lint and APK assembly
        id: build
        run: |
          set -uo pipefail
          mkdir -p diagnostics
          cd AetherAI
          set +e
          bash ./gradlew \
            testFullDebugUnitTest \
```

Facts that shape this plan:

- `grep -n "setup-gradle\|gradle-version" .github/workflows/build.yml` on `48409d7a` returns nothing: the step and its version input are both gone.
- The earlier broad scan was not reliable because it matched Python identifiers and prose as well as shell commands. Step 3 now limits the scan to workflow YAML and shell scripts, where an ambient command can actually execute.
- The SHA to reuse is the one this repo already ran: `gradle/actions/setup-gradle@ed408507eac070d1f99cc633dbcf757c94c7933a` (`v4.4.3`). Using the previously exercised pin is deliberate: plan 003 requires SHA pinning, and this is a version this workflow has already run.
- `AetherAI/gradlew` refuses any distribution URL outside `https://services.gradle.org/distributions/gradle-*-bin.zip`, so caching cannot be used to smuggle a different distribution.

## Commands you will need

| Purpose | Command | Expected on success |
|---------|---------|---------------------|
| Confirm no Gradle setup today | See Step 1 command block | no match (exit 1) |
| Confirm wrapper is the entry point | `grep -n "bash ./gradlew" .github/workflows/build.yml` | one match |
| Confirm no ambient gradle anywhere | See Step 3 command block | no output |
| Verify YAML parses | `python3 -c "import yaml;d=yaml.safe_load(open('.github/workflows/build.yml'));print(sorted(d['jobs']))"` | `['build']` |
| Local wrapper sanity | `(cd AetherAI && ./gradlew --version)` | prints `Gradle 9.3.1` |

If PyYAML is missing, skip that command and note it; the greps plus a CI run remain the verification. Do not install packages.

## Scope

**In scope** (the only file you should modify):

- `.github/workflows/build.yml` — one new step between `Set up Java 21` and `Verify repository Gradle bootstrap`.
- `plans/README.md` — update this plan's status row after a later mainline cache hit is observed.

**Out of scope** (do NOT touch, even though they look related):

- `AetherAI/gradlew`, `AetherAI/gradle/wrapper/gradle-wrapper.properties` — the wrapper and its checksum are the source of truth.
- The `bash ./gradlew` invocation, the task list, `--no-daemon`, the `tee`, `PIPESTATUS` handling, and the bootstrap-verification step from #156.
- Re-adding `gradle-version`, or any input that makes the action supply a Gradle binary. That is the thing #156 removed.
- `agent-process-death.yml` and `penpot-readonly-plugin.yml`.
- Dependency caching for anything other than Gradle (npm/pip caches are separate plans).

## Git workflow

- Branch: `ci/005-gradle-caching` from the merge commit of #156.
- One commit: `ci: cache gradle without pinning a second version`.
- Do not push or open a PR unless the operator instructed it.

## Steps

### Step 1: Confirm the starting state

Run these checks from the repository root:

```bash
grep -n -E 'setup-gradle|gradle-version' .github/workflows/build.yml
grep -n 'bash ./gradlew' .github/workflows/build.yml
```

**Verify**: the first command returns no match (exit 1), and the second returns exactly one wrapper invocation.

If any check differs, #156 is not the base you think it is: STOP.

### Step 2: Add the caching step, with no version input

In `.github/workflows/build.yml`, after the `Set up Java 21` step and before `Verify repository Gradle bootstrap`, insert:

```yaml
      - name: Cache Gradle user home and wrapper distribution
        uses: gradle/actions/setup-gradle@ed408507eac070d1f99cc633dbcf757c94c7933a # v4.4.3
```

No `with:` block, no `gradle-version`. Indentation must match the neighbouring steps (six spaces before `- name:`).

**Verify**: `sed -n '/Set up Java 21/,/Verify repository Gradle bootstrap/p' .github/workflows/build.yml` → the new step appears between the two, and `grep -n "gradle-version" .github/workflows/build.yml` → no match.

### Step 3: Confirm the wrapper is still the only entry point

**Verify**:

```bash
grep -n "bash ./gradlew" .github/workflows/build.yml
grep -n "setup-gradle" .github/workflows/build.yml
if git grep -n -E '(^|[[:space:]])gradle[[:space:]]+(-?[A-Za-z]|[A-Za-z_:])' -- .github/workflows '*.sh' '*.bash'; then
  echo 'ambient Gradle command found'
  exit 1
else
  echo 'no ambient Gradle command found'
fi
```

→ one `bash ./gradlew` match; one `setup-gradle` match (the cache step you just added); no ambient-gradle output.

### Step 4: Validate the file and the wrapper

**Verify**: `python3 -c "import yaml;d=yaml.safe_load(open('.github/workflows/build.yml'));print(sorted(d['jobs']))"` → `['build']` (or note that PyYAML is unavailable), and `(cd AetherAI && ./gradlew --version)` → `Gradle 9.3.1`.

### Step 5: Review the diff scope

**Verify**: `git diff --stat` → only `.github/workflows/build.yml`, 2 insertions. `git status --porcelain` → nothing else.

## Test plan

No unit tests: this is a workflow configuration change and the meaningful check is that the job still passes.

- Local: `(cd AetherAI && ./gradlew --version)` → `Gradle 9.3.1`, proving the wrapper still resolves the pinned distribution.
- CI after merge (reviewer or operator): the `Verify source, test, lint and build Full/Lite APKs` job must stay green, and the `Cache Gradle user home and wrapper distribution` step must report a cache miss on the first run and a hit on a later run. If the step fails, it is removed rather than worked around.
- Expected but not asserted here: subsequent runs skip the ~130 MB distribution download. Do not claim a measured improvement unless someone reads the step timings.

## Done criteria

Machine-checkable. ALL must hold:

- [ ] `grep -n "setup-gradle" .github/workflows/build.yml` → exactly one match, with a 40-character SHA and no `with:` block
- [ ] `grep -n "gradle-version" .github/workflows/build.yml` → no match
- [ ] `grep -n "bash ./gradlew" .github/workflows/build.yml` → one match
- [ ] Step 3's workflow/shell-only ambient Gradle command scan → no output
- [ ] `git diff --stat` touches only `.github/workflows/build.yml`
- [ ] `AetherAI/gradlew` and `gradle-wrapper.properties` unchanged
- [ ] `plans/README.md` status row updated

## STOP conditions

Stop and report back (do not improvise) if:

- The current `build.yml` does not match the excerpts (a Gradle setup step still exists, or `bash ./gradlew` is gone).
- A step in the added action's configuration seems to require `gradle-version` to function. Do not add it; report instead.
- The verify step or the build job fails at the new step twice after removing and re-adding nothing. Remove the step, report, and let the maintainer decide — a cache is never worth a red build.
- You find an ambient `gradle` invocation somewhere this plan excludes (for example another workflow). Note it in your report; do not expand scope.
- You are tempted to cache `~/.gradle` by path with `actions/cache` "because it is simpler". That is a different change with different invalidation behaviour; report the suggestion instead.

## Maintenance notes

- The wrapper stays authoritative: `gradle-version` must never come back into this workflow. If a future action needs a Gradle binary on `PATH`, that is a STOP-and-discuss, because it reintroduces the bypass #156 removed.
- The cache key is the action's default, derived from the wrapper and build files. If a dependency resolution change seems to be served stale, clear the cache in the Actions UI before debugging the build.
- Reviewer should scrutinise: that no `with:` block crept in, the SHA matches the previously used `v4.4.3` pin, and the step sits before the build step rather than inside it.
- Deferred: a `./gradlew --version` preflight so a broken wrapper fails in seconds rather than after the full build; and auditing whether `--no-daemon` plus caching interact badly on this runner.
