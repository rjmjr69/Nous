# Just-in-Time Android Capability Permission Readiness — Design

**Date:** 2026-12-17  
**Status:** Owner-approved Phase 3 foundation; pure resolver implemented, UI integration remains future work.

## Problem

NOUS has a typed NousCapabilityRegistry with 17 capability descriptors and an existing owner-grant policy/store. However, owner authorization, Android runtime permission state, special Settings access, minimum API level and user-selected URI grants are different facts. A single boolean "available" cannot tell the UI what the owner must do next. Asking for every permission at first launch would conflict with the install-and-use objective.

## Design

Add AndroidCapabilityReadinessResolver as a pure policy layer. It accepts an immutable AndroidCapabilityAccessSnapshot supplied by the host and returns one of:
- READY
- NEEDS_RUNTIME_PERMISSION
- NEEDS_SPECIAL_SETTINGS_ACCESS
- NEEDS_SYSTEM_BOUND_SERVICE
- NEEDS_USER_SELECTION
- MISSING_MANIFEST_DECLARATION
- UNSUPPORTED_API

It returns exact missing manifest/runtime permissions, settings action, rationale, API floor and whether the descriptor requires per-action owner approval.

## Separation of authorities

- Android readiness answers whether Android prerequisites are currently satisfied.
- NousCapabilityAuthorizationPolicy answers whether NOUS owner policy/grants permit the capability for this task.
- AgentToolRegistry and AgentTaskExecutor remain the only execution authorities.
- A ready Android permission never grants owner approval.
- Owner approval never manufactures an Android permission.
- The resolver never launches runtime permission dialogs, Settings, or URI pickers.

## UX contract

Only call this resolver when a task actually needs a capability. Show the single missing prerequisite and why it is needed. For runtime permission, the host may then request that exact permission. For special settings, offer the exact settings action with an explanation. For user-selected files, launch Android's picker rather than request broad storage access. If the manifest lacks a required permission, report an app/build configuration issue; do not repeatedly prompt the owner. Unsupported API requirements remain unavailable without a permission prompt.

## Tests

Pure tests cover undeclared runtime permissions, declared-but-ungranted runtime permissions, granted access plus separate per-action approval, special settings, user-selected URI grants, normal install-time permissions and unsupported API levels.

## Non-goals

No first-launch permission sweep, no automatic permission request, no new manifest permission, no new Android dependency, no permission bypass, no change to existing owner grant semantics, and no UI expansion in this increment.
