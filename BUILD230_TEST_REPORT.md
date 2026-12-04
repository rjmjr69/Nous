# Build230 Test Report — Least-Privilege Capability Requirements

**Target:** NOUS 1.10.184 / code 230  
**Branch:** feature/build230-permission-necessity  
**Baseline:** Build229 CI-verified

## Added unit tests
- exactGrantedScopesAreAccepted
- missingScopeRequiresOwnerPermission
- wildcardAndBroadScopesFailClosed
- missingRationaleAndDuplicateScopesFailClosed
- requirementCountIsBounded

## Patch validation
- Build229 patch and validator passed before Build230.
- Build230 patcher passed Python syntax compilation.
- Initial #657 patch execution failed because the patcher used undefined `test` instead of `tests` when writing the test file.
- Corrected in commit b4b71fc0afd5526818663e389aee464c4a5a486c.

## CI status
Run #660 / 47271208697 is still in progress. At last inspection, Build230 patch application, APK compilation and the unit-test task passed. CodeQL, Android Lint, artifact generation and run conclusion remain to be checked.

No physical-device acceptance has been performed. No release signature or release publication.
