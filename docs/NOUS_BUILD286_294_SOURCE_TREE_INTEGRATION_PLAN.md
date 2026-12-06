# Build286–Build294 port plan — committed source tree

## Objective

Port the validated Build286–Build294 feature stack from `feature/build285-integrated-navigation-model-manager` onto this committed-source branch, which already contains the Build285 navigation, OpenRouter capability catalog and Pollinations Quest-only image generation port.

This is a deliberate feature port. Do not merge the entire divergent Build285 history or replace hardened files wholesale.

## Validated source line

- PR #10 is merged into the Build285 feature branch as `1a8498a`.
- The Build286–Build294 stack passed exact-head run #1510 before PR #10 merged.
- PR #22 is the Build285 source-tree port onto PR #7 and is currently under exact-head run #1514.
- This branch starts from PR #22 head `5eaa889`.

## Feature modules to port

1. **Build286–288 owner approval center**
   - Owner-only approval review card and pending approval inbox.
   - Single-use grants, exact action envelope, fresh owner checks, guest isolation, bounded queue and timeout.
   - No approval state persisted across process death.
2. **Build289/291 private notes**
   - Encrypted app-private local note store.
   - Chat note tool only for explicit note-taking intent.
   - Exact owner approval bound to title/body/destination; single-use grant.
   - Guest sessions cannot create or view private notes.
3. **Build290 OpenRouter provider intelligence**
   - Catalog-based model pricing, context, modalities, tools and actual provider/model diagnostics.
   - Free Only routing, quota manager and no automatic paid fallback.
4. **Build292 privacy routing**
   - Request-level `provider.zdr=true` and `data_collection=deny`.
   - Account-level Safety Retention caveat must remain visible; request filters alone are not a zero-retention guarantee.
5. **Build287 response-only zoom**
   - Per-assistant-message pinch zoom, bounded scale and double-tap reset.
   - User messages and app chrome unchanged.

## Files requiring deliberate merge

- `MainActivity.kt`: port approval inbox, note UI/tool integration, privacy controls and response-only zoom while preserving PR #7 owner/guest guards, single Social Hub state, Build285 navigation and Pollinations sign-in/generation UI.
- `OpenRouterModelCatalog.kt`: merge provider intelligence with Build285 modality metadata and the fail-closed all-pricing-fields classifier. Unknown or unparseable price fields must never be treated as free.
- `ProviderAccountLinker.kt`: preserve exact OAuth state validation and redirect blocking while porting account metadata changes.
- `McpSdkConnectorClient.kt`: preserve production HTTPS validation and redirect blocking.
- `SecureKeyVault.kt` and restore code: preserve v4 AAD/KDF validation, bounded streaming, rollback journal and owner-lock restore exclusion.
- `app/build.gradle.kts`: advance versionCode to the integrated Build294 value without introducing release signing or keystore changes.
- `.github/workflows/build.yml`: preserve direct-source verification, source archive/manifest, Full/Lite tests, Lint, APK artifacts and branch triggers.

## Security invariants

- Free Only default; no paid provider use, automatic paid fallback, BYOK or credit purchase without explicit owner authorization.
- No bearer credential may follow an HTTP redirect.
- Model output never grants execution authority.
- Consequential writes require exact owner approval bound to immutable action details.
- Guest sessions cannot see approval requests or owner-private notes.
- No shell, arbitrary path, arbitrary external write, background execution, production signing or release publication.
- OpenRouter request-level privacy filters do not override account-level Safety Retention settings.

## Validation gates

- Full and Lite unit tests.
- Android Lint.
- Full and Lite debug APK assembly.
- Source verifier, APK metadata, source archive/manifest and diagnostics.
- Review all CodeRabbit/security findings against the integrated code.
- Owner phone acceptance: approval inbox, private notes, response zoom, compact navigation and real Pollinations image generation.

No merge to PR #22 or PR #7 until exact-head CI passes and the security invariants above are rechecked.
