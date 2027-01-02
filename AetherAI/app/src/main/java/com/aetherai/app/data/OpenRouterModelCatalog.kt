package com.aetherai.app.data
import android.content.SharedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class OpenRouterModelInfo(
 val id:String,
 val name:String,
 val tier:ModelBillingTier,
 val promptPrice:String,
 val completionPrice:String,
 val supportsImages:Boolean,
 val supportsTools:Boolean=false,
 val inputModalities:Set<String> = emptySet(),
 val outputModalities:Set<String> = emptySet(),
 val contextLength:Int? = null,
 val maxCompletionTokens:Int? = null,
 val isFreeVariant:Boolean = id.endsWith(":free", ignoreCase = true)
)
object OpenRouterModelCatalog {
 const val CATALOG_URL="https://openrouter.ai/api/v1/models"
 const val USER_CATALOG_URL="https://openrouter.ai/api/v1/models/user"
 fun catalogUrlFor(apiKey:String)=if(apiKey.isNotBlank()) "$USER_CATALOG_URL?output_modalities=all" else "$CATALOG_URL?output_modalities=all"
 const val PREF_CATALOG="openrouter_model_catalog_json"
 const val PREF_UPDATED_AT="openrouter_model_catalog_updated_at"
 const val PREF_CLASSIFICATION_VERSION="openrouter_model_catalog_classification_version"
 internal const val CATALOG_CLASSIFICATION_VERSION=2
 const val MAX_AGE_MILLIS=12L*60L*60L*1000L
 internal val client=OkHttpClient.Builder().connectTimeout(15,TimeUnit.SECONDS).readTimeout(30,TimeUnit.SECONDS).callTimeout(40,TimeUnit.SECONDS).followRedirects(false).followSslRedirects(false).build()
 @Volatile private var models:Map<String,OpenRouterModelInfo> = emptyMap()
 @Volatile private var verifiedAtMillis=0L
 fun parseCatalog(json:String):List<OpenRouterModelInfo>{
  val data=JSONObject(json).optJSONArray("data")?:JSONArray()
  val out=ArrayList<OpenRouterModelInfo>(data.length())
  for(i in 0 until data.length()){
   val item=data.optJSONObject(i)?:continue
   val id=item.optString("id","").trim(); if(id.isBlank()) continue
   val pricing=item.optJSONObject("pricing")?:JSONObject()
   val prompt=pricing.optString("prompt","").trim(); val completion=pricing.optString("completion","").trim()
   val p=prompt.toBigDecimalOrNull(); val c=completion.toBigDecimalOrNull()
   var tier=if(p==null||c==null||p.signum()<0||c.signum()<0) ModelBillingTier.UNKNOWN else if(p.signum()>0||c.signum()>0) ModelBillingTier.PAID else ModelBillingTier.FREE
   if(tier==ModelBillingTier.FREE) {
    val priceFields=pricing.keys()
    while(priceFields.hasNext()){
     val field=priceFields.next()
     if(field=="prompt"||field=="completion") continue
     val raw=pricing.opt(field)
     // An explicitly null future price component is not evidence of zero cost.
     // Fail closed because a newly introduced billable component may be unpriced here.
     if(raw==null||raw==JSONObject.NULL){if(tier!=ModelBillingTier.PAID) tier=ModelBillingTier.UNKNOWN;continue}
     val v=raw.toString().trim().toBigDecimalOrNull()
     if(v==null||v.signum()<0){if(tier!=ModelBillingTier.PAID) tier=ModelBillingTier.UNKNOWN;continue}
     if(v.signum()>0) tier=ModelBillingTier.PAID
    }
   }
   val architecture=item.optJSONObject("architecture")?:JSONObject()
   val modalities=architecture.optJSONArray("input_modalities")?:JSONArray()
   val inputModalities=(0 until modalities.length()).map{modalities.optString(it).trim().lowercase()}.filter{it.matches(Regex("[a-z0-9_-]{1,32}"))}.toSet()
   val output=architecture.optJSONArray("output_modalities")?:JSONArray()
   val outputModalities=(0 until output.length()).map{output.optString(it).trim().lowercase()}.filter{it.matches(Regex("[a-z0-9_-]{1,32}"))}.toSet()
   val images="image" in inputModalities
   val supported=item.optJSONArray("supported_parameters")?:JSONArray()
   val tools=(0 until supported.length()).any{supported.optString(it).equals("tools",true)}
   val topProvider=item.optJSONObject("top_provider")?:JSONObject()
   val contextLength=item.optInt("context_length",0).takeIf{it>0}
   val maxCompletionTokens=topProvider.optInt("max_completion_tokens",0).takeIf{it>0}
   out+=OpenRouterModelInfo(
    id,item.optString("name",id).ifBlank{id},tier,prompt,completion,images,tools,
    inputModalities,outputModalities,
    contextLength,maxCompletionTokens
   )
  }
  return out.distinctBy{it.id}
 }
 suspend fun refresh(apiKey:String=""):List<OpenRouterModelInfo> = withContext(Dispatchers.IO){
  val b=Request.Builder().url(catalogUrlFor(apiKey)).header("Accept","application/json").header("HTTP-Referer","https://github.com/rjmjr69/Nous").header("X-Title","NOUS").get()
  if(apiKey.isNotBlank()) b.header("Authorization","Bearer "+apiKey)
  client.newCall(b.build()).execute().use{r->
   val body=r.body?.string().orEmpty()
   if(!r.isSuccessful) throw IllegalStateException("OpenRouter model catalog request failed, HTTP "+r.code)
   val list=parseCatalog(body); if(list.isEmpty()) throw IllegalStateException("OpenRouter returned no model pricing metadata.")
   replace(list); list
  }
 }
 @Synchronized fun replace(items:List<OpenRouterModelInfo>,updatedAt:Long=System.currentTimeMillis()){models=items.associateBy{it.id};verifiedAtMillis=updatedAt}
 fun restore(prefs:SharedPreferences){
  // Cached FREE classifications from an older parser cannot be trusted after pricing rules change.
  if(prefs.getInt(PREF_CLASSIFICATION_VERSION,0)!=CATALOG_CLASSIFICATION_VERSION){
   replace(emptyList(),0L)
   return
  }
  val raw=prefs.getString(PREF_CATALOG,null)?:return; val stamp=prefs.getLong(PREF_UPDATED_AT,0L)
  val list=runCatching{val a=JSONArray(raw);(0 until a.length()).mapNotNull{i->
   val o=a.optJSONObject(i)?:return@mapNotNull null;val id=o.optString("id","").trim()
   val tier=runCatching{ModelBillingTier.valueOf(o.optString("tier","UNKNOWN"))}.getOrDefault(ModelBillingTier.UNKNOWN)
   if(id.isBlank())null else {
    val inputs=o.optJSONArray("inputModalities")?:JSONArray()
    val outputs=o.optJSONArray("outputModalities")?:JSONArray()
    val inputSet=(0 until inputs.length()).map{inputs.optString(it)} .toSet()
    val outputSet=(0 until outputs.length()).map{outputs.optString(it)} .toSet()
    OpenRouterModelInfo(
     id,o.optString("name",id),tier,o.optString("prompt",""),o.optString("completion",""),
     o.optBoolean("images",false),o.optBoolean("tools",false),inputSet,outputSet,
     o.optInt("contextLength",0).takeIf{it>0},o.optInt("maxCompletionTokens",0).takeIf{it>0}
    )
   }
  }}.getOrNull()?:return
  replace(list,stamp)
 }
 fun persist(prefs:SharedPreferences,items:List<OpenRouterModelInfo>){
  val a=JSONArray();items.forEach{o->
   val inputs=JSONArray().apply{o.inputModalities.sorted().forEach{put(it)}}
   val outputs=JSONArray().apply{o.outputModalities.sorted().forEach{put(it)}}
   a.put(JSONObject().put("id",o.id).put("name",o.name).put("tier",o.tier.name)
    .put("prompt",o.promptPrice).put("completion",o.completionPrice)
    .put("images",o.supportsImages).put("tools",o.supportsTools)
    .put("inputModalities",inputs).put("outputModalities",outputs)
    .put("contextLength",o.contextLength?:0).put("maxCompletionTokens",o.maxCompletionTokens?:0))
  }
  val now=System.currentTimeMillis()
  prefs.edit().putString(PREF_CATALOG,a.toString()).putLong(PREF_UPDATED_AT,now)
   .putInt(PREF_CLASSIFICATION_VERSION,CATALOG_CLASSIFICATION_VERSION).apply()
  replace(items,now)
 }
 fun isFresh(now:Long=System.currentTimeMillis())=verifiedAtMillis>0L&&now>=verifiedAtMillis&&now-verifiedAtMillis<=MAX_AGE_MILLIS
 fun tierFor(id:String,now:Long=System.currentTimeMillis())=if(isFresh(now))models[id.trim()]?.tier?:ModelBillingTier.UNKNOWN else ModelBillingTier.UNKNOWN
 fun verifiedFreeModels(now:Long=System.currentTimeMillis())=if(isFresh(now))models.values.filter{it.tier==ModelBillingTier.FREE}.sortedBy{it.id}else emptyList()
 fun allModels(now:Long=System.currentTimeMillis())=if(isFresh(now))models.values.sortedBy{it.id}else emptyList()
 fun supportsTools(id:String,now:Long=System.currentTimeMillis())=isFresh(now)&&models[id.trim()]?.supportsTools==true
 /** Unknown/stale model metadata is not treated as image-capable. */
 fun supportsImages(id:String,now:Long=System.currentTimeMillis())=isFresh(now)&&models[id.trim()]?.supportsImages==true
 fun inputModalitiesFor(id:String,now:Long=System.currentTimeMillis())=if(isFresh(now))models[id.trim()]?.inputModalities.orEmpty() else emptySet()
 fun outputModalitiesFor(id:String,now:Long=System.currentTimeMillis())=if(isFresh(now))models[id.trim()]?.outputModalities.orEmpty() else emptySet()
 fun contextLengthFor(id:String,now:Long=System.currentTimeMillis())=if(isFresh(now))models[id.trim()]?.contextLength else null
 fun maxCompletionTokensFor(id:String,now:Long=System.currentTimeMillis())=if(isFresh(now))models[id.trim()]?.maxCompletionTokens else null
 fun isFreeVariant(id:String,now:Long=System.currentTimeMillis())=isFresh(now)&&models[id.trim()]?.isFreeVariant==true
}