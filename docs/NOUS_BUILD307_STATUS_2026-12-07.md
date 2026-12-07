# NOUS Build307 status — December 7, 2026

## Candidate

- Branch: feature/build307-agent-tasks-workcenter-shortcut
- Base: Build306 branch feature/build306-agent-dispatch-idempotency-enforcement
- Version: 1.10.294 / versionCode 307
- Planned PR: #57, draft; created after source review.

## Implemented

- Adds an optional full-width "Work Center overview" OutlinedButton at the top of AgentTasksScreen.
- The button renders only when the host supplies onOpenWorkCenter.
- MainActivity wires the callback through the existing navigateToTab("Work Center") navigation path.
- Preserves existing Tasks content: approval cards, encrypted private notes, task inbox, job cancellation/history and recent task activity.
- Uses native Material 3 button semantics and touch-target behavior.
- No automatic task execution, auto-send or approval behavior.

## Validation

- Build307 source changes are small and limited to AgentTasksScreen, MainActivity and version metadata, plus changelog.
- Fresh versionCode-307 Full/Lite tests, Android Lint and debug APK assembly are pending.
- Build306 branch CI #1959 remains a separate prerequisite; do not merge Build307 before Build306 integration.

## Safety

No new Android permissions, provider access, paid API behavior, background execution, automatic retry, auto-resume, external-write scope or release signing.
- Physical phone acceptance remains pending.
