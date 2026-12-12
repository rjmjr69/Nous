# docs/archive

Superseded documentation, kept for history and removed from the active set.

Nothing here is current. Files were moved on 2026-12-12 after the [forensic
audit](../ROADMAP.md) found that hand-written status documents had become the
main source of drift: the README was wrong about open PRs, ref counts and the
verified commit within hours of being written.

What replaced them:

- **Current state** — generated from CI runs and git tags/releases, not prose.
- **Decisions (planned)** — [docs/decisions/README.md](../decisions/README.md); no numbered records have been migrated yet.
- **Roadmap** — [docs/ROADMAP.md](../ROADMAP.md).
- **Module boundaries** — [docs/NOUS_PROJECT_MAP.md](../NOUS_PROJECT_MAP.md).
- **Security invariants** — [docs/NOUS_SECURITY_REVIEW_CHECKLIST.md](../NOUS_SECURITY_REVIEW_CHECKLIST.md).

The previous project map is preserved as [NOUS_PROJECT_MAP_HISTORICAL_2026-12-12.md](NOUS_PROJECT_MAP_HISTORICAL_2026-12-12.md). It contains historical branch/build snapshots and is not current.

Families moved here: per-build `STATUS` files, `HANDOFF` and `MASTER_HANDOFF`
variants, dated `BRANCH_INVENTORY` snapshots, GitHub `CLEANUP` and prune-audit
reports, `RESUME_READ_ORDER` lists, `SESSION_LOG` notes, artifact-verification
notes, historical README checkpoints, the documentation-completeness directive,
and the previous universal-assistant roadmap.

A file may leave this folder only by being rewritten into a test, a decision
record or a release body. Moving one back unchanged will fail the docs-hygiene
check.
