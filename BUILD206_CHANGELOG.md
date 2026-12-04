# Build206 Changelog

**NOUS 1.10.160 / versionCode 206**

- Integrated capability-gap analysis with the actual trusted tool registry.
- Added explicit capability cost, required connection and required permission metadata to AgentToolSpec.
- Added registry-derived CapabilityDescriptor catalog.
- Added resolveCapability and resolveToolCapability host-side APIs.
- Connected AgentTaskPlanValidator to the capability resolver so unavailable tools report concrete readiness gaps.
- Ensured a handlerless AVAILABLE tool is reported as NEEDS_IMPLEMENTATION.
- Ensured a paid capability without explicit authorization is reported as NEEDS_OWNER_ACTION.
- Added four integration regression tests.

**CI:** Run #643 passed; 167 tests, zero failures/skips; CodeQL and Android Lint passed.  
**APK SHA-256:** e8b9562f38d4cbe0efbcfc022f84af403686658e6f630bddcdaec08bbf30086c
