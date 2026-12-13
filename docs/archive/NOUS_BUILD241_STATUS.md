# Build241 Status — Secure OpenRouter Unified Integration

Branch: `feature/build241-secure-openrouter-unified`  
Base: Build236 / 1.10.190 / versionCode 236  
Target: 1.10.195 / versionCode 241  
Latest CI: run #838 pending — https://github.com/rjmjr69/Nous/actions/runs/47449222005

Build241 combines the verified Build236 encrypted workspace, authenticated backup v4, exact-scope permission and transactional restore foundation with Build237 endpoint-aware OpenRouter routing and Build239 account quota intelligence.

Build236, Build237 and Build239 patchers/validators passed in the first Build241 CI attempt. The final validator had two over-specific path/file expectations; both were corrected against the actual patched source archive. Run #838 is the latest attempt. No Build241 Android compile/test pass or APK acceptance is claimed yet.

Next: complete CI, inspect test XML, CodeQL/Lint and APK/source artifact hashes. Device acceptance remains separate.
