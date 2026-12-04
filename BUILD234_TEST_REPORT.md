# Build234 Test Report

**Target:** NOUS 1.10.188 / code 234  
**CI run:** #670 / 47272576757 — in progress at last check.

## New pure policy tests
1. Locked owner session receives no capability inventory.
2. Guest session receives no capability inventory.
3. Owner catalog ordering is deterministic and ready items appear first.
4. Blocked and not-feasible capabilities cannot offer a research shortcut.
5. Research shortcut creates a research-only prompt that explicitly forbids install, activation, permission grant, paid use and execution.

## Existing Build206 integration tests retained
- Catalog reflects registered tool availability and actual handler presence.
- Cost, risk, permissions and required connections are represented.
- Task plan validator uses capability resolver for unavailable tools.
- Paid/unknown routes are not treated as ready without explicit owner authorization.

## CI gates
- Python syntax and patcher application.
- Build206 and Build234 source validators.
- Kotlin/Android compilation and complete unit-test task.
- CodeQL, Android Lint, APK version/hash and artifact upload.

## Current result
No final CI result yet. Build234 is not device-tested or release-signed.
