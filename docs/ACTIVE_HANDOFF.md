# Live checkpoint — 2026-12-30T00:51:45Z

**Live main:** `112e4dbe94bca51975d0beaebeabbab14a146a21` (PR #345 merge). **Active integration candidate:** PR #348, branch `chore/docs-audit-mainline-20261227`, recorded code candidate head `ebd9f486863d30bc926546ced76d145e814b2713` (the PR branch has later ledger-only commits). Integrated app: **Build396 / 1.10.342 / versionCode 396**. Build396 is DEBUG_TEST_ONLY, not production-signed or owner-device accepted. Preserve Build380.

## PR #349 A2A endpoint-pairing hardening
- Branch `feature/a2a-agent-workspace-current-main-20261227`, exact source head `06a6f4ddedf782c976647e6ed0b2983cc76b8933`; base main `112e4dbe94bca51975d0beaebeabbab14a146a21`, 24 ahead / 0 behind.
- Pairing now pins the canonical full selected endpoint URL plus the Agent Card fingerprint. Same-origin path substitution cannot inherit an existing pairing; encrypted registry schema is version 2 and older/unverified records fail closed.
- Regression coverage added in `A2aAgentPairingStoreTest`; milestone documentation updated. Exact-head Docs Hygiene run `52649338508` and Agent Continuity run `52649338499` passed. Android Full/Lite run `52649338494` and process-death/no-replay run `52649338497` are still running.
- PR #349 remains draft. Independent security/code review and owner Galaxy S23 acceptance remain pending; no merge, signing or release is claimed. Build380 remains untouched.

---

