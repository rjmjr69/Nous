# Build227 Changelog

**NOUS 1.10.181 / versionCode 227**  
**Branch:** feature/build227-action-provenance-envelope

## Added

- Host-generated Action Authorization Envelope binding task, step, user intent, tool, exact argument hash, target, destination, data provenance, estimated cost and paid-use authorization.
- Typed provenance origin and sensitivity labels.
- Task-scoped in-memory provenance ledger for verified tool outputs.
- Provenance capture only after independent result verification; task provenance clears on completion, failure, block or cancellation.
- Host policy denies guest/no-owner execution, expired envelopes and financial actions without explicit paid-use authorization.
- External writes, destructive actions, financial actions and sensitive/unknown provenance sent to external destinations require owner approval.
- Approval request equality binds intent, target, destination, provenance and cost in addition to task, step, tool and arguments.
- Consequential tool declarations now require explicit target/destination metadata.

## Changed

- AgentTaskExecutor passes the original task goal as intent, propagates verified provenance and clears the task ledger in a finally block.
- Runtime web-search and source-preview outputs now carry external-content provenance descriptors.
- Approval grant tests and tool/task executor tests updated for exact envelope binding.

## Known limitations

- This build does not add a new external-write integration or approval screen.
- Provenance coverage is limited to selected tool outputs; it is not full Android app taint tracking.
- Exact-value matching does not detect every paraphrase or semantic reconstruction.
- The envelope is a host in-process control, not an OS-enforced executable add-on sandbox.

## Verification state

31 targeted local regression tests passed. GitHub Actions run #613 passed the full Android compile/unit-test task, CodeQL, Android Lint and APK generation. APK SHA-256: `b224f30315f1397443972ea538def0e583b2d3390876b1bae578b1f536a644cb`. Physical-device acceptance and Dropbox archival remain pending.
