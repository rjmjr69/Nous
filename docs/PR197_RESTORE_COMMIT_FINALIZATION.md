# PR #197 backup restore finalization repair — 2026-12-14

## Verified changes in the current branch

- Restore is blocked while `busy` or `activeReplyJob` is active, preserving a streamed reply and its autosave.
- Active and legacy conversation index/message reads check `ConversationStore.lastReadError` before accepting snapshots.
- Memory facts are refreshed only when the restore actually contains a memory payload; untouched local memory is not a prerequisite for restoring older backups.
- Restore state is staged for post-commit UI publication.
- Emulator unlock input is bounded with `timeout 30` so a stuck ADB input service cannot consume the entire process-death job.

## Additional repair in this branch

The restore handler now distinguishes a committed transaction from a pre-commit failure:
- After the durable COMMITTED marker is written, later summary/presentation errors never enter the rollback path.
- Secure journal cleanup is checked in both legacy and encrypted restore paths.
- If cleanup cannot complete, the restore remains committed and the owner is told cleanup is pending; restarting NOUS retries cleanup before another restore.
- Post-commit panel refresh errors append a warning rather than pretending the restore was rolled back.

## Cross-branch dependencies and remaining review

- Pending-action item mutations must be reconciled with PR #195's serialized, re-read-before-write queue operations. Do not port a stale whole-list writer over those APIs.
- The HTML parser findings in this branch are being repaired separately in PR #199. Do not merge this branch's older parser implementation over the newer bounded CDATA segment scanner.
- Credential save/rollback changes must be reconciled with PR #200 before merge; do not select either MainActivity or SecureKeyVault wholesale.
- This branch remains 5 commits behind and 36 ahead of current main, with a dirty/diverged comparison. It is not merge-ready.
- Fresh exact-head Full/Lite, process-death/no-replay, docs hygiene, continuity and CodeRabbit review are required after conflict reconciliation.
