# Android assistant-role and AppFunctions capability probe

**Status:** experimental PR #212; diagnostics-only. It does not request a role, grant permissions, discover another app's functions or invoke cross-app actions.

## What the probe reports

- Android SDK level and whether the AppFunctions API classes are present.
- Whether NOUS's own AppFunctionService is declared and its runtime enablement gate is open.
- Whether the platform exposes the default-assistant role and whether NOUS currently holds it.
- Whether EXECUTE_APP_FUNCTIONS and EXECUTE_APP_FUNCTIONS_SYSTEM are actually granted.

The probe deliberately keeps assistant-role status separate from the privileged AppFunctions permissions. Holding ROLE_ASSISTANT is not proof that cross-app AppFunctions invocation is authorized. Every future cross-app function still needs a host adapter, source trust classification, owner authorization, scope checks and result verification.

## Platform boundaries

- RoleManager and ROLE_ASSISTANT are API 29+; all access is runtime guarded.
- AppFunctions support is gated to the relevant Android API level and library availability.
- NOUS may expose its own approved AppFunctions without claiming that it can invoke arbitrary functions in other apps.
- Cross-app/system AppFunctions permissions are not ordinary runtime permissions. A normal app must not assume it can self-grant them.
- The probe is read-only and must not open a role-request dialog automatically.

## Validation checkpoint

- PR #212 exact head at this checkpoint: 26b9c48aac7a21854202145afb556a0e82341952.
- Android Full/Lite CI, lint, APK assembly, size budgets and SBOM/OSV passed: run 49980150781, job 154059049241.
- Process-death/no-replay failed during emulator startup: repeated ANRs and restarts of com.android.phone prevented the foreground launcher from starting. This is an emulator infrastructure failure, not evidence that the NOUS probe assertion failed.
- Physical Android 16/17 device verification remains required before any assistant-role or AppFunctions capability is exposed in product UI.

## References

- Android AppFunctions: https://developer.android.com/guide/appfunctions
- Android RoleManager: https://developer.android.com/reference/android/app/role/RoleManager
- Android assistant role: https://developer.android.com/reference/android/app/role/RoleManager#ROLE_ASSISTANT
- Android permissions: https://developer.android.com/guide/topics/permissions/overview
