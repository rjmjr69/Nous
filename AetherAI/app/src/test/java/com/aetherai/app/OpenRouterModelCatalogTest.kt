package com.aetherai.app
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import com.aetherai.app.data.ModelBillingTier
import com.aetherai.app.data.OpenRouterModelCatalog
import com.aetherai.app.data.OpenRouterModelInfo
import org.junit.Assert.*
import org.junit.Test
@RunWith(RobolectricTestRunner::class)
class OpenRouterModelCatalogTest {
 @Test fun pricesDetermineFreePaidAndUnknown(){
  val x=OpenRouterModelCatalog.parseCatalog("""{"data":[{"id":"free","pricing":{"prompt":"0","completion":"0"},"architecture":{"input_modalities":["text","image"]}},{"id":"paid","pricing":{"prompt":"0.1","completion":"0"}},{"id":"unknown","pricing":{"prompt":"0"}},{"id":"surcharge","pricing":{"prompt":"0","completion":"0","image":"0.01"}},{"id":"reasoning-surcharge","pricing":{"prompt":"0","completion":"0","reasoning":"0.0001"}},{"id":"future-surcharge","pricing":{"prompt":"0","completion":"0","internal_reasoning":"0.0001"}},{"id":"unparsed-future-price","pricing":{"prompt":"0","completion":"0","future_fee":"metered"}},{"id":"null-future-price","pricing":{"prompt":"0","completion":"0","future_fee":null}},{"id":"null-before-paid-surcharge","pricing":{"prompt":"0","completion":"0","future_fee":null,"image":"0.001"}}]}""")
  assertEquals(ModelBillingTier.FREE,x.first{it.id=="free"}.tier);assertTrue(x.first{it.id=="free"}.supportsImages)
  assertEquals(ModelBillingTier.PAID,x.first{it.id=="paid"}.tier);assertEquals(ModelBillingTier.UNKNOWN,x.first{it.id=="unknown"}.tier);assertEquals(ModelBillingTier.PAID,x.first{it.id=="surcharge"}.tier);assertEquals(ModelBillingTier.PAID,x.first{it.id=="reasoning-surcharge"}.tier);assertEquals(ModelBillingTier.PAID,x.first{it.id=="future-surcharge"}.tier);assertEquals(ModelBillingTier.UNKNOWN,x.first{it.id=="unparsed-future-price"}.tier);assertEquals(ModelBillingTier.UNKNOWN,x.first{it.id=="null-future-price"}.tier);assertEquals(ModelBillingTier.PAID,x.first{it.id=="null-before-paid-surcharge"}.tier)
 }
 @Test fun toolSupportIsReadFromSupportedParameters(){
  val models=OpenRouterModelCatalog.parseCatalog("""{"data":[{"id":"tool-model","pricing":{"prompt":"0","completion":"0"},"supported_parameters":["tools"]},{"id":"plain-model","pricing":{"prompt":"0","completion":"0"},"supported_parameters":["response_format"]}]}""")
  assertTrue(models.first{it.id=="tool-model"}.supportsTools)
  assertFalse(models.first{it.id=="plain-model"}.supportsTools)
 }
 @Test fun modelImageCapabilityRequiresFreshVerifiedModalityMetadata(){
  val now=System.currentTimeMillis()
  val model=OpenRouterModelCatalog.parseCatalog("""{"data":[{"id":"vision-free","pricing":{"prompt":"0","completion":"0"},"architecture":{"input_modalities":["text","image"]}},{"id":"text-free","pricing":{"prompt":"0","completion":"0"},"architecture":{"input_modalities":["text"]}}]}""")
  OpenRouterModelCatalog.replace(model,now)
  assertTrue(OpenRouterModelCatalog.supportsImages("vision-free",now+1L))
  assertFalse(OpenRouterModelCatalog.supportsImages("text-free",now+1L))
  assertFalse(OpenRouterModelCatalog.supportsImages("missing",now+1L))
  val stale=now+OpenRouterModelCatalog.MAX_AGE_MILLIS+1L
  assertFalse(OpenRouterModelCatalog.supportsImages("vision-free",stale))
  OpenRouterModelCatalog.replace(emptyList())
 }
 @Test fun catalogExposesFreshInputOutputModalitiesAndContextLimits(){
  val models=OpenRouterModelCatalog.parseCatalog("""{"data":[
   {"id":"vision-audio:free","pricing":{"prompt":"0","completion":"0"},"architecture":{"input_modalities":["text","image","audio","video"],"output_modalities":["text","audio"]},"context_length":131072,"top_provider":{"max_completion_tokens":8192}},
   {"id":"text-only","pricing":{"prompt":"0","completion":"0"},"architecture":{"input_modalities":["text"],"output_modalities":["text"]},"context_length":32768}
  ]}""")
  OpenRouterModelCatalog.replace(models,5000L)
  assertEquals(setOf("text","image","audio","video"),OpenRouterModelCatalog.inputModalitiesFor("vision-audio:free",5001L))
  assertEquals(setOf("text","audio"),OpenRouterModelCatalog.outputModalitiesFor("vision-audio:free",5001L))
  assertEquals(131072,OpenRouterModelCatalog.contextLengthFor("vision-audio:free",5001L))
  assertEquals(8192,OpenRouterModelCatalog.maxCompletionTokensFor("vision-audio:free",5001L))
  assertTrue(OpenRouterModelCatalog.isFreeVariant("vision-audio:free",5001L))
  assertFalse(OpenRouterModelCatalog.isFreeVariant("text-only",5001L))
  assertTrue(OpenRouterModelCatalog.inputModalitiesFor("text-only",5001L).contains("text"))
  OpenRouterModelCatalog.replace(emptyList())
 }
 @Test fun missingCapabilityMetadataRemainsUnknownRatherThanAssumingText(){
  val models=OpenRouterModelCatalog.parseCatalog("""{"data":[{"id":"unknown-capabilities","pricing":{"prompt":"0","completion":"0"},"architecture":{},"context_length":8192}]}""")
  OpenRouterModelCatalog.replace(models,7000L)
  assertTrue(OpenRouterModelCatalog.inputModalitiesFor("unknown-capabilities",7001L).isEmpty())
  assertTrue(OpenRouterModelCatalog.outputModalitiesFor("unknown-capabilities",7001L).isEmpty())
  OpenRouterModelCatalog.replace(emptyList())
 }
 @Test fun capabilityMetadataIsUnavailableWhenCatalogIsStale(){
  val models=OpenRouterModelCatalog.parseCatalog("""{"data":[{"id":"capable","pricing":{"prompt":"0","completion":"0"},"architecture":{"input_modalities":["text","image"]},"context_length":8192}]}""")
  OpenRouterModelCatalog.replace(models,1000L)
  val stale=1000L+OpenRouterModelCatalog.MAX_AGE_MILLIS+1L
  assertTrue(OpenRouterModelCatalog.inputModalitiesFor("capable",stale).isEmpty())
  assertNull(OpenRouterModelCatalog.contextLengthFor("capable",stale))
  OpenRouterModelCatalog.replace(emptyList())
 }
 @Test fun stalePricingIsNotFree(){
  OpenRouterModelCatalog.replace(listOf(OpenRouterModelInfo("m","M",ModelBillingTier.FREE,"0","0",false)),1000L)
  assertEquals(ModelBillingTier.FREE,OpenRouterModelCatalog.tierFor("m",1001L))
  val stale=1000L+OpenRouterModelCatalog.MAX_AGE_MILLIS+1L
  assertFalse(OpenRouterModelCatalog.isFresh(stale));assertEquals(ModelBillingTier.UNKNOWN,OpenRouterModelCatalog.tierFor("m",stale))
  OpenRouterModelCatalog.replace(emptyList())
 }
 @Test fun restoreInvalidatesCatalogsWrittenBeforePricingClassificationVersion() {
  val prefs=RuntimeEnvironment.getApplication().getSharedPreferences("openrouter_catalog_version_test",android.content.Context.MODE_PRIVATE)
  prefs.edit().clear().putString(OpenRouterModelCatalog.PREF_CATALOG,"""[{"id":"legacy-free","name":"Legacy Free","tier":"FREE","prompt":"0","completion":"0","images":false,"tools":false}]""")
   .putLong(OpenRouterModelCatalog.PREF_UPDATED_AT,System.currentTimeMillis()).commit()
  OpenRouterModelCatalog.restore(prefs)
  assertEquals(ModelBillingTier.UNKNOWN,OpenRouterModelCatalog.tierFor("legacy-free"))
  assertTrue(OpenRouterModelCatalog.verifiedFreeModels().isEmpty())
  val refreshed=OpenRouterModelInfo("verified-free","Verified Free",ModelBillingTier.FREE,"0","0",false)
  OpenRouterModelCatalog.persist(prefs,listOf(refreshed))
  assertEquals(OpenRouterModelCatalog.CATALOG_CLASSIFICATION_VERSION,prefs.getInt(OpenRouterModelCatalog.PREF_CLASSIFICATION_VERSION,0))
  OpenRouterModelCatalog.restore(prefs)
  assertEquals(ModelBillingTier.FREE,OpenRouterModelCatalog.tierFor("verified-free"))
  prefs.edit().clear().commit()
  OpenRouterModelCatalog.replace(emptyList())
 }
}
