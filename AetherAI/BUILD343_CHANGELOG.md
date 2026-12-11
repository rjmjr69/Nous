# Build343 — Tink R8 keep-rule narrowing experiment

**Date:** December 11, 2026  
**Branch:** security/build343-tink-r8-narrowing-mainline  
**Base:** current main after Build342  
**Status:** Experimental; do not merge until minified runtime smoke test passes.

## Evidence
- Build341 recorded 31,104 Tink seed lines per Full/Lite release variant, representing about 1,993 distinct Tink classes retained per variant.
- The prior app-added package-wide rule `-keep class com.google.crypto.tink.** { *; }` retained every Tink class.
- NOUS directly uses AES-256-GCM through AeadConfig, AndroidKeysetManager, KeyTemplates, RegistryConfiguration and Aead.
- Tink 1.24.0 documentation states Tink Android requires no ProGuard configuration and the library supplies consumer rules.

## Change
- Removes only the app-added package-wide Tink keep rule.
- Retains the NOUS data-package rule, annotation/signature attributes, coroutine volatile-field rule and existing dontwarn entries.
- No cryptographic algorithm, key purpose, key storage, or runtime permission behavior is changed.

## Safety gate
Do not merge based on compilation or R8 success alone. Build a minified Lite preview signed with a non-production debug key. On a physical device, initialize SecureKeyVault AES-GCM, encrypt/decrypt purpose-bound data, restart the app, and exercise encrypted capability-grant serialization. If reflection/provider registration fails, add the narrowest required rule and repeat. Keep the previous validated APK available for rollback.
