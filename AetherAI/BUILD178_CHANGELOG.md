# NOUS Build 178 — Compile repairs

Base: NOUS 1.10.131 / Build 177.
New app version: 1.10.132 / versionCode 178.

## Changes
- Moved six Compose `remember` state declarations into `NousApp`, after its `LocalContext.current` is obtained.
- Restored `@Composable` on `NousApp` so Compose calls inside the function are in a composable scope.
- Corrected `NousMemoryStore.exportFactsJson()` to read the existing `KEY_FACTS` preference key instead of the undefined `KEY_FACTS_JSON`.
- Incremented Android version metadata to 1.10.132 / 178.
- Preserved the existing application ID, project structure, workflows, dependencies, and signing setup.

## Validation performed
- Confirmed the archive contains the complete `AetherAI` project and the root `.github/workflows/build.yml` expected by the repository workflow.
- Confirmed the Compose state declarations are inside `NousApp`, which is annotated `@Composable`.
- Confirmed there are no remaining `KEY_FACTS_JSON` references in `NousMemoryStore.kt`.
- ZIP integrity and source-layout checks are performed when packaging.

## Build status
This source package has not yet been compiled by Gradle. GitHub Actions must run the Android unit tests and `assembleDebug` to establish whether it produces an APK.
