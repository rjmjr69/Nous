# Build286 — Owner Approval Review Center

**Version:** 1.10.255 / versionCode 286  
**Base:** Build285 commit cb3e5e91cf02b35d91bea0a067af2f13474baa7f  
**Branch:** feature/build286-owner-approval-review-center  
**Status:** First implementation slice; CI run #1272 pending at the time of this record.

## Objective

Expose the app-owned action authorization envelope in a readable owner review surface without widening the tool registry, adding external side effects, or creating any new execution authority.

## Implemented in this slice

- Added AgentApprovalReviewPolicy. Approval is blocked for expired or future-dated requests, inactive owner sessions, unknown financial cost, paid use without explicit authorization, paid use without a current budget check, missing target/destination, and unknown or secret provenance.
- Added AgentApprovalReviewCard. It presents tool, exact target, destination, risk, estimated cost, paid-use state, task/step, expiry, provenance summary and a truncated argument fingerprint.
- Added optional approval-review inputs to AgentTasksScreen. Defaults are fail-closed: no active owner session, no verified paid budget and no approval/denial callbacks.
- Approval buttons are disabled unless the host supplies callbacks. The component itself never issues, persists or consumes a grant.
- Added deterministic policy tests for valid free action, expiry, owner-session requirement, paid authorization, budget verification, unknown financial cost, missing destination, unknown/secret provenance and future-dated requests.
- Incremented Android versionCode to 286 and versionName to 1.10.255.
- Enabled this feature branch in the committed-source GitHub Actions push workflow.

## Security boundaries and known limitation

The current runtime's first tool-execution path is read-only and supplies a null approval requester. The existing encrypted task inbox queues goals for foreground owner review but does not execute model plans. Therefore this approval card is a reusable presentation/policy surface, not yet connected to a live consequential-action execution path. Do not describe the owner approval workflow as end-to-end complete.

The host must supply current owner-session state and fresh paid-budget evidence. A real approval callback must revalidate the exact request and issue a single-use grant through AgentApprovalGrantManager only after explicit owner confirmation. No task queue, notification, app resume or background worker may invoke this callback.

## Validation plan

- Run Full/Lite unit tests, Android Lint and Full/Lite debug APK assembly.
- Verify all new approval policy tests execute in both variants.
- Review generated APK metadata and source archive.
- Re-run CI on the exact latest branch head after any fixes.
- Physical phone installation and owner-flow acceptance remain separate gates.

## Research basis

- Android recommends narrow WebView/native bridge exposure, HTTPS and validation of untrusted inputs: https://developer.android.com/privacy-and-security/security-tips
- OWASP MASVS organizes mobile controls across storage, crypto, authentication, network, platform, code, resilience and privacy: https://mas.owasp.org/MASVS/03-Using_the_MASVS/
- Paid-provider authorization remains governed by NOUS's Free Only and owner-authorization invariants, not by model output.


## Security reconciliation added in parallel

The Build285 base diverged from PR #7 by 42 commits ahead / 164 behind at merge base 6e0ad68f2647e3b845000881bbd83a118b26b7c6. To preserve Build285 GUI/model capabilities without losing PR #7 hardening, Build286 selectively ports security changes across agent storage/execution, approval envelopes/grants, OAuth, OpenRouter budgets/usage/pricing, public research cookie isolation, and backup restore boundaries. Details and the complete file/test inventory are in docs/NOUS_BUILD286_SECURITY_RECONCILIATION.md. Latest-head CI run #1300 was pending at the time of writing; no pass is claimed.
