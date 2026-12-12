# Plan 004: Remove the workflow that can push to `main`

> **Executor instructions**: Follow this plan step by step. Run every verification command and confirm the expected result before moving to the next step. If anything in the "STOP conditions" section occurs, stop and report — do not improvise. When done, update the status row for this plan in `plans/README.md` — unless a reviewer dispatched you and told you they maintain the index.
>
> **Supersession check (run before the drift check):** If PR #156 has merged and the live Penpot workflow has only the build job, no publish job, no git push, no write permissions, and the plugin README says it only uploads an artifact, mark Plan 004 REJECTED in plans/README.md and stop. This is the intended outcome; do not treat the expected #156 change as drift.
>
> **Drift check (only if not superseded):** compare the live main workflow and plugin README with the current PR #156 merge base. If either differs for another reason, re-read the excerpts and treat that mismatch as STOP.

## Status

- **Priority**: P2
- **Effort**: S
- **Risk**: LOW
- **Depends on**: plans/002-required-checks-and-admin-bypass.md
- **Category**: security
- **Planned at**: commit `8e55ac3e`, 2026-12-12

## Why this matters

`.github/workflows/penpot-readonly-plugin.yml` has a `publish` job that, on any push to `main`, commits regenerated bundle files and runs `git push origin "HEAD:$GITHUB_REF_NAME"`. It runs with `contents: write`, `pages: write` and `id-token: write`. That makes an automation path into the protected branch that never goes through review, and it is the only workflow in the repo that can write to `main` at all.

The job does not do anything the product needs today. The Android app does not read the plugin from GitHub Pages — it fetches a manifest from a raw-GitHub URL pinned to a specific commit (`PenpotBridgeManifestChecker.PINNED_PLUGIN_COMMIT`), so a Pages deployment is irrelevant to installed builds, and Pages is not enabled. What remains is a write path with no consumer.

Removing it: deletes the only non-human writer to `main`, removes three write-class permissions from the workflow set, and makes bundle refreshes an explicit pull request. What is lost is convenience — `dist/` no longer updates itself — which is the trade this plan accepts.

## Current state

`penpot-readonly-plugin.yml` is 150 lines. The `build` job ends at line 76 with an artifact upload:

```yaml
# .github/workflows/penpot-readonly-plugin.yml:70-76
      - name: Upload validated standalone plugin bundle
        uses: actions/upload-artifact@ea165f8d65b6e75b540449e92b4886f43607fa02 # v4
        with:
          name: NOUS-Penpot-ReadOnly-Bridge
          path: penpot-readonly-plugin/dist/
          if-no-files-found: error
          retention-days: 30
```

Everything from line 78 to the end of file is the `publish` job:

```yaml
# .github/workflows/penpot-readonly-plugin.yml:78-89
  publish:
    if: github.event_name == 'push' && github.ref == 'refs/heads/main'
    needs: build
    runs-on: ubuntu-latest
    timeout-minutes: 15
    environment:
      name: github-pages
      url: ${{ steps.deployment.outputs.page_url }}
    permissions:
      contents: write
      pages: write
      id-token: write
```

and the push itself:

```yaml
# .github/workflows/penpot-readonly-plugin.yml:126-132
          git config user.name "github-actions[bot]"
          git config user.email "41898282+github-actions[bot]@users.noreply.github.com"
          git commit -m "Build standalone Penpot read-only bridge [skip ci]"
          git push origin "HEAD:$GITHUB_REF_NAME"
```

Downstream facts that make removal safe:

- `AetherAI/app/src/main/java/com/aetherai/app/data/PenpotBridgeManifestChecker.kt:16` pins `MANIFEST_URL` to commit `743f56289283a3e0dadabc788e14465c44936512`, and `:44-55` validates only URLs under that pinned commit. No code path reads `rjmjr69.github.io` or a Pages URL; `PenpotBridgeManifestCheckerTest.kt:71` lists a Pages URL as a rejected input.
- `penpot-readonly-plugin/dist/` is committed and stays committed. Removing the job removes the refresher, not the files.
- `penpot-readonly-plugin/README.md:25` describes the auto-commit behaviour and must be corrected in the same change, or the README becomes a lie about CI.

## Commands you will need

| Purpose | Command | Expected on success |
|---------|---------|---------------------|
| Locate job boundary | `awk '/^jobs:/{f=1} f && /^  [a-z-]*:/' .github/workflows/penpot-readonly-plugin.yml` | lists `build:` and `publish:` before the edit; only `build:` after |
| No write paths remain | `grep -rn "git push\|contents: write\|pages: write\|id-token: write" .github/workflows/` | no matches |
| No Pages leftovers | `grep -rn "deploy-pages\|upload-pages-artifact\|configure-pages\|github-pages" .github/workflows/` | no matches |
| Validate YAML | `python3 -c "import yaml,sys;d=yaml.safe_load(open('.github/workflows/penpot-readonly-plugin.yml'));print(sorted(d['jobs']))"` | `['build']` |
| Build job still builds | `(cd AetherAI && ./gradlew :app:compileFullDebugKotlin)` | `BUILD SUCCESSFUL` (sanity only; this plan changes no Kotlin) |

If `import yaml` raises `ModuleNotFoundError`, do not install packages. Instead run the two `grep` verifications plus `git diff --stat` (expect only deletions in the workflow, roughly 73 lines) and note in your report that YAML parsing was unavailable.

## Scope

**In scope** (the only files you should modify):

- `.github/workflows/penpot-readonly-plugin.yml` — delete the `publish` job only.
- `penpot-readonly-plugin/README.md` — correct the sentence that claims the workflow commits `dist/`.
- `plans/README.md` — mark Plan 004 REJECTED if the supersession check passes; otherwise record its verified completion.

**Out of scope** (do NOT touch, even though they look related):

- `penpot-readonly-plugin/dist/**` — do not regenerate, delete or reformat bundle files.
- `AetherAI/**` — including `PenpotBridgeManifestChecker.kt`. The pinned-commit URL is deliberate supply-chain hygiene.
- `ci/build_penpot_readonly_plugin.py`, `ci/validate_penpot_readonly_plugin.py`, `ci/penpot_readonly_hashes.py` — the build and validation steps still use them.
- Repository Pages settings, environments, or branch protection. Turning Pages on or off is an owner decision.
- `docs/**` — several archived handoffs mention plugin install URLs; they are history, not instructions.

## Git workflow

- Branch: `chore/004-drop-penpot-publish` from `main`.
- One commit is enough: `ci: drop the penpot publish job so no workflow writes to main`.
- Do not push or open a PR unless the operator instructed it. Do not merge.

## Steps

### Step 1: Delete the `publish` job

In `.github/workflows/penpot-readonly-plugin.yml`, delete from the line `  publish:` through the end of the file. The `build` job and its trailing artifact upload must remain, and the file must end immediately after the upload step's `retention-days: 30` line.

Do not delete or edit anything above line 78.

**Verify**: `grep -n "^  [a-z-]*:" .github/workflows/penpot-readonly-plugin.yml` → the only job-level key listed is `build:`.

### Step 2: Confirm no write capability is left in the workflow set

**Verify**:

```bash
grep -rn "git push\|contents: write\|pages: write\|id-token: write" .github/workflows/
```

→ no output, exit status 1.

```bash
grep -rn "deploy-pages\|upload-pages-artifact\|configure-pages\|github-pages" .github/workflows/
```

→ no output, exit status 1.

If either command still matches, the deletion was incomplete — fix it rather than editing the matched lines individually.

### Step 3: Correct the README claim

In `penpot-readonly-plugin/README.md`, replace the step 5 sentence at line 25 (currently claims the workflow commits `dist/` and attempts a Pages deployment) with:

```
5. Uploads the validated bundle as a workflow artifact. It does not commit `dist/` and does not deploy anything: to refresh `dist/`, run the build locally and open a pull request, so no automation can push to `main`.
```

Change nothing else in that file. The surrounding text about the raw-GitHub manifest route is still accurate.

**Verify**: `grep -n "Uploads the validated bundle" penpot-readonly-plugin/README.md` → one match, and `grep -n -i "commits \`dist/\`" penpot-readonly-plugin/README.md` → no match.

### Step 4: Validate the workflow file

**Verify**: `python3 -c "import yaml;d=yaml.safe_load(open('.github/workflows/penpot-readonly-plugin.yml'));print(sorted(d['jobs']))"` → `['build']`.

If PyYAML is unavailable, use the fallback in the commands table and state it in your report.

### Step 5: Confirm the diff is deletions plus one sentence

**Verify**: `git diff --stat` → `.github/workflows/penpot-readonly-plugin.yml` shows deletions only (no `+` lines except none), and `penpot-readonly-plugin/README.md` shows one line changed. `git status --porcelain` → no untracked files under `penpot-readonly-plugin/dist/`.

## Test plan

No new tests. This plan removes a job; there is no unit-testable surface. Two existing suites guard the part that must not change:

- `(cd AetherAI && ./gradlew :app:testFullDebugUnitTest --tests "com.aetherai.app.data.PenpotBridgeManifestCheckerTest")` → `BUILD SUCCESSFUL`. This proves the app still validates only pinned raw-GitHub URLs and still rejects Pages URLs, i.e. the removal cannot affect installed builds.
- `(cd AetherAI && ./gradlew :app:compileFullDebugKotlin)` → `BUILD SUCCESSFUL`.

## Done criteria

Machine-checkable. ALL must hold:

- [ ] `grep -n "^  publish:" .github/workflows/penpot-readonly-plugin.yml` → no match
- [ ] `grep -rn "git push" .github/workflows/` → no match
- [ ] `grep -rn "contents: write" .github/workflows/` → no match
- [ ] The Penpot workflow parses and its only job is `build`
- [ ] `PenpotBridgeManifestCheckerTest` passes
- [ ] `git status --porcelain` lists no file outside the in-scope list, and nothing under `penpot-readonly-plugin/dist/`
- [ ] `plans/README.md` status row updated

## STOP conditions

Stop and report back (do not improvise) if:

- Line 78 is not `  publish:` or the file is not 150 lines at the planned commit.
- A grep in step 2 still matches after deleting the job — something else in the workflow set also writes.
- You find any code, test, or workflow that reads a Pages URL for the plugin. Then removal changes behaviour and needs a decision, not an edit.
- The README's line 25 text differs from the description in step 3.
- You need to touch `dist/` or `PenpotBridgeManifestChecker.kt` to make something pass.
- Someone asks you to keep Pages deployment. That is a different plan: a deployment workflow that does not push to a branch.

## Maintenance notes

- Refreshing `dist/` is now manual: run `ci/build_penpot_readonly_plugin.py`, validate, commit on a branch, open a PR. If that becomes tedious, add a workflow that uploads an artifact and lets a human promote it — never one that pushes to `main`.
- The app reads a pinned commit, not the branch tip. Bumping `PINNED_PLUGIN_COMMIT` is a separate, reviewable change with its own hash expectations in `ci/penpot_readonly_hashes.py`.
- Reviewer should scrutinise: that the `build` job is untouched (it runs the validators and uploads the artifact) and that no `permissions:` block was accidentally deleted from it.
- Deferred: deleting the now-unused `environment: github-pages` environment in repository settings, and deciding whether Pages should exist at all.
