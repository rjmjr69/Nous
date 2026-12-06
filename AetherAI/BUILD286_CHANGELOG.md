# NOUS Build286 — Owner Approval Review Center and Security Reconciliation

Version: 1.10.255
Version code: 286
Base: Build285 integrated navigation/model-manager branch
Branch: feature/build286-owner-approval-review-center

## Owner review surface

- Exact action card displays tool, target, destination, risk, estimated cost, paid authorization, task/step, expiry, data provenance and a truncated argument fingerprint.
- Review policy fails closed for expired/future requests, inactive owner sessions, unknown financial cost, unauthorized paid use, unverified paid budget, missing target/destination, invalid cost and unknown/secret provenance.
- Approve and deny callbacks default to null; buttons remain disabled until a trusted host supplies callbacks.
- The card does not issue grants. The host must revalidate and issue a single-use grant only after explicit owner confirmation.
- AgentApprovalRequest now carries paidUseAuthorized from the immutable action envelope and includes it in exact-action comparison.

## Selective security reconciliation from PR #7

- Process-wide agent job-store transaction locking.
- Checkpoint payload-size retention preserving the newly written checkpoint.
- Bounded task result verification and cancellation propagation.
- Tool registry read-only destination and exact capability validation.
- Authorization envelope target/destination validation.
- Approval grant expiry clamped to envelope expiry and minimum remaining lifetime.
- Work scheduling failure keeps committed owner-review jobs visible.
- OAuth callback pending-state compare-and-set.
- OpenRouter live paid-spend and effective-budget preflight.
- Monthly usage totals independent of capped request history.
- New/unknown OpenRouter pricing components fail closed.
- Public research no longer forwards authenticated WebView cookies; public URL fetch delegates to DNS-pinned redirect validation.
- Backup restore restricted to exporter-owned preference files and non-secret keys; conversation history read failures abort; rollback terminal markers prevent replay.

## Regression tests

Ported/added tests cover agent job locking, checkpoints, bounded execution, tool registry, OAuth callbacks, OpenRouter free quota and paid budget metadata, persistent monthly usage, model capability/pricing classification, owner approval envelopes/grants, backup restore allowlists, terminal rollback recovery, and public research isolation.

## Validation

Build286 is not a release. Full/Lite CI must pass tests, lint and debug APK assembly on the final source head. Device installation, real provider account testing and owner approval flow acceptance remain separate gates.


## OS backup hardening
- Kept android:allowBackup=false.
- Declared android:dataExtractionRules and android:fullBackupContent.
- Replaced prior include rules for aether_settings.xml and AetherAI files with explicit exclusions for root, file, database, shared preferences, external and device-protected domains for both cloud backup and device transfer.
- NOUS's own encrypted export/import remains the supported backup path.
