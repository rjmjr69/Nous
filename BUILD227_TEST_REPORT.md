# Build227 Targeted Test Report

**Build:** NOUS 1.10.181 / code 227  
**Baseline:** Build225 / code 225  
**Local result:** 31 targeted tests passed  
**Full Gradle/Android CI:** Passed — GitHub Actions run #613

## New envelope regression cases

1. Envelope hash changes when intent changes.
2. Envelope hash changes when destination changes.
3. Envelope hash changes when provenance sensitivity changes.
4. External writes require owner approval.
5. Missing owner session and guest-session execution are denied.
6. Unknown provenance sent to an external destination is approval-gated.
7. Financial actions fail closed without explicit paid-use authorization.
8. Verified output provenance is recorded and can be resolved by later task steps.
9. Task provenance is cleared and becomes UNKNOWN after task completion.

## Existing suites exercised locally

- AgentApprovalGrantManagerTest
- AgentToolRegistryTest
- AgentTaskExecutorTest
- AgentTaskPlanValidatorTest

The targeted local runner compiled the relevant Kotlin sources and invoked 31 test methods. A minimal local JUnit-compatible harness was used because the container did not have the project's full Gradle dependency cache. This is not a substitute for the repository's official Gradle/JUnit run.

## Patch integrity

- Baseline source: verified Build225 source archive.
- Patch SHA-256: 788847483acd4bf8c81890976a02ba4db867c6b8710c75f9033f523a7edaff3d
- Deterministic gzip archive decoded successfully.
- GNU patch dry-run passed with zero fuzz.
- Patch application output matched the modified working tree.
- Re-running patcher reported already applied.
- Static Build227 validator passed.

## Authoritative CI result

GitHub Actions run #613 passed the full Kotlin/Android compilation and `testDebugUnitTest` task, CodeQL, Android Lint, APK generation, diagnostics/source artifact upload and workflow summary. The diagnostics do not expose a numeric total for JUnit test cases, so no total is claimed here. APK size was 46,094,322 bytes and SHA-256 was `b224f30315f1397443972ea538def0e583b2d3390876b1bae578b1f536a644cb`. Device testing and Dropbox archival remain pending.
