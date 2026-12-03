
### Build217 — in progress
- Bound and expire notification reply handles; remove handles on notification removal/disconnect and consume approved handles once.
- Require exact active owner-session approval at the final notification reply send boundary; expire pending reply approvals after 24 hours.
- Skip scheduled heartbeat work before reading private trigger rules or notification previews while the owner session is locked or guest.
- CI run #553 caught a patcher idempotency defect; the fix and latest Build215/216 patches are pushed, but a fresh manual workflow dispatch is required. No Build217 APK is declared verified.

