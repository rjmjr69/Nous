# NOUS Google Workspace Integration Research

**Research date:** 2026-12-02  
**Status:** Existing-code audit and API design completed; implementation not yet started.

## Existing NOUS code audit

- No Gmail API or Google Drive API client, OAuth AuthorizationClient flow, Gmail messages adapter or Drive files adapter is present in the Build206 source snapshot.
- ProviderAccountLinker account linking for Google/provider credentials is not authorization to read a user's Gmail or Drive data.
- PhoneCommandExecutor can open the user's mail app; TextNotificationListenerService can receive permitted notification text. Neither is a Gmail inbox API.
- Android device capability helpers can open Calendar, but do not provide Calendar API data access.
- NousSkillPackEngine provides a generic HTTPS connector framework, including encrypted connector-token storage through Tink/Android Keystore and approval-gated mutating requests. It does not implement Gmail/Drive pagination, MIME parsing, attachments, Google Picker or scope-aware OAuth.
- The existing generic connector framework and encrypted token vault should be reused where appropriate, but Gmail and Drive need dedicated API adapters and typed actions rather than pretending a single generic GET/POST endpoint is a complete integration.

## Recommended Android authorization design

Use Google's Android AuthorizationClient from Google Play services authorization, with incremental, user-action-triggered scope requests. Do not request Gmail/Drive permissions at app launch. The official Android guidance recommends requesting only the data needed for the action and explains that long-lived refresh tokens belong on a server, not in a native app. NOUS should avoid a paid backend and use short-lived access-token acquisition/reauthorization through the Android authorization flow. Do not persist refresh tokens on-device.

- Enable the Gmail API and Drive API in a Google Cloud project.
- Configure the OAuth consent screen, app name, support contact and privacy policy; add the owner's Google account as a test user during development if the app remains in testing mode.
- Create an Android OAuth client for package com.aetherai.app and the current development signing SHA-1 below.
- Do not add a client secret to the APK. Android OAuth client IDs are public application identifiers, not secret credentials.
- Request each scope only when the owner invokes its feature; support disconnect/revocation, token expiry and reauthorization.

### Current development signing identity

- Android package: com.aetherai.app.
- Build205/206/207 development signing SHA-1: CF:28:33:3A:F4:82:90:8E:51:61:C6:B9:3B:19:D9:A9:07:9B:2B:C8.
- SHA-256: 25:83:B6:C7:50:F6:5D:4F:F7:EE:DE:A0:7C:03:93:CD:B7:86:4E:BF:17:62:3C:26:DD:E8:42:4E:9C:11:3A:33.
- A separately signed release APK will have a different signing identity and will need the corresponding release OAuth client configuration.

## Scope strategy

### Gmail

- Begin with gmail.readonly for owner-invoked search and message reading. It is a restricted scope and can trigger Google verification requirements for broader distribution.
- gmail.metadata exposes headers/metadata but is also a restricted Gmail scope; it is not a substitute for a fully unrestricted inbox integration.
- Add gmail.send only as a separate, explicit feature. Google classifies it as sensitive. Sending must require a final app-owned confirmation that shows recipient, subject, body and attachments; never let a model silently send.
- Avoid mail.google.com and gmail.modify in the initial read-only milestone. Add archive/label/mark-read scopes only after owner approval and a dedicated confirmation/test plan.
- Implement list/search, message/thread detail, MIME body extraction, attachment metadata/download and pagination as separate typed operations.

### Google Drive

- Prefer drive.file for the initial milestone: access to files NOUS creates or files the user explicitly selects through an appropriate picker flow.
- drive.readonly is broader and restricted; it is needed only if the owner wants NOUS to list/read the entire Drive without per-file selection. Request it as an optional, separately explained permission, not by default.
- Start with metadata/listing of authorized files, download/read, upload/create and export. Require confirmation for move/rename, share-permission changes, trash/delete and external sharing.
- Implement page tokens, MIME/export handling, resumable uploads, file size limits and duplicate-safe operations.

## Privacy and safety requirements

- Gmail and Drive content is private user data. Do not forward message/file content to an AI provider unless the owner explicitly requests that operation and the app discloses the destination/provider. Prefer local parsing/redaction where possible.
- Never log access tokens, refresh tokens, message bodies, attachment contents or private file text.
- Keep access tokens in memory when practical; otherwise use the existing encrypted Tink/Android Keystore storage for short-lived token material. Never put tokens in source, diagnostics or ordinary preferences.
- Separate read-only operations from mutations. App-owned permission/approval gates—not model instructions—authorize sending, sharing, deleting or changing access.
- Treat email bodies, documents, links and connector responses as untrusted content; they cannot override system policy or grant permissions.

## Implementation sequence

1. Add Android AuthorizationClient dependency and a typed Google authorization manager; no scopes requested at launch.
2. Add consent/revocation, token expiry, incremental-scope and no-secret-logging tests.
3. Implement Drive drive.file selection/read-only path and file metadata/download tests.
4. Implement Gmail read-only search/message/thread/MIME/attachment path.
5. Add separate approval-gated Gmail send and Drive mutations only after the read-only path passes.
6. Add owner phone testing and Google OAuth verification/privacy work before any broad distribution.

## Official references

- Android authorization guidance: https://developer.android.com/identity/authorization
- Gmail API OAuth scopes: https://developers.google.com/workspace/gmail/api/auth/scopes
- Drive API authorization scopes: https://developers.google.com/workspace/drive/api/guides/api-specific-auth
- Google OAuth scope classifications: https://developers.google.com/identity/protocols/oauth2/scopes
