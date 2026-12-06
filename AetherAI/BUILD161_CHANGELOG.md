# NOUS v1.10.115 — Build 161

## Summary of Changes
- **Fixed `MainActivity.kt` Import:** Added `import com.aetherai.app.data.LocalCodeSandbox`.
- **Fixed `LocalCodeSandbox.kt` Parser Scoping:** Refactored `parseExpr` / `parseTerm` / `parsePower` / `parseUnary` / `parsePrimary` into `private class ExprParser` so Kotlin method resolution handles mutually recursive calls cleanly.
- **Version Bump:** Incremented `versionCode = 161` and `versionName = "1.10.115"`.
