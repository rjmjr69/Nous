# Build321 changelog — process-death recovery proof

- Adds debug-only isolated-process probe service and foreground launcher for host-driven Android process death.
- Exercises real `AgentToolRegistry` approval and idempotency journal using an encrypted DataStore-backed journal.
- Host starts a consequential local-write handler, records one side effect, force-stops the complete package, starts a new process, and retries the same task/step.
- Requires replay rejection before handler invocation, unchanged journal state, different process IDs and final side-effect count exactly one.
- Debug-only launcher/service are declared in `src/debug`; no release manifest component or production permission is added.
- Host emulator ABI override adds x86_64 only when `-PnousHostEmulator=true` is explicitly passed to the process-death CI install task. Normal builds and release variants remain ARM64-only.
