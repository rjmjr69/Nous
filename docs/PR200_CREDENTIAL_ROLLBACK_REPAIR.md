# PR #200 credential durability repair — 2026-12-14

Current code head before this note: `cba975fce7e71bc36f9b74e3115e9a0872c85ab4`.

- A credential write now snapshots the previous encrypted blob and its authoritative marker before attempting the new SharedPreferences commit.
- If the commit reports failure, the code immediately restores/removes both values in the SharedPreferences in-memory map and attempts a rollback commit.
- The exception records whether rollback reported durable success. MainActivity stops the remaining linked-account and ordinary settings writes in that same save transaction after a non-durable credential failure, preventing a later preference commit from flushing the rejected candidate.
- Tests cover restoration of previous provider and linked-account values/markers, a subsequent unrelated preference write, and a rollback operation whose durability result is uncertain.
- The earlier faulty test fixture was corrected to use a valid pass-through AEAD so the tests exercise publication/rollback policy rather than decryption failure.
- Fresh exact-head Full/Lite, process-death/no-replay, docs hygiene, continuity and CodeRabbit review are still required. Older runs do not validate this code head.
