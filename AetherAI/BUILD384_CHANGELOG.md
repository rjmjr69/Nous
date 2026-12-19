# NOUS Build384 — minified debug test APKs

- Version: `1.10.330`
- Version code: `384`
- Branch: `feature/gui-redesign-20261217`
- Parent candidate: Build383 / `1.10.329`

## Fix

- Enable R8 minification and resource shrinking for both debuggable Full/Lite APK variants.
- Keep the debug build type debuggable and on the normal debug signing path; this changes packaging, not the app's provider routing or owner-consent behavior.
- Add the Gradle build file to the process-death workflow's path filters so changes to APK shrinking receive install/force-stop/no-replay validation.
- Preserve R8 mapping output for diagnostics and crash deobfuscation.

## Build383 evidence and reason for this change

- Build383 Full/Lite unit tests, Android lint, release R8 minification, APK assembly and CycloneDX SBOM generation completed successfully.
- Build383's APK metadata gate failed because the unminified Lite debug APK was 31,203,195 bytes against a 29,360,128-byte budget (1,843,067 bytes over).
- The diagnostics attributed approximately 29.0 MB of compressed APK content to DEX; assets were approximately 52 KB. Raising the size limit or changing the artwork would not address the measured cause.
- Build384 applies the already-tested R8/resource-shrinking configuration to the debuggable APK variants rather than weakening the size guard.

## Validation status

- Exact-head Full/Lite tests, lint, minified-debug APK size checks, APK metadata, artifact upload, process-death/no-replay, docs hygiene and continuity: pending on Build384.
- Galaxy S23 installation, first-run setup display, AICore availability and ordinary question answering: owner-device acceptance pending.
- No Build384 APK is claimed available until exact-head CI uploads it and its package IDs, version, size and SHA-256 are independently checked.
