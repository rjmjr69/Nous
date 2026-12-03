## Summary

Describe what changed and why.

## NOUS security and owner-control review

- [ ] Free-only routing and paid-provider authorization are preserved.
- [ ] No secrets or sensitive user data are exposed in logs, diagnostics or test fixtures.
- [ ] Tool allowlists, risk classifications, owner/guest checks and approval boundaries are preserved.
- [ ] External source content remains explicitly untrusted.
- [ ] Memory, files, backups and restore behavior respect owner permissions.
- [ ] WebView/network boundaries and Android permissions remain least-privilege.
- [ ] New costs, subscriptions, paid APIs or external services are not activated without explicit owner approval.
- [ ] Non-applicable items are explained in the PR description.

## Verification

- [ ] Unit tests pass.
- [ ] Patch scripts and idempotency validators pass.
- [ ] Android Lint results reviewed.
- [ ] CodeQL scan reviewed, or scan limitation/failure documented.
- [ ] CodeRabbit review completed for substantive changes.
- [ ] Successful APK build and artifact SHA-256 recorded when app source changes.

## Documentation

- [ ] Changelog and build history updated.
- [ ] Relevant roadmap and handoff updated.
- [ ] Manual phone acceptance steps listed separately.
