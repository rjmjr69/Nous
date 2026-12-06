# NOUS v1.10.129 — Build 175

## Summary of Changes
- **Gemini Header Authentication (`GeminiProvider.kt`):** Moved Gemini API keys out of query strings (`?key=...`) into the `x-goog-api-key` HTTP header across streaming (`streamGenerateContent`) and standard (`generateContent`) calls.
- **Security, Billing & Privacy Guard (`NousSecurityHardening.kt`):**
  - Enforced HTTPS validation for external custom endpoints while allowing local loopback/LAN hosts (`localhost`, `127.0.0.1`, `.local`).
  - Added explicit `FREE`, `PAID`, and `UNKNOWN` billing tier classification so `UNKNOWN` models are blocked under Free-Only Mode.
  - Enforced strict UUID validation and canonical directory containment for conversation files.
  - Added phone number, email address, and token redaction for audit logs (`NousDeepControlGuard.kt`).
- **Unit Tests (`NousSecurityHardeningTest.kt`):** Added JUnit tests for endpoint URL checks, billing tier classification, path traversal protection, and PII redaction.
- **Version Bump:** Incremented `versionCode = 175` and `versionName = "1.10.129"`.
