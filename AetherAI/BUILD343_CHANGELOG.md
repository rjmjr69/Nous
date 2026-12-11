# Build343 — Tink R8 keep-rule narrowing experiment

**Date:** December 11, 2026  
**Branch:** security/build343-tink-r8-narrowing-experiment  
**Status:** Experimental; do not merge until minified runtime smoke test passes.

## Evidence
- Build341 R8 seed output recorded 31,104 Tink seed lines per Full/Lite release variant, representing about 1,993 distinct Tink classes retained per variant.
- The merged R8 configuration shows the app-added broad rule `-keep class com.google.crypto.tink.** { *; }` plus the Tink dependency's narrower protobuf `GeneratedMessageLite` field keep rule.
- NOUS SecureKeyVault directly uses AES256_GCM through AeadConfig, AndroidKeysetManager, KeyTemplates, RegistryConfiguration and Aead. The experiment relies on direct references plus dependency consumer rules rather than keeping every Tink class.

## Change
- Removes only the app-added package-wide Tink keep rule.
- Retains the narrow Tink/protobuf consumer rule, existing `-dontwarn` rules, and the broad NOUS data-package rule.
- CI's Full/Lite release R8 tasks and mapping/usage/seed artifacts will show the shrinker effect.

## Safety gate
This branch is deliberately experimental. Do not merge based on compilation or R8 success alone. Before merge, build an installable minified Lite preview signed with a non-production debug key, run an on-device smoke test that initializes SecureKeyVault AES-GCM, encrypts/decrypts purpose-bound data, and exercises capability grant serialization. If any reflection/provider registration fails, add the narrowest required keep rule and repeat.