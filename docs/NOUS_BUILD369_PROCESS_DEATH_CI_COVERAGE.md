# Build369 process-death CI coverage

**Workflow:** .github/workflows/agent-process-death.yml  
**Test:** Host-controlled Android process-death recovery; force-stop the app process and verify an action is not replayed after restart.  
**Runner:** Android API 35, AOSP default x86_64 emulator; host-only x86_64 debug support does not change normal/release ARM64 targets.

## Trigger coverage

The workflow runs for push and pull-request changes on main, and supports manual workflow_dispatch. Both push and pull_request path filters include:

- AetherAI/app/src/debug/**
- AetherAI/app/src/main/java/com/aetherai/app/agent/**
- AetherAI/app/src/main/java/com/aetherai/app/data/NousCapabilityGrant*.kt
- AetherAI/app/src/main/java/com/aetherai/app/SecureKeyVault.kt
- AetherAI/app/src/test/java/com/aetherai/app/agent/**
- AetherAI/app/src/test/java/com/aetherai/app/data/NousCapabilityGrantStoreTest.kt
- AetherAI/app/src/main/AndroidManifest.xml
- AetherAI/app/src/debug/AndroidManifest.xml
- .github/workflows/agent-process-death.yml
- scripts/test-agent-process-death.sh
- scripts/run-agent-process-death-ci.sh

## Why SecureKeyVault is included

SecureKeyVault changes can alter credential storage, migration, restore rollback and owner-session recovery. Those changes must not bypass the emulator-backed process-death validation.

The existing agent/** glob already covers AgentActionIdempotency*.kt, AgentJobStore.kt and AgentTaskCheckpointStore.kt. Separate explicit entries for those same files are redundant and are intentionally omitted from both path filters.

## Evidence

The prior PR145 exact-head Android CI run #2688 and process-death run #179 both passed after the Build369 scope correction. This mainline-synchronized PR151 requires fresh exact-head runs after the Build371 documentation merge. The workflow uploads the host process-death log as a 30-day artifact.
