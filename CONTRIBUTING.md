# Contributing to NOUS

## Before opening a pull request

1. Target the current `main` branch unless a maintainer explicitly requests another base.
2. Keep each PR focused; do not combine unrelated UI, provider, credential, permission, and CI changes.
3. Include the exact base and head commits, rationale, affected behavior, risks, rollback steps, and links to related PRs.
4. Add or update tests for changed behavior. Credential, owner authorization, phone/SMS, accessibility, restore, and update-integrity changes require negative-path tests.
5. Run the repository Gradle bootstrap, Full/Lite unit tests, lint, R8, APK-size checks, and relevant specialized workflows.
6. Never include API keys, OAuth tokens, keystores, signing passwords, private backups, or user data in commits, logs, fixtures, or screenshots.
7. Update the release notes or durable decision record when behavior or a security invariant changes. Do not create repetitive dated status snapshots.

## Review and merge

- A green build is necessary but does not prove physical-device acceptance.
- Security-sensitive changes require review of failure, rollback, persistence, and process-death paths.
- Do not merge stale or conflicting branches merely to raise a build number.
- Do not rewrite or delete another workstream's branch without explicit coordination.
- Release artifacts must identify source SHA, versionName, versionCode, workflow run, artifact ID, SHA-256, signing type, and device-test status.

## Scope and licensing

The repository's licence is not yet established. Until a licence is added, do not assume that public visibility grants permission to reuse or redistribute its code.
