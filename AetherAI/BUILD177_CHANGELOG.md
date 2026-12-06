# NOUS v1.10.131 — Build 177 Changelog

Baseline: Build 176 (`1.10.130`, versionCode 176).

## Security and routing
- Changed model billing classification to fail closed: explicitly catalogued presets are classified by tier; OpenRouter's explicit `:free` suffix is accepted; unknown models/providers and custom endpoints are UNKNOWN and blocked in Free-Only mode.
- Tightened custom endpoint validation: reject URL user-info and fragments; allow HTTP only for localhost and literal loopback IPs; remote endpoints require HTTPS.
- Disabled automatic redirects in Gemini's HTTP client while its API-key header is attached.
- Corrected email, phone, and secret redaction regexes; added migration to redact legacy audit targets when audit history is loaded.

## Data integrity and recovery
- Require canonical UUID-form conversation IDs (no permissive UUID parser fallback).
- Write conversation JSON and its index through synced temporary files and atomic replacement where supported.
- Validate imported conversation IDs and assign fresh local IDs to malformed imported identifiers; count a restore only after the conversation is actually saved.
- Disabled Android platform backup because encrypted provider data may be restored without the Tink keyset required to decrypt it. Portable backup remains available through the explicit encrypted vault workflow. This is a deliberate safety choice until a coordinated backup/restore design is implemented.

## Build and CI
- Removed `-Xskip-metadata-version-check`; Kotlin/library metadata compatibility must now be resolved rather than suppressed.
- Reworked both GitHub Actions workflows so tests and the debug APK do not depend on release-signing secrets. Release signing runs only when all four secrets are configured; partial configuration fails clearly.
- Incremented `versionCode` to 177 and `versionName` to `1.10.131`. Application ID remains `com.aetherai.app`.

## Tests added/expanded
- Remote HTTP and `.local` endpoint rejection.
- Reject embedded URL credentials and fragments.
- Free-only mode rejects unknown model IDs, custom endpoint models, and unknown providers while allowing explicitly catalogued local models.
- Audit redaction for email, phone, and provider secrets.
- Strict conversation ID validation.

## Verification status
- ZIP archive integrity: PASS (source input).
- XML parsing, workflow YAML parsing, Kotlin static structure checks: see Build 177 test report.
- Gradle unit tests and APK compilation: NOT RUN; Gradle 9.3.1 download failed because `services.gradle.org` DNS resolution was unavailable in the execution environment.
- Physical-device testing: NOT RUN.
