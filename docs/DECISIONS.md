# NOUS Engineering Decisions

## 2026-12-12 — Repository audit remediation

- **Source of truth:** Git history, reviewed pull requests, exact-head CI, Android package metadata, and release artifacts are authoritative. Dated status documents are snapshots, not a replacement for repository evidence.
- **Build identity:** Every release must align the human build label, Android versionName/versionCode, source commit, CI run, artifact ID, SHA-256 and signing type. Never deliver an artifact from a superseded commit.
- **Credential vault:** Empty storage is valid only when no encrypted or legacy credential record exists. Keystore initialization failure, ciphertext authentication failure, malformed authenticated JSON, and failed read-back are errors. Preserve original encrypted/legacy records and stop restore on read failure.
- **Update integrity:** An APK must not be installed unless the exact downloaded bytes match a published SHA-256 digest and Android accepts the expected signing identity.
- **Workflow authority:** Build/test workflows use read-only contents permission. Build jobs do not receive signing secrets. Generated Penpot plugin output is an artifact, not a commit pushed to main.
- **Integration:** Security PRs are not merged in numeric order. Compare exact diffs and dependencies, resolve review findings, run current-head CI, then integrate one coherent stream.
- **Device acceptance:** CI is not physical-device acceptance. ARM64 owner-device testing remains a separate release gate.
- **Distribution:** Current permission surface includes SMS, calls, accessibility, notifications, camera/microphone, location and install-packages. Do not remove capabilities or promise Play Store eligibility without an explicit product/distribution decision.
- **Licensing:** No licence has been selected. Do not add a licence by assumption; public visibility does not grant reuse rights.

## Prior release diagnosis — Build376 / Build377

Build376 CI passed but owner acceptance failed because the active chat header was not redesigned; package metadata was stale at versionCode 335 / versionName 1.10.322. PR #155 contains the actual conversation-first GUI correction and metadata bump to 377 / 1.10.323. Only an exact-head successful CI artifact can be offered, and owner device acceptance must remain pending until confirmed.
