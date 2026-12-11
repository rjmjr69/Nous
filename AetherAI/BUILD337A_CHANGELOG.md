# Build337-A — background lifecycle coordinator

**Date:** December 11, 2026  
**Branch:** `feature/build337a-background-lifecycle-coordinator`  
**Base:** current `main`  
**Status:** First implementation committed; exact-head CI pending.

## Included

- Adds `NousApplication` as the minimal application process entry point.
- Reconciles persisted deep-control policy with the existing unique WorkManager heartbeat when the process starts.
- Reconciles again whenever `NousDeepControlGuard.savePolicy` persists an owner policy change.
- Keeps the heartbeat disabled by default; disabling the policy cancels the unique periodic work.
- Does not start a resident service, acquire a wake lock, poll, load a model, open a network socket, or execute a protected action.
- Adds the branch to the source CI push filter; PR validation targets main.

## Design notes

The Android process is disposable. This implementation only makes the scheduler reflect durable owner policy. The existing worker remains the only periodic schedule mechanism, with its 15–720 minute clamp and runtime owner-session check. It is not yet the durable general-purpose task queue described in the Build337 architecture.

## Validation required

- Full and Lite unit tests
- Android Lint
- Full and Lite debug APK assembly
- Manifest / application startup validation
- Device test: fresh install, launch, app process kill/restart, policy enable/disable, reboot, Doze, App Standby and emergency disarm
- Confirm no WorkManager heartbeat exists under default policy

No merge, release signing, or distribution is included.
