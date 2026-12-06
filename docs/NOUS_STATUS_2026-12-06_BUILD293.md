
## Build294 integration merge — PR #20

- PR #20 passed both exact-head runs #1456 and #1457 and was squash-merged into `feature/build293-openrouter-privacy-response-zoom` as commit `5810701d0489b672f3732744f770b34e733ee64d`.
- The merged Build293 branch now contains the Build294 encrypted owner-note and chat-approved local-write integration.
- Updated branch CI runs #1471 (push) and #1472 (PR) are in progress; do not merge PR #18 into Build292 until these complete successfully.
- PR #7 latest source/security head `fc42e1fb4e84e4c5c0275c8c50cd8c2cde65aedd` is under run #1469 after a second compile issue in the owner approval callback was corrected.


## Build294 integration checkpoint

- PR #20 is the deliberate conflict-resolved integration of Build289/291 owner-approved private notes with Build293 OpenRouter strict privacy and response-only zoom.
- Exact-head push run #1456 passed committed-source verification, Full/Lite unit tests, Android Lint, debug APK assembly, APK metadata, source archive, diagnostics and artifact uploads. PR run #1457 remains pending.
- Build294's chat path preserves the original explicit user request in the trusted approval intent. The Tasks-screen local-note action uses a separate owner-initiated intent. Owner approval remains mandatory; guest sessions cannot create notes.
- PR #7 has added owner-lock restore exclusion, durable owner credential rotation, guest-hidden approval queue, connector redirect protection and Penpot selection rechecks. Its latest exact-head run #1467 is in progress; merge remains blocked on successful CI and remaining review reconciliation.
- PR #9 is merged. No feature PR has been merged to main in this checkpoint.

# NOUS Status — December 6, 2026 (Build293)

**Latest CI-validated candidate:** Build293 — 1.10.280 / versionCode 293  
**Branch:** `feature/build293-openrouter-privacy-response-zoom`  
**PR:** https://github.com/rjmjr69/Nous/pull/18  
**Exact-head commit:** `1e60cc443d8810b7e5da5b40a57e787ec602ca0f`  
**CI:** run #1438 — SUCCESS

## Build293 acceptance evidence

- Committed Android source verification passed.
- Full and Lite unit-test suites passed.
- Android Lint passed.
- Full and Lite debug APK assembly passed.
- APK metadata, committed source archive, diagnostics and test/lint reports were generated.
- GitHub Actions uploaded both debug APKs and supporting artifacts.

Build293 combines Build292's OpenRouter strict-privacy request routing with Build287's assistant-response-only pinch zoom. Each assistant response has independent saveable zoom state, bounded to 0.8x–2.4x; double-tap resets that response. User messages, composer and app chrome are not zoom targets.

**Not yet accepted:** physical Android-device gesture behavior; real OpenRouter provider/model attribution and strict-privacy request; install/launch acceptance. CI success is not a production release or proof of live provider behavior.

## Active integration topology

```text
Build285 integrated baseline
  └─ Build286 PR #10
       ├─ Build287 PR #11 (response-only zoom)
       └─ Build288 PR #12 (approval inbox)
            ├─ Build289 PR #13 (encrypted local note)
            │    └─ Build291 PR #16 (chat-requested approved note)
            └─ Build290 PR #14 (OpenRouter routing/attribution)
                 └─ Build292 PR #17 (strict privacy)
                      └─ Build293 PR #18 (privacy + response zoom)
```

These are stacked or sibling branches, not one combined APK. Build289/291 are not included in Build293. Integrating both feature families requires deliberate reconciliation and a fresh full CI run.

## Merge queue and gates

| PR | Scope | Latest evidence | Merge posture |
|---:|---|---|---|
| #7 | Build280 committed source migration | exact-head run #1429 passed | Hold: remaining CodeRabbit findings and security-test reconciliation |
| #9 | Canonical docs | docs-only diff; update in progress | Candidate for squash merge after final content check |
| #10–#12 | Build286–288 foundations | exact-head runs #1345/#1352/#1353 passed | Review/device gates |
| #13 | Build289 encrypted local note | run #1364 passed, 574 Full + 574 Lite | Review/device gates |
| #14 | Build290 OpenRouter provider intelligence | run #1382 passed | Review and live request/device gates |
| #15 | Penpot hardening | run #43 passed | Recheck current head; Pages is not enabled |
| #16 | Build291 chat-approved note | run #1381 passed | Review/device gates |
| #17 | Build292 strict privacy | run #1410 passed | Review and live request/device gates |
| #18 | Build293 privacy + response zoom | run #1438 passed | Review and phone acceptance |

## Owner safeguards

- Free Only remains the default routing policy.
- Paid provider use requires explicit owner authorization and fresh budget preflight; no automatic paid fallback.
- Strict privacy is an OpenRouter request constraint, not a legal compliance guarantee.
- Model output cannot authorize itself. Consequential local writes require exact owner approval.
- No production signing, keystore changes, permission expansion or release publication without separate explicit approval.
