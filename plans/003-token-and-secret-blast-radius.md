# Plan 003: Cut the token and secret blast radius

> **Executor instructions**: Follow this plan step by step. Run every verification command and confirm the expected result before moving to the next step. Steps marked **OWNER** change data only the repository owner controls, or destroy values that cannot be recovered — stop at those and report instead of running them. If anything in the "STOP conditions" section occurs, stop and report — do not improvise. When done, update the status row for this plan in `plans/README.md` — unless a reviewer dispatched you and told you they maintain the index.
>
> **Drift check (run first)**: `git diff --stat 8e55ac3e..HEAD -- .github/workflows/`
> If any workflow changed, re-read the `permissions:` blocks and the `uses:` pins before step 2; treat any unpinned action as a STOP condition.

## Status

- **Priority**: P1
- **Effort**: S
- **Risk**: MED
- **Depends on**: plans/002-required-checks-and-admin-bypass.md
- **Category**: security
- **Planned at**: commit `8e55ac3e`, 2026-12-12

## Why this matters

Three settings currently combine into a large blast radius for a repository that only has one maintainer and no release process:

1. The default token for every workflow is **read-write**, so any newly added workflow silently gains push rights without anyone choosing it.
2. Workflows are allowed to **approve pull requests**, so a compromised or careless workflow can satisfy the review requirement that is the only gate `main` has.
3. Action versions are **not required to be SHA-pinned**, so a moved tag can change what runs with that token.

Separately, seven repository secrets exist, at least three of which nothing references (`DROPBOX_*`), and the signing material is split across four secrets with no stated rotation. Unused secrets are pure liability: they are readable by any workflow that runs on a branch, and they are the first thing an attacker with workflow rights takes.

This plan narrows the defaults and the pinning rule. It does not delete or rotate secrets — those steps need owner-held values and are marked **OWNER**.

## Current state

Historical snapshot observed via the GitHub API on 2026-12-12 at `8e55ac3e`. Main has since advanced to `b46f8ec9`; re-read live settings before any write and do not assume these values remain current.

- `actions/permissions/workflow`: `default_workflow_permissions: "write"`, `can_approve_pull_request_reviews: true`.
- `actions/permissions`: `enabled: true`, `allowed_actions: "all"`, `sha_pinning_required: false`.
- Repository secrets (names only, values never read): seven, including three `DROPBOX_*` entries not referenced by any workflow or script, and four `NOUS_DEV_SIGNING_*` entries.
- Every `uses:` in `.github/workflows/*.yml` is already a 40-character SHA at this commit — verified with `grep -rn "uses:" .github/workflows/*.yml | grep -v "@[0-9a-f]\{40\}"` returning nothing. Pinning enforcement therefore changes no current file.
- Workflow `permissions:` blocks today:

```yaml
# build.yml:22 and agent-process-death.yml:30 and penpot-readonly-plugin.yml:29
permissions:
  contents: read
```

```yaml
# penpot-readonly-plugin.yml:86-89, job-level, publish job only
    permissions:
      contents: write
      pages: write
      id-token: write
```

Job-level `permissions:` overrides the repository default, so switching the default to `read` does not break any existing job. Plan 004 removes the `publish` job that carries the write permissions.

## Commands you will need

| Purpose | Command | Expected on success |
|---------|---------|---------------------|
| Read workflow-token defaults | `gh api repos/rjmjr69/nous/actions/permissions/workflow` | JSON with `default_workflow_permissions` |
| Set workflow-token defaults | `gh api -X PUT repos/rjmjr69/nous/actions/permissions/workflow -F default_workflow_permissions=read -F can_approve_pull_request_reviews=false` | exit 0, empty body |
| Read actions permissions | `gh api repos/rjmjr69/nous/actions/permissions` | JSON with `enabled`, `allowed_actions`, `sha_pinning_required` |
| Set SHA pinning | `gh api -X PUT repos/rjmjr69/nous/actions/permissions --input /tmp/actions-permissions.json` | exit 0, empty body |
| List secret names | `gh secret list -R rjmjr69/nous` | names + updated timestamps, never values |
| Find secret usage | `rg -n "DROPBOX_|NOUS_DEV_SIGNING_" .github ci AetherAI --glob '!**/build/**'` | the referencing files, or nothing |

`gh secret list` shows names and timestamps only; `gh` cannot read secret values and must not try. Never paste a secret value into a command, a file in the repo, a PR description or an issue.

## Scope

**In scope**:

- Repository-level Actions settings via the API (workflow token defaults, SHA-pinning requirement).
- `/tmp/actions-permissions.json` (scratch, not committed).
- `plans/README.md` — update this plan's status row after owner-side settings are read back.

**Out of scope** (do NOT touch, even though they look related):

- Deleting or rotating any secret. **OWNER** steps only, listed separately below.
- Editing any workflow file. Plan 004 removes the Penpot `publish` job; do not fold it in here.
- `allowed_actions` — currently `all`. Narrowing to a GitHub-owned allowlist is a real improvement but needs an inventory of every action used across branches; guessing breaks builds on branches you cannot see.
- Environment secrets, deploy keys, or organisation-level settings.
- Anything under `AetherAI/` source.

## Git workflow

No repository files change. No branch, no commit, no PR. Record the before/after in the PR or issue that tracks Phase 0 if the operator asks for one.

## Steps

### Step 1: Record the current settings

```bash
gh api repos/rjmjr69/nous/actions/permissions/workflow > /tmp/workflow-perms-before.json
gh api repos/rjmjr69/nous/actions/permissions > /tmp/actions-perms-before.json
```

**Verify**: both files parse — `python3 -c "import json;[print(json.load(open(p))) for p in ['/tmp/workflow-perms-before.json','/tmp/actions-perms-before.json']]"` → two dicts printed, exit 0.

### Step 2: Default the workflow token to read-only

```bash
gh api -X PUT repos/rjmjr69/nous/actions/permissions/workflow \
  -F default_workflow_permissions=read \
  -F can_approve_pull_request_reviews=false
```

**Verify**:

```bash
gh api repos/rjmjr69/nous/actions/permissions/workflow \
  --jq '{default: .default_workflow_permissions, approve: .can_approve_pull_request_reviews}'
```

→ `{"approve":false,"default":"read"}` (key order may differ).

Now confirm nothing depended on the write default by checking that each workflow either declares `permissions:` at job or workflow level, or does not write:

```bash
rg -n "^permissions:|^    permissions:" .github/workflows/*.yml
```

**Verify**: every workflow file appears at least once. If a file has no `permissions:` block at all, read it and confirm it performs no write; if it does write, STOP and report instead of adding permissions yourself.

### Step 3: Require SHA-pinned actions

Create `/tmp/actions-permissions.json` with the current `enabled` and `allowed_actions` values from `/tmp/actions-perms-before.json`, and `sha_pinning_required` set to `true`:

```json
{
  "enabled": true,
  "allowed_actions": "all",
  "sha_pinning_required": true
}
```

```bash
gh api -X PUT repos/rjmjr69/nous/actions/permissions --input /tmp/actions-permissions.json
```

**Verify**: `gh api repos/rjmjr69/nous/actions/permissions --jq '{enabled, allowed_actions, sha_pinning_required}'` → `sha_pinning_required` is `true` and `allowed_actions` is unchanged from the before-file.

### Step 4: Inventory secrets without exposing values

```bash
gh secret list -R rjmjr69/nous
rg -n "DROPBOX_|NOUS_DEV_SIGNING_" .github ci AetherAI --glob '!**/build/**' || true
```

**Verify**: you can state, per secret name, either the file that references it or "no reference found". Write that mapping in your report. Do not print any value — `gh` cannot, and none may be inferred.

### Step 5 (**OWNER**): Retire unused secrets and consolidate signing material

Do not run this step. Hand it to the repository owner with the step 4 mapping:

- Delete each `DROPBOX_*` secret that step 4 found unreferenced: `gh secret delete <NAME> -R rjmjr69/nous`. Irreversible: the value is gone, and re-adding requires the owner's Dropbox app credentials.
- Decide the signing story for `NOUS_DEV_SIGNING_*`: either regenerate all four values and record a rotation date, or delete the unused ones. Four signing secrets with no rotation record is how a build signs with something nobody can reproduce.
- Confirm no secret is referenced from a branch that is about to be deleted.

The executor's job for this step is to report and stop.

## Test plan

No code tests. The verification is the read-back after each write in steps 2 and 3, plus the step 4 mapping. A settings change whose read-back is not captured is not verified.

## Done criteria

Machine-checkable. ALL must hold:

- [ ] `gh api repos/rjmjr69/nous/actions/permissions/workflow --jq .default_workflow_permissions` → `read`
- [ ] `gh api repos/rjmjr69/nous/actions/permissions/workflow --jq .can_approve_pull_request_reviews` → `false`
- [ ] `gh api repos/rjmjr69/nous/actions/permissions --jq .sha_pinning_required` → `true`
- [ ] `gh api repos/rjmjr69/nous/actions/permissions --jq .allowed_actions` matches `/tmp/actions-perms-before.json`
- [ ] Every workflow file has a `permissions:` block or is documented in your report as write-free
- [ ] Secret inventory reported by name only; no value appears in any output you produced
- [ ] `git status --porcelain` shows no repository change from this plan
- [ ] `plans/README.md` status row updated, with the OWNER items named as outstanding

## STOP conditions

Stop and report back (do not improvise) if:

- Any `uses:` in `.github/workflows/*.yml` is not a 40-character SHA (pinning enforcement would break that workflow).
- A workflow has no `permissions:` block and clearly writes (pushes, comments, releases).
- `allowed_actions` in the before-file is anything other than `all` — the payload in step 3 would then narrow it by accident.
- Applying step 2 or 3 changes branch-protection behaviour or blocks a currently green workflow — report which, do not "fix" it by reverting the default to `write`.
- You are asked (or tempted) to read, print, or move a secret value. That is out of bounds for this plan and for an agent generally.
- Step 4 shows a `DROPBOX_*` secret that is referenced. Then the deletion recommendation is wrong; report the file instead of proposing deletion.

## Maintenance notes

- The signing secrets are the long-term problem, not the unused ones. The owner should decide: one debug signing identity for CI artifacts, or none at all. Four `NOUS_DEV_SIGNING_*` values with no rotation date will outlive whoever added them.
- Once every branch's workflows have been inventoried, narrow `allowed_actions` from `all` to `selected` with GitHub-owned + a short allowlist. Deferred because branches outside `main` may use actions you cannot see from here.
- Reviewer should scrutinise: that `can_approve_pull_request_reviews: false` does not stop a human approving (it does not — it stops workflow tokens), and that no workflow silently gained or lost rights via the default change.
- Follow-up deferred: dependency review / Dependabot for Actions, and a rotation calendar for signing material.
