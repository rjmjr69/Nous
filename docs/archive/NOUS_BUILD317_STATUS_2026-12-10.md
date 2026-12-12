# NOUS Build317 status — December 10, 2026

## Candidate

- Branch: integration/build317-mainline-tasks-workcenter-port-v2
- Base: Build316 clean-mainline integration candidate PR #66 / branch integration/build316-mainline-agent-dispatch-port.
- Version: 1.10.304 / versionCode 317.
- Scope: Build307 Work Center shortcut ported onto the Build316 clean-mainline agent-dispatch base.

## Implemented

- Adds optional full-width Work Center overview action to AgentTasksScreen.
- Action appears only when the host supplies onOpenWorkCenter.
- MainActivity wires it to the existing navigateToTab("Work Center") route.
- Existing task history, approvals, private notes, task inbox and job actions remain unchanged.
- Uses Material 3 OutlinedButton semantics and touch target.
- No new permission, provider, background behavior, paid route, tool capability or external-write scope.

## Validation

- Original Build307 PR #57 passed exact-head push #1961 and PR #1962.
- This Build317 clean-mainline stack must pass its own exact-head PR CI; no APK or green status is claimed yet.
- PR #67 will target Build316 PR #66 so the dependency is explicit.
- Physical phone acceptance remains outstanding.

## Next

After Build317 passes, selectively port Build308 owner action-outcome review, then Build309 provenance summaries. Continue the validated Build310/311/312/313/314/315 work in dependency order, preserving sibling changes and running combined validation before merge review.
