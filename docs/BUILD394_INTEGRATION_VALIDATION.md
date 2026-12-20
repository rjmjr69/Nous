# Build394 Integration Validation Record

**Integration PR:** #275  
**Integration branch:** `feature/build394-runtime-aware-busy-mark`  
**Validation target:** `main`  
**Build line:** Build391 recovery + Build392 response zoom + Build393 compact controls + Build394 runtime-aware busy mark

## Consolidated change set

- PR #245: Build391 model-download safety foundation.
- PR #266: hands-free Gemini Nano / local-device model recovery and owner fallback safeguards.
- PR #267: response-routing selector moved into the chat overflow menu.
- PR #268: persistent assistant-response text zoom and accessible controls.
- PR #269: compact expandable response controls.
- PR #270: runtime-aware NOUS busy mark and reduced-motion policy.

## Integration repair

The GUI branch split dropped the `@Composable private fun Header(title: String, ...)` declaration while leaving its parameter list and body at top level. The declaration was restored in each affected branch and recorded in the corresponding Build392, Build393 and Build394 changelogs.

Repair commits:
- Build392 branch: `7a006db5fd09fc94a35c0b61da06243b64fc1eca` (source + changelog repair), ancestry reconciliation `2f3c978d1b481aad6d6eaf4a1ec94294a63efec3`.
- Build393 branch: `e20153cd413cc1a6e790472dfe84ed52b21edfa5` (source + changelog repair), ancestry reconciliation `babde0241ebf63b4c132b2bfa87c767c6e18384b`.
- Build394 branch: `3e1427074f1f40b7791eaf84c7aa41a4681dd7bf` (source + changelog repair), ancestry reconciliation `7b9c255c4d8486796e992e4039a5e990a9720960`.

The ancestry commits preserve each branch's tree and add the updated parent branch as a merge parent. No force push was used; each branch ref update used an expected-head lease.

## Validation status

- Build391 parent PR #245 passed Full/Lite unit tests, lint, R8 minification, APK assembly, source verification, SBOM and supply-chain evidence on run `50674405768` at head `f54930cc0d7aa05dbe74c16b4ab171b4f13d03ea`.
- The child PRs previously had Docs hygiene passes only. Those passes are not Android build evidence.
- Integration PR #275 is the consolidated main-targeted validation candidate. Exact-head Android CI, APK artifacts, and device acceptance are pending.
- Do not merge until the exact integration head passes all required checks and the resulting Full/Lite artifacts and diagnostics are inspected.
- No physical Galaxy S23 acceptance is claimed. Build380 remains untouched. No signing or secret changes are included.


## CI contract repair

- The integration run exposed a stale acceptance assertion that hard-coded Build391 as the current version. Updated the contract to require Build391-or-newer, verify the current version code/name against its matching changelog, and continue to assert that the Build381 recovery base remains intact.
- This updates the test contract only; the next exact-head CI run must confirm it passes.
