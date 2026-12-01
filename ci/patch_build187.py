from pathlib import Path
import sys
root=Path(sys.argv[1])
def edit(rel, fn):
 p=root/rel; s=p.read_text() if p.exists() else ""; n=fn(s)
 if n!=s: p.write_text(n); print("Updated",rel)
edit("app/build.gradle.kts",lambda s:s.replace("versionCode = 186","versionCode = 187",1).replace('versionName = "1.10.140"','versionName = "1.10.141"',1))
edit("app/src/main/java/com/aetherai/app/data/AiProvider.kt",lambda s:s.replace('''    val statusCode: Int? = null,
    cause: Throwable? = null
) : Exception(message, cause) {''','''    val statusCode: Int? = null,
    cause: Throwable? = null,
    val diagnosticDetails: String = "",
    val quotaId: String = "",
    val quotaMetric: String = "",
    val quotaScope: String = "model",
    val retryDelayMillis: Long? = null
) : Exception(message, cause) {'''))
quota=r'''package com.aetherai.app.data
import android.content.SharedPreferences
import org.json.JSONObject
import java.util.concurrent.TimeUnit
data class GeminiQuotaError(val message:String,val quotaId:String="",val quotaMetric:String="",val model:String="",val scope:String="model",val retryDelayMillis:Long?=null,val diagnosticDetails:String="")
object GeminiQuotaErrorParser {
 fun parse(body:String):GeminiQuotaError {
  val root=runCatching{JSONObject(body)}.getOrNull()?:return GeminiQuotaError("Unreadable Gemini error response",diagnosticDetails=body.take(1200))
  val e=root.optJSONObject("error")?:root; val msg=e.optString("message").ifBlank{"Gemini request failed"}
  var id="";var metric="";var model="";var scope="model";var retry:Long?=null
  val details=e.optJSONArray("details")
  if(details!=null) for(i in 0 until details.length()){
   val d=details.optJSONObject(i)?:continue;val type=d.optString("@type")
   if(type.contains("QuotaFailure")){
    val v=d.optJSONArray("violations")?.optJSONObject(0)
    if(v!=null){id=v.optString("quotaId");metric=v.optString("quotaMetric");model=v.optJSONObject("quotaDimensions")?.optString("model").orEmpty();scope=if(model.isBlank())"project" else "model"}
   } else if(type.contains("RetryInfo")) {
    val raw=d.optString("retryDelay");val m=Regex("^([0-9]+(?:\\.[0-9]+)?)s$").matchEntire(raw.trim())
    retry=m?.groupValues?.get(1)?.toDoubleOrNull()?.let{(it*1000).toLong().coerceIn(1000L,TimeUnit.DAYS.toMillis(1))}
   }
  }
  val diag=buildString{append("HTTP error details: ").append(msg.take(900));if(id.isNotBlank())append("\nQuota ID: ").append(id.take(180));if(metric.isNotBlank())append("\nQuota metric: ").append(metric.take(180));if(model.isNotBlank())append("\nQuota model: ").append(model.take(100));append("\nQuota scope: ").append(scope);if(retry!=null)append("\nGoogle retry delay: ").append(retry).append(" ms")}.take(1600)
  return GeminiQuotaError(msg,id,metric,model,scope,retry,diag)
 }
}
object GeminiQuotaPolicy {
 fun cooldownMillis(id:String,retry:Long?):Long {
  if(retry!=null&&retry>0)return retry.coerceAtMost(TimeUnit.DAYS.toMillis(1))
  val q=id.lowercase()
  return when { "perday" in q||"per_day" in q->TimeUnit.HOURS.toMillis(24);"perminute" in q||"per_minute" in q->TimeUnit.MINUTES.toMillis(1);"persecond" in q||"per_second" in q->TimeUnit.SECONDS.toMillis(5);else->TimeUnit.MINUTES.toMillis(5) }
 }
}
class GeminiQuotaCooldownStore(private val prefs:SharedPreferences) {
 data class Cooldown(val untilMillis:Long,val reason:String,val scope:String)
 private fun k(model:String)="cooldown_${model.ifBlank{"*"}}"
 @Synchronized fun get(model:String,now:Long=System.currentTimeMillis()):Cooldown? {
  val a=read(k("*"));val b=read(k(model));val active=listOfNotNull(a,b).filter{it.untilMillis>now}.maxByOrNull{it.untilMillis}
  if(active==null){if(a!=null&&a.untilMillis<=now)prefs.edit().remove(k("*")).apply();if(b!=null&&b.untilMillis<=now)prefs.edit().remove(k(model)).apply()}
  return active
 }
 @Synchronized fun record(model:String,e:ProviderException,now:Long=System.currentTimeMillis()):Cooldown {
  val scope=if(e.quotaScope=="project")"project" else "model";val until=now+GeminiQuotaPolicy.cooldownMillis(e.quotaId,e.retryDelayMillis)
  val reason=listOf(e.quotaId,e.quotaMetric,e.message).filter{it.isNotBlank()}.joinToString(" · ").take(500);val key=k(if(scope=="project")"*" else model)
  prefs.edit().putLong(key,until).putString("${key}_reason",reason).putString("${key}_scope",scope).apply()
  return Cooldown(until,reason,scope)
 }
 @Synchronized fun clear(model:String){val key=k(model);prefs.edit().remove(key).remove("${key}_reason").remove("${key}_scope").apply()}
 private fun read(key:String):Cooldown? {val until=prefs.getLong(key,0L);if(until<=0)return null;return Cooldown(until,prefs.getString("${key}_reason","Gemini quota cooldown").orEmpty(),prefs.getString("${key}_scope","model").orEmpty())}
}
'''
p=quota
edit("app/src/main/java/com/aetherai/app/data/GeminiQuotaManager.kt",lambda s:p)
def gem(s):
 old='''                    val detail = runCatching {
                        JSONObject(body).optJSONObject("error")?.optString("message")
                    }.getOrNull()?.takeIf { it.isNotBlank() }
                    val message = detail ?: "Gemini request failed (${response.code}). Check your API key and model."'''
 new='''                    val parsedError = GeminiQuotaErrorParser.parse(body)
                    val detail = parsedError.message.takeIf { it.isNotBlank() }
                    val message = detail ?: "Gemini request failed (${response.code}). Check your API key and model."'''
 s=s.replace(old,new,1)
 old2='''                        message = message,
                        statusCode = response.code
                    )'''
 new2='''                        message = message,
                        statusCode = response.code,
                        diagnosticDetails = parsedError.diagnosticDetails,
                        quotaId = parsedError.quotaId,
                        quotaMetric = parsedError.quotaMetric,
                        quotaScope = parsedError.scope,
                        retryDelayMillis = parsedError.retryDelayMillis
                    )'''
 s=s.replace(old2,new2,1)
 old3='''                    val detail = runCatching {
                        JSONObject(body).optJSONObject("error")?.optString("message")
                    }.getOrNull()?.takeIf { it.isNotBlank() }

                    val message = detail ?: "Gemini request failed (${response.code}). Check your API key and model."'''
 new3='''                    val parsedError = GeminiQuotaErrorParser.parse(body)
                    val detail = parsedError.message.takeIf { it.isNotBlank() }

                    val message = detail ?: "Gemini request failed (${response.code}). Check your API key and model."'''
 s=s.replace(old3,new3,1)
 return s.replace(old2,new2,1)
edit("app/src/main/java/com/aetherai/app/data/GeminiProvider.kt",gem)
def router(s):
 s=s.replace('''    private val apiKeys: Map<String, String>
) {''','''    private val apiKeys: Map<String, String>,
    private val geminiCooldowns: GeminiQuotaCooldownStore? = null
) {''',1)
 marker='''        for ((index, route) in eligibleRoutes.withIndex()) {
            if (route.providerId in providersWithRejectedCredentials) {'''
 repl='''        for ((index, route) in eligibleRoutes.withIndex()) {
            if (route.providerId == "gemini") {
                val cd=geminiCooldowns?.get(route.model)
                if(cd!=null){val sec=((cd.untilMillis-System.currentTimeMillis()).coerceAtLeast(0L)+999L)/1000L
                    routeExecutionTrace.add("Google Gemini:${route.model} — skipped: quota cooldown (${sec}s remaining; ${cd.scope} scope)")
                    lastError=ProviderException("gemini",route.model,ProviderFailureKind.QUOTA_OR_RATE_LIMIT,"Gemini quota cooldown active for ${sec}s. ${cd.reason}")
                    continue
                }
            }
            if (route.providerId in providersWithRejectedCredentials) {'''
 if marker not in s: print("WARNING router loop marker not found")
 s=s.replace(marker,repl,1)
 s=s.replace('''                if (latestText.isNotBlank()) {
                    routeExecutionTrace[currentAttemptIndex]''','''                if (latestText.isNotBlank()) {
                    if(provider.id=="gemini") geminiCooldowns?.clear(route.model)
                    routeExecutionTrace[currentAttemptIndex]''',1)
 old='''                val detail = ex.message.orEmpty().replace('\\n', ' ').replace('\\r', ' ').take(180)
                routeExecutionTrace[currentAttemptIndex] = "${provider.displayName}:${route.model} — failed: ${ex.kind}${status} — ${detail}"'''
 new='''                val detail=(ex.message.orEmpty()+if(ex.diagnosticDetails.isNotBlank())" | ${ex.diagnosticDetails}" else "")
                    .replace('\\n',' ').replace('\\r',' ').take(420)
                if(provider.id=="gemini"&&ex.kind==ProviderFailureKind.QUOTA_OR_RATE_LIMIT){
                    val cd=geminiCooldowns?.record(route.model,ex)
                    if(cd!=null){val sec=((cd.untilMillis-System.currentTimeMillis()).coerceAtLeast(0L)+999L)/1000L
                        routeExecutionTrace[currentAttemptIndex]="${provider.displayName}:${route.model} — failed: ${ex.kind}${status} — ${detail} — cooldown ${sec}s (${cd.scope})"
                    }else routeExecutionTrace[currentAttemptIndex]="${provider.displayName}:${route.model} — failed: ${ex.kind}${status} — ${detail}"
                }else routeExecutionTrace[currentAttemptIndex]="${provider.displayName}:${route.model} — failed: ${ex.kind}${status} — ${detail}"'''
 if old not in s: print("WARNING router catch marker not found")
 return s.replace(old,new,1)
edit("app/src/main/java/com/aetherai/app/data/OpenAiCompatibleProvider.kt",router)
def main(s):
 old='''                val router = QuotaAwareRouter(
                    providers = providersMap,
                    apiKeys = providerKeys
                )'''
 new='''                val geminiCooldownStore = com.aetherai.app.data.GeminiQuotaCooldownStore(
                    context.getSharedPreferences("nous_gemini_quota_cooldowns", android.content.Context.MODE_PRIVATE)
                )
                val router = QuotaAwareRouter(
                    providers = providersMap,
                    apiKeys = providerKeys,
                    geminiCooldowns = geminiCooldownStore
                )'''
 if old not in s: print("WARNING router constructor marker not found")
 s=s.replace(old,new,1)
 s=s.replace('''                        onCopy = { copyText(m.text) },
                        onSpeak = { speak(m.text) },''','''                        onCopy = { copyText(m.text) },
                        onCopyDiagnostics = {
                            copyText(buildString {
                                appendLine("NOUS routing diagnostics")
                                appendLine("Provider: ${m.providerName}")
                                appendLine("Model: ${m.modelId}")
                                appendLine("Mode: ${m.routingModeLabel}")
                                appendLine("Planned order: ${m.plannedRouteOrder}")
                                appendLine("Actual attempts:")
                                appendLine(m.routeExecutionTrace)
                                if(m.fallbackReason.isNotBlank())appendLine("Fallback reason: ${m.fallbackReason}")
                            }.trim())
                        },
                        onSpeak = { speak(m.text) },''',1)
 s=s.replace('''    onCopy: () -> Unit = {},
    onSpeak: () -> Unit = {},''','''    onCopy: () -> Unit = {},
    onCopyDiagnostics: () -> Unit = {},
    onSpeak: () -> Unit = {},''',1)
 old4='''                    if (message.routeExecutionTrace.isNotBlank()) {
                        Text("Actual attempts:\\n${message.routeExecutionTrace}", color = if (message.didFailOver) Color(0xFFFFC078) else Muted, fontSize = 10.sp, lineHeight = 14.sp, maxLines = 5)
                    }'''
 new4='''                    if (message.routeExecutionTrace.isNotBlank()) {
                        Text("Actual attempts:\\n${message.routeExecutionTrace}", color = if (message.didFailOver) Color(0xFFFFC078) else Muted, fontSize = 10.sp, lineHeight = 14.sp, maxLines = 7)
                        Text("Copy diagnostics",color=Cyan,fontSize=11.sp,fontWeight=FontWeight.SemiBold,
                            modifier=Modifier.clickable{onCopyDiagnostics()}.padding(top=3.dp))
                    }'''
 if old4 not in s: print("WARNING diagnostic UI marker not found")
 return s.replace(old4,new4,1)
edit("app/src/main/java/com/aetherai/app/MainActivity.kt",main)
test=r'''package com.aetherai.app.data
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.TimeUnit
class GeminiQuotaManagerTest {
 @Test fun parsesQuotaDimensionsAndRetryInfo(){
  val json="""{"error":{"code":429,"message":"Resource exhausted","details":[{"@type":"type.googleapis.com/google.rpc.QuotaFailure","violations":[{"quotaMetric":"generativelanguage.googleapis.com/generate_content_free_tier_requests","quotaId":"GenerateRequestsPerDayPerProjectPerModel-FreeTier","quotaDimensions":{"model":"gemini-3.8-flash","location":"global"}}]},{"@type":"type.googleapis.com/google.rpc.RetryInfo","retryDelay":"45.5s"}]}}"""
  val e=GeminiQuotaErrorParser.parse(json);assertEquals("GenerateRequestsPerDayPerProjectPerModel-FreeTier",e.quotaId);assertEquals("gemini-3.8-flash",e.model);assertEquals("model",e.scope);assertEquals(45500L,e.retryDelayMillis);assertTrue(e.diagnosticDetails.contains("Quota ID"))
 }
 @Test fun missingModelDimensionMeansProjectScope(){
  val e=GeminiQuotaErrorParser.parse("""{"error":{"message":"Quota exhausted","details":[{"@type":"type.googleapis.com/google.rpc.QuotaFailure","violations":[{"quotaId":"ProjectRequestsPerMinute","quotaMetric":"requests","quotaDimensions":{"location":"global"}}]}]}}""")
  assertEquals("project",e.scope)
 }
 @Test fun cooldownPolicyUsesRetryHintThenQuotaWindow(){
  assertEquals(12000L,GeminiQuotaPolicy.cooldownMillis("PerDay",12000L))
  assertEquals(TimeUnit.DAYS.toMillis(1),GeminiQuotaPolicy.cooldownMillis("PerDay",null))
  assertEquals(TimeUnit.MINUTES.toMillis(1),GeminiQuotaPolicy.cooldownMillis("PerMinute",null))
  assertEquals(TimeUnit.MINUTES.toMillis(5),GeminiQuotaPolicy.cooldownMillis("",null))
 }
}
'''
edit("app/src/test/java/com/aetherai/app/data/GeminiQuotaManagerTest.kt",lambda s:test)
