# Plan 002: Make `main` require the always-running integration gate and block admin bypass

> **Executor instructions**: Follow this plan step by step. Run every verification command and confirm the expected result before moving to the next step. If anything in the "STOP conditions" section occurs, stop and report — do not improvise. When done, update the status row for this plan in `plans/README.md` — unless a reviewer dispatched you and told you they maintain the index.
>
> **Drift check (run first)**: `git diff --stat 8e55ac3e..HEAD -- .github/workflows/build.yml .github/workflows/agent-process-death.yml`
> The required-check names come from these files. If either changed, re-read the job `name:` values before running step 2 and treat a mismatch as a STOP condition.

## Status

- **Priority**: P1
- **Effort**: S
- **Risk**: MED
- **Depends on**: none
- **Category**: dx
- **Planned at**: commit `8e55ac3e`, 2026-12-12

## Why this matters

The settings described below are a historical snapshot from commit 8e55ac3e, not verified current state. Main has since advanced to b46f8ec9. Re-read all settings before any write. The Android build workflow has a path filter, so docs-only PRs do not run the Android build check. This plan is BLOCKED until an always-running integration gate is merged and verified on both docs-only and application-code PRs. Never require the path-filtered Android job directly.

Once the always-running gate exists, this is an owner-admin settings operation. Do not improvise around missing admin access.

## Current state

Historical facts at 8e55ac3e (not current state): main had no required status checks, administrators were exempt, one approval was required despite one write collaborator, workflow tokens defaulted to write, and workflow tokens could approve pull requests. Re-read every setting with owner-admin access before changing anything.

- `main` protection: pull request reviews required (`required_approving_review_count: 1`), **no required status checks**, `enforce_admins: false`, no dismissal-on-push, conversation resolution not required, force pushes and deletions unrestricted.
- Only collaborator with write access: `rjmjr69`. There is no second reviewer available.
- Actions are permitted to approve pull requests (`can_approve_pull_request_reviews: true`) and default workflow token permissions are `write`.
- Workflow files and the job names that become check contexts:

```yaml
# .github/workflows/build.yml:28-30
jobs:
  build:
    name: Verify source, test, lint and build Full/Lite APKs
```

```yaml
# .github/workflows/agent-process-death.yml:36-38
jobs:
  process-death:
    name: Force-stop app process and verify no replay
```

The process-death workflow is path-filtered and must be required conditionally through the integration gate only for changes within its tested scope. Do not add it as a universal branch-protection context.

Design decisions baked into this plan, so the executor does not have to re-litigate them:

- Required check context: the exact always-running integration-gate context observed on main after that workflow is merged. Never require the path-filtered Android build job directly. Adding a failing job to required contexts blocks every merge and gets the protection removed again by hand.
- Re-read the number of independent write-capable collaborators. If there is only one, set `required_approving_review_count: 0`; if there are at least two independent reviewers, require one approval. Never require an approval that nobody can provide. In either case, require conversation resolution and the always-running integration gate.
- `enforce_admins: true`: the point is that the owner cannot merge red either. If the owner needs an exception, they disable the check explicitly and visibly, which is the audit trail we want.

## Commands you will need

| Purpose | Command | Expected on success |
|---------|---------|---------------------|
| Read current protection | `gh api repos/rjmjr69/nous/branches/main/protection` | JSON, exit 0 |
| Read check-run names on `main` | `gh api "repos/rjmjr69/nous/commits/main/check-runs?per_page=100" --jq '.check_runs[].name'` | one name per line, includes `NOUS integration gate` |
| Apply protection | `gh api -X PUT repos/rjmjr69/nous/branches/main/protection --input /tmp/protection.json` | JSON echoes the new settings, exit 0 |
| Verify after write | `gh api repos/rjmjr69/nous/branches/main/protection --jq '{checks: .required_status_checks, admins: .enforce_admins.enabled, reviews: .required_pull_request_reviews.required_approving_review_count}'` | see step 3 |

All commands need `gh` authenticated with admin rights on `rjmjr69/nous`. Do not run `gh auth status`. A `404` on the protection endpoint can mean insufficient rights rather than "not protected" — if the read fails, STOP.

## Scope

**In scope** (the only things you should change):

- Repository branch-protection settings for `main` via the API.
- `/tmp/protection.json` and `/tmp/protection-rollback.json` (scratch files, not committed).
- `plans/README.md` — update this plan's status row after owner-side settings are read back.

**Out of scope** (do NOT touch, even though they look related):

- `.github/workflows/*` — no workflow edits here. `agent-process-death` is failing; fixing it is separate work.
- Actions permissions, secrets, or `sha_pinning_required` — that is plan 003.
- Opening or merging any pull request. This plan must not merge anything to `main`.
- Tags, releases, or rulesets. Only classic branch protection is in scope; do not migrate to repository rulesets in the same change.

## Git workflow

No repository files change, so no branch and no commit are required. If the operator wants a record, append the before/after JSON to the PR description of a docs-only follow-up — do not invent a file in the repo for it.

## Steps

### Step 1: Verify the always-running gate before touching settings

```bash
gh api "repos/rjmjr69/nous/commits/main/check-runs?per_page=100" --jq '.check_runs[].name' | sort -u
```

**Verify**: output contains the exact gate context `NOUS integration gate` (or the exact name observed from the merged gate workflow). Then run `gh pr checks <DOCS_ONLY_PR_NUMBER> -R rjmjr69/nous` and `gh pr checks <APPLICATION_PR_NUMBER> -R rjmjr69/nous`. The same gate must be successful for both; the app PR must also have successful exact-head Android CI. If the gate is absent or a docs-only PR remains pending, STOP.

### Step 2: Capture the current protection for rollback

```bash
gh api repos/rjmjr69/nous/branches/main/protection > /tmp/protection-before.json
```

**Verify**: `python3 -c "import json;d=json.load(open('/tmp/protection-before.json'));print(sorted(d))"` → prints a key list that includes `required_status_checks` and `enforce_admins`.

Keep this file until step 4 passes. It is the rollback input if the write locks the owner out of merging.

### Step 3: Write the new protection

Create `/tmp/protection.json` exactly as below (only the check context name from step 1 may be substituted):

```json
{
  "required_status_checks": {
    "strict": true,
    "contexts": ["NOUS integration gate"]
  },
  "enforce_admins": true,
  "required_pull_request_reviews": {
    "dismiss_stale_reviews": true,
    "require_code_owner_reviews": false,
    "required_approving_review_count": 0,
    "require_last_push_approval": false
  },
  "restrictions": null,
  "required_conversation_resolution": true,
  "allow_force_pushes": false,
  "allow_deletions": false
}
```

Then:

```bash
gh api -X PUT repos/rjmjr69/nous/branches/main/protection --input /tmp/protection.json
```

`strict: true` means the branch must be up to date with `main` before merging. That is intentional: it is what makes a stacked PR impossible to merge on stale evidence. Expect some open PRs to need an update-branch click afterwards.

**Verify**: the command exits 0 and its JSON output shows `"strict": true` under `required_status_checks`.

### Step 4: Verify the resulting state, from a fresh read

If rollback is needed, do not send the GET response directly to PUT: fields such as enforce_admins and allow_force_pushes are objects in GET responses but booleans in PUT payloads. Convert the saved response with this deterministic procedure:

```bash
python3 - <<'PY'
import json
src = json.load(open("/tmp/protection-before.json"))
checks = src.get("required_status_checks")
reviews = src.get("required_pull_request_reviews")
restrictions = src.get("restrictions")
payload = {
    "required_status_checks": None if checks is None else {"strict": bool(checks.get("strict", False)), "contexts": checks.get("contexts", [])},
    "enforce_admins": bool(src.get("enforce_admins", {}).get("enabled", False)),
    "required_pull_request_reviews": None if reviews is None else {
        "dismiss_stale_reviews": bool(reviews.get("dismiss_stale_reviews", False)),
        "require_code_owner_reviews": bool(reviews.get("require_code_owner_reviews", False)),
        "required_approving_review_count": int(reviews.get("required_approving_review_count", 0)),
        "require_last_push_approval": bool(reviews.get("require_last_push_approval", False)),
    },
    "restrictions": None if restrictions is None else {
        "users": [x["login"] for x in restrictions.get("users", [])],
        "teams": [x["slug"] for x in restrictions.get("teams", [])],
        "apps": [x["slug"] for x in restrictions.get("apps", [])],
    },
    "required_conversation_resolution": bool(src.get("required_conversation_resolution", {}).get("enabled", False)),
    "allow_force_pushes": bool(src.get("allow_force_pushes", {}).get("enabled", False)),
    "allow_deletions": bool(src.get("allow_deletions", {}).get("enabled", False)),
}
json.dump(payload, open("/tmp/protection-rollback.json", "w"), indent=2)
PY
gh api -X PUT repos/rjmjr69/nous/branches/main/protection --input /tmp/protection-rollback.json
```

Then perform a fresh GET and compare every restored value with the original snapshot. If conversion or PUT fails, stop and ask the owner.

```bash
gh api repos/rjmjr69/nous/branches/main/protection \
  --jq '{contexts: .required_status_checks.contexts, strict: .required_status_checks.strict, admins: .enforce_admins.enabled, reviews: .required_pull_request_reviews.required_approving_review_count, conversation: .required_conversation_resolution.enabled, force: .allow_force_pushes.enabled, deletions: .allow_deletions.enabled}'
```

**Verify**: output matches all of:

- `contexts` == `["NOUS integration gate"]` (or the exact stable gate context verified in Step 1)
- `strict` == `true`
- `admins` == `true`
- `reviews` == `0` and stale reviews are dismissed and stale reviews are dismissed
- `conversation` == `true`
- `force` == `false`
- `deletions` == `false`

If any value differs, re-read `/tmp/protection-before.json`. Decide with the operator whether to retry the PUT or restore the old protection; do not leave a half-applied state.

### Step 5: Confirm a merge is still possible in principle

Do not merge anything. Instead confirm the gate is wired, not just stored:

```bash
gh pr view <DOCS_ONLY_PR_NUMBER> -R rjmjr69/nous --json number,mergeStateStatus,statusCheckRollup
gh pr view <APPLICATION_PR_NUMBER> -R rjmjr69/nous --json number,mergeStateStatus,statusCheckRollup
```

**Verify**: the command returns JSON. Both PRs must show the integration-gate context successful. The app PR must also show exact-head Android CI success; a docs-only PR must not remain pending.

## Test plan

No code tests. The verification is the four API reads above plus one observed PR merge-state. A settings change that is not read back is not verified.

## Done criteria

Machine-checkable. ALL must hold:

- [ ] Step 1 output contains the exact context string
- [ ] Step 4 `--jq` output matches every expected value, including `reviews == 0` and `admins == true`
- [ ] `git status --porcelain` shows no repository change from this plan
- [ ] No pull request was merged and no workflow file was edited
- [ ] `plans/README.md` status row updated

## STOP conditions

Stop and report back (do not improvise) if:

- The check name from step 1 does not match the exact string in step 3.
- `gh api` on the protection endpoint returns 404 or 403 (rights, not state).
- The PUT succeeds but step 4 shows a value different from the payload after one retry.
- Any open PR that is currently mergeable becomes blocked specifically because `strict: true` demands an up-to-date branch, and the operator has not agreed to that consequence — report the list instead of merging or rebasing anything.
- You are tempted to add `Force-stop app process and verify no replay` to `contexts` because it "should" be required. It is currently red; adding it is a separate decision.

## Maintenance notes

- When agent-process-death has been green for a stretch of mainline merges, extend the integration gate to require it for the relevant runtime changes. Do not add a path-filtered job directly as a universal required context.
- If an independent reviewer becomes available, require one approval; stale reviews should remain dismissed. Re-read collaborator access before choosing the count.
- Reviewer should scrutinise: the deliberate `0` reviews (do not "restore" it to 1 without adding a reviewer), and that only the build job was made required while the flaky job stayed out.
- Deferred: squash-only / linear-history enforcement, and migration to repository rulesets. Both need a merge-method decision first.
