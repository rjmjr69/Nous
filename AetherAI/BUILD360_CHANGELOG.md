# Build360 — clean-mainline process-death recovery proof

**Branch:** `security/build360-process-death-clean-mainline`  
**Base:** current main  
**Purpose:** revalidate the Build321 force-stop/replay proof without the stale 17-ahead / 6-behind branch ancestry.

## Scope
- Debug-only launcher Activity and internal non-exported probe Service.
- Debug-only manifest; exported launcher is gated by `android.permission.DUMP`, service remains `exported=false`.
- Host-controlled AOSP API 35 emulator workflow with x86_64 added only when `-PnousHostEmulator=true` is explicitly passed.
- Encrypted DataStore idempotency journal and real AgentToolRegistry local-write handler.
- Host force-stops the complete package, starts a new process, retries the same task/step and requires the handler count to remain exactly one.
- Cleanup is limited to a unique per-run journal/counter and result files.

## Safety
No release manifest component, production permission, release ABI or signing behavior changes. The test launcher and service exist only in the debug source set. No real external action is executed.

## Validation
Fresh exact-head source CI and host emulator process-death workflow required. Acceptance requires distinct process IDs, replay rejection, unchanged encrypted journal state, review state retained and side-effect count exactly one.
