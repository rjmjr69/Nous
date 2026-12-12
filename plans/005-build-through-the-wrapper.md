# Plan 005: Make CI build through the repo's own Gradle wrapper

> **Executor instructions**: Follow this plan step by step. Run every verification command and confirm the expected result before moving to the next step. If anything in the "STOP conditions" section occurs, stop and report — do not improvise. When done, update the status row for this plan in `plans/README.md` — unless a reviewer dispatched you and told you they maintain the index.
>
> **Drift check (run first)**: `git diff --stat 8e55ac3e..HEAD -- .github/workflows/build.yml AetherAI/gradlew AetherAI/gradle/wrapper/gradle-wrapper.properties`
> If any of these changed, re-read the excerpts in "Current state" before editing; on a mismatch, treat it as a STOP condition.

## Status

- **Priority**: P2
- **Effort**: S
- **Risk**: LOW
- **Depends on**: plans/002-required-checks-and-admin-bypass.md
- **Category**: dx
- **Planned at**: commit `8e55ac3e`, 2026-12-12

## Why this matters

The build job runs `gradle -p .` after `cd AetherAI` — the `gradle` binary installed by `gradle/actions/setup-gradle` with `gradle-version: '9.3.1'`, not the repository's `./gradlew`. The version happens to match today, so nothing is broken yet. The problem is which file is authoritative: the wrapper properties carry a `distributionSha256Sum` and `AetherAI/gradlew` refuses to run a distribution whose hash does not match, while CI bypasses that entirely. Anyone who edits `gradle-wrapper.properties` — bumping the version or the checksum — changes what developers run and leaves CI on a separately pinned version. A tampered or mis-set wrapper property would be invisible to the gate.

Two files currently claim to define the Gradle version (`gradle-version: '9.3.1'` in the workflow and `distributionUrl=` in the wrapper). After this plan there is one: the wrapper. The change is two lines in one file.

## Current state

`.github/workflows/build.yml` lines 46-51:

```yaml
      - name: Set up Gradle 9.3.1
        uses: gradle/actions/setup-gradle@ed408507eac070d1f99cc633dbcf757c94c7933a # v4.4.3
        with:
          gradle-version: '9.3.1'
```

`.github/workflows/build.yml` lines 76-95:

```yaml
      - name: Run Full and Lite unit tests, Android Lint and APK assembly
        id: build
        run: |
          set -uo pipefail
          mkdir -p diagnostics
          cd AetherAI
          set +e
          gradle -p . \
            testFullDebugUnitTest \
            testLiteDebugUnitTest \
            lintFullDebug \
            lintLiteDebug \
            lintFullRelease \
            lintLiteRelease \
            minifyFullReleaseWithR8 \
            minifyLiteReleaseWithR8 \
            assembleFullDebug \
            assembleLiteDebug \
            cyclonedxBom \
            --no-daemon --console=plain --stacktrace \
            2>&1 | tee ../diagnostics/gradle-build.log
          result=${PIPESTATUS[0]}
```

The wrapper it should use, `AetherAI/gradlew` (committed mode `100755`), is a shell bootstrap with no `gradle-wrapper.jar`:

- reads `distributionUrl` from `gradle/wrapper/gradle-wrapper.properties`
- downloads the distribution only if missing, and requires `distributionSha256Sum`, failing on mismatch
- ends with `exec "$GRADLE_BIN" -p "$APP_HOME" "$@"`

So `./gradlew` already supplies `-p AetherAI`; passing `-p .` again is redundant but harmless. `AetherAI/gradle/wrapper/gradle-wrapper.properties` currently declares `gradle-9.3.1-bin.zip` with `distributionSha256Sum=b266d5ff…` — the same version the workflow hardcodes, which is why this change should be behaviour-neutral.

Repo conventions: workflow steps keep `set -uo pipefail` with explicit `PIPESTATUS` capture so a `tee` does not mask a Gradle failure; diagnostics land in `diagnostics/` at repo root. Preserve both.

## Commands you will need

| Purpose | Command | Expected on success |
|---------|---------|---------------------|
| Wrapper works locally | `cd AetherAI && ./gradlew --version` | prints `Gradle 9.3.1`, exit 0 |
| Wrapper version matches properties | `grep -n '^distributionUrl=' AetherAI/gradle/wrapper/gradle-wrapper.properties` | `gradle-9.3.1-bin.zip` |
| No ambient `gradle` invocation | `grep -rn "gradle -p\|\bgradle " .github/workflows/build.yml` | no `gradle -p`; no bare `gradle ` command |
| Single source of the version | `grep -rn "gradle-version\|9.3.1" .github/workflows/build.yml` | no `gradle-version` line |
| Targeted build through the wrapper | `cd AetherAI && ./gradlew :app:compileFullDebugKotlin --no-daemon --console=plain` | `BUILD SUCCESSFUL` |

Network is required once for `./gradlew --version` if the distribution is not cached. If the download fails or the hash check fails, that is a finding, not an obstacle: STOP and report, because it means the wrapper is currently broken and CI was hiding it.

## Scope

**In scope** (the only files you should modify):

- `.github/workflows/build.yml` — the `Set up Gradle 9.3.1` step's `with:` block and the `gradle -p . \` line.

**Out of scope** (do NOT touch, even though they look related):

- `AetherAI/gradlew` and `gradle-wrapper.properties` — the wrapper is the source of truth being adopted, not something to modify. If the wrapper is broken, STOP.
- The `Verify committed Android source tree` step and its `test -f` checks — they stay as they are.
- `--no-daemon`, `--console=plain`, `--stacktrace`, the task list, the `tee`, `PIPESTATUS` handling, and the failure/success messages. Changing the task list changes what "green" means.
- `agent-process-death.yml` and `penpot-readonly-plugin.yml` — do not extend this plan to other workflows. `agent-process-death` may have its own Gradle invocation; note it in your report, do not change it.
- Adding a `gradle-wrapper.jar`. The bootstrap shim works by design and is hash-verified.

## Git workflow

- Branch: `ci/005-use-gradle-wrapper` from `main`.
- One commit: `ci: build through the committed gradle wrapper instead of ambient gradle`.
- Do not push or open a PR unless the operator instructed it.

## Steps

### Step 1: Prove the wrapper runs the pinned distribution

```bash
cd AetherAI && ./gradlew --version
```

**Verify**: output contains a line starting `Gradle 9.3.1`, exit code 0. If it prints a different version, compare with the `distributionUrl` line — a mismatch means properties and reality disagree, which is a STOP condition.

### Step 2: Invoke the wrapper in the build step

In `.github/workflows/build.yml`, inside the `Run Full and Lite unit tests…` step, replace the single line

```yaml
          gradle -p . \
```

with

```yaml
          ./gradlew \
```

Leave the task list, flags and the `2>&1 | tee ../diagnostics/gradle-build.log` line untouched. The step already does `cd AetherAI`, and `gradlew` adds `-p AetherAI` itself.

**Verify**: `grep -n "gradle -p\|\./gradlew" .github/workflows/build.yml` → one match, `./gradlew \`, and no `gradle -p`.

### Step 3: Remove the duplicate version pin

In the same file, delete the line `          gradle-version: '9.3.1'`. Keep the `gradle/actions/setup-gradle` step itself: it still provides dependency and wrapper caching, and removing it is a separate performance decision.

**Verify**: `grep -n "gradle-version" .github/workflows/build.yml` → no match. `grep -n "setup-gradle" .github/workflows/build.yml` → still one match.

### Step 4: Run the same kind of build locally through the wrapper

```bash
cd AetherAI && ./gradlew :app:compileFullDebugKotlin --no-daemon --console=plain
```

**Verify**: `BUILD SUCCESSFUL`, exit 0. This does not replace CI (no lint, no R8, no Lite variant) but it proves the wrapper resolves the project and the plugin versions. If it fails with `SDK location not found`, that is an environment limitation: stop and report, and note that the CI run is the remaining verification.

### Step 5: Review the diff scope

**Verify**: `git diff --stat` → only `.github/workflows/build.yml`, 2 changed lines (one replaced, one deleted). `git status --porcelain` → nothing else.

## Test plan

No new tests. The behaviour under test is the build job itself, and the meaningful verification is that the job stays green on CI with the same task list:

- Locally: `cd AetherAI && ./gradlew :app:compileFullDebugKotlin --no-daemon --console=plain` → `BUILD SUCCESSFUL`.
- Existing suite unaffected but worth one run: `cd AetherAI && ./gradlew :app:testFullDebugUnitTest --tests "com.aetherai.app.ProviderKeyRestoreVerificationTest"` → `BUILD SUCCESSFUL`.
- On CI (operator/reviewer): the `Verify source, test, lint and build Full/Lite APKs` job must stay green, and `diagnostics/gradle-build.log` must still be uploaded as an artifact.

## Done criteria

Machine-checkable. ALL must hold:

- [ ] `grep -n "gradle -p" .github/workflows/build.yml` → no match
- [ ] `grep -n "^          \./gradlew \\\\$" .github/workflows/build.yml` → one match
- [ ] `grep -n "gradle-version" .github/workflows/build.yml` → no match
- [ ] `grep -n "PIPESTATUS\[0\]" .github/workflows/build.yml` → still one match
- [ ] `git diff --stat` touches only `.github/workflows/build.yml`
- [ ] Local wrapper build in step 4 succeeded (or its failure is reported as an environment limitation, not worked around)
- [ ] No change to `AetherAI/gradlew` or `gradle-wrapper.properties`
- [ ] `plans/README.md` status row updated

## STOP conditions

Stop and report back (do not improvise) if:

- `./gradlew --version` reports a version different from `distributionUrl`, or the SHA-256 check fails.
- `./gradlew` cannot run because Python 3 or a downloader (`curl`/`wget`) is missing in the environment — that is a real portability finding about the shim, and fixing it is a different plan.
- The build step's structure differs from the excerpt (for example `PIPESTATUS` handling already changed).
- Making the job green appears to require adding `--offline`, changing the task list, or touching the wrapper.
- `agent-process-death.yml` also calls `gradle` directly and you are tempted to change it here. Note it and leave it.

## Maintenance notes

- After this, the Gradle version is `AetherAI/gradle/wrapper/gradle-wrapper.properties` only. A version bump is one file plus its `distributionSha256Sum`, and CI exercises exactly that hash.
- The `gradle/actions/setup-gradle` step now only caches. If build times matter, evaluate whether it still earns its place; do not remove it in the same change as the wrapper switch, so a regression has one cause.
- Reviewer should scrutinise: the `PIPESTATUS[0]` capture surviving the edit, and that the task list is byte-identical apart from the command.
- Deferred: adding `./gradlew --version` as a fast pre-step so a broken wrapper fails in seconds rather than after a full build; and auditing other workflows for ambient `gradle`.
