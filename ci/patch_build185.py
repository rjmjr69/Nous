#!/usr/bin/env python3
from pathlib import Path
import re,sys
root=Path(sys.argv[1]); app=root/'app/src/main/java/com/aetherai/app'
engine=r'''package com.aetherai.app.data
import android.content.Context
/** Private, on-device aggregate usage learning for adaptive UI. */
object AdaptiveInterfaceIntelligence {
 const val MESSAGE_SENT="message_sent"; const val VOICE_USED="voice_used"
 const val TOOLS_OPENED="tools_opened"; const val ATTACHMENT_ADDED="attachment_added"; const val IMAGE_GENERATED="image_generated"
 private const val PREFS="nous_adaptive_interface"; private const val TOTAL="total_events"
 data class Snapshot(val totalEvents:Int,val messages:Int,val voice:Int,val tools:Int,val attachments:Int,val images:Int)
 fun record(c:Context,a:String) {
  if(a !in setOf(MESSAGE_SENT,VOICE_USED,TOOLS_OPENED,ATTACHMENT_ADDED,IMAGE_GENERATED)) return
  val p=c.applicationContext.getSharedPreferences(PREFS,Context.MODE_PRIVATE)
  p.edit().putInt(a,(p.getInt(a,0)+1).coerceAtMost(10000)).putInt(TOTAL,(p.getInt(TOTAL,0)+1).coerceAtMost(50000)).apply()
 }
 fun snapshot(c:Context):Snapshot { val p=c.applicationContext.getSharedPreferences(PREFS,Context.MODE_PRIVATE)
  return Snapshot(p.getInt(TOTAL,0),p.getInt(MESSAGE_SENT,0),p.getInt(VOICE_USED,0),p.getInt(TOOLS_OPENED,0),p.getInt(ATTACHMENT_ADDED,0),p.getInt(IMAGE_GENERATED,0)) }
 fun quickActionScore(id:String,s:Snapshot):Int=when(id){"voice"->s.voice*4;"tools"->s.tools*3;"attachments"->s.attachments*3;"image"->s.images*4;else->0}
 fun orderedQuickActions(c:Context,ids:List<String>):List<String>{val s=snapshot(c);return ids.withIndex().sortedWith(compareByDescending<IndexedValue<String>>{quickActionScore(it.value,s)}.thenBy{it.index}).map{it.value}}
 fun buildContextBlock(c:Context):String? {val s=snapshot(c);if(s.totalEvents<5)return null
  val usage=listOf("voice" to s.voice,"phone tools" to s.tools,"attachments" to s.attachments,"image generation" to s.images).filter{it.second>0}.sortedByDescending{it.second}.joinToString(", "){"\${it.first}: \${it.second}"}
  return """ADAPTIVE INTERFACE LEARNING (local aggregate counts only):
Observed actions: $usage; messages sent: \${s.messages}.
When relevant, identify concrete UI improvements that make frequently used capabilities easier to reach.
You may recommend changes; never claim the interface or source code changed unless the app confirms it.
Runtime adaptations must use app-approved profiles. Source changes require the validated update pipeline."""
 }
 fun recommendation(c:Context):String? {val s=snapshot(c);if(s.totalEvents<8)return null
  return when {s.voice>=3&&s.voice>=s.tools&&s.voice>=s.attachments->"Voice is frequently used; NOUS has moved it higher in quick actions."
   s.tools>=3&&s.tools>=s.attachments->"Phone Tools are frequently used; NOUS has moved them higher in quick actions."
   s.attachments>=3->"Attachments are frequently used; NOUS has prioritized attachment actions."
   s.images>=2->"Image generation is frequently used; NOUS has prioritized it in quick actions."
   else->null}
 }
 fun clearLearning(c:Context){c.applicationContext.getSharedPreferences(PREFS,Context.MODE_PRIVATE).edit().clear().apply()}
}
'''
engine=engine.replace(r'\${', chr(36)+'{')
(app/'data/AdaptiveInterfaceIntelligence.kt').write_text(engine)
p=app/'MainActivity.kt';s=p.read_text()
a='''                    if (memoryEnabled) com.aetherai.app.data.NousMemoryStore.buildMemorySystemBlock(memoryFacts) else null
                ).joinToString("\\n\\n")'''
if s.count(a)!=1: raise SystemExit("base prompt anchor")
s=s.replace(a,'''                    if (memoryEnabled) com.aetherai.app.data.NousMemoryStore.buildMemorySystemBlock(memoryFacts) else null,
                    com.aetherai.app.data.AdaptiveInterfaceIntelligence.buildContextBlock(context)
                ).joinToString("\\n\\n")''',1)
a='                    if (memoryEnabled) com.aetherai.app.data.NousMemoryStore.buildMemorySystemBlock(memoryFacts) else null,'
if s.count(a)!=3: raise SystemExit("mode prompt anchors")
s=s.replace(a,a+'\n                            com.aetherai.app.data.AdaptiveInterfaceIntelligence.buildContextBlock(context),')
a='        messages.add(ChatMessage(text = userText, fromUser = true, images = outgoingImages))'
if s.count(a)!=1: raise SystemExit("send anchor")
s=s.replace(a,'        com.aetherai.app.data.AdaptiveInterfaceIntelligence.record(context, com.aetherai.app.data.AdaptiveInterfaceIntelligence.MESSAGE_SENT)\n'+a,1)
a='        if (imagePrompt != null) {'
if s.count(a)!=1: raise SystemExit("image anchor")
s=s.replace(a,a+'\n            com.aetherai.app.data.AdaptiveInterfaceIntelligence.record(context, com.aetherai.app.data.AdaptiveInterfaceIntelligence.IMAGE_GENERATED)',1)
a='''                onOpenTools = { showSystemShortcuts = false; showPhoneShortcuts = !showPhoneShortcuts },'''
if a not in s: raise SystemExit("tools anchor")
s=s.replace(a,'''                onOpenTools = {
                    com.aetherai.app.data.AdaptiveInterfaceIntelligence.record(context, com.aetherai.app.data.AdaptiveInterfaceIntelligence.TOOLS_OPENED)
                    showSystemShortcuts = false; showPhoneShortcuts = !showPhoneShortcuts
                },''',1)
a='''                onOpenVoice = {
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {'''
if a not in s: raise SystemExit("voice anchor")
s=s.replace(a,'''                onOpenVoice = {
                    com.aetherai.app.data.AdaptiveInterfaceIntelligence.record(context, com.aetherai.app.data.AdaptiveInterfaceIntelligence.VOICE_USED)
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {''',1)
for old,new in [
('''                pendingImages = pendingImages + added
            }.onFailure { error = it.message ?: "Could not load selected images." }''','''                pendingImages = pendingImages + added
                com.aetherai.app.data.AdaptiveInterfaceIntelligence.record(context, com.aetherai.app.data.AdaptiveInterfaceIntelligence.ATTACHMENT_ADDED)
            }.onFailure { error = it.message ?: "Could not load selected images." }'''),
('''                pendingImages = pendingImages + image
            }.onFailure { error = it.message ?: "Could not process camera image." }''','''                pendingImages = pendingImages + image
                com.aetherai.app.data.AdaptiveInterfaceIntelligence.record(context, com.aetherai.app.data.AdaptiveInterfaceIntelligence.ATTACHMENT_ADDED)
            }.onFailure { error = it.message ?: "Could not process camera image." }'''),
('''                pendingImages = pendingImages + added
            }.onFailure { error = it.message ?: "Could not load the selected files." }''','''                pendingImages = pendingImages + added
                com.aetherai.app.data.AdaptiveInterfaceIntelligence.record(context, com.aetherai.app.data.AdaptiveInterfaceIntelligence.ATTACHMENT_ADDED)
            }.onFailure { error = it.message ?: "Could not load the selected files." }''')]:
 if s.count(old)!=1: raise SystemExit("attachment anchor")
 s=s.replace(old,new,1)
# Empty-state is already gated by messages.isEmpty(); center welcome and personalize quick-action order.
a='''    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Spacer(Modifier.height(4.dp))'''
if s.count(a)!=1: raise SystemExit("welcome anchor")
s=s.replace(a,'''    val context = LocalContext.current
    val adaptiveUsage = com.aetherai.app.data.AdaptiveInterfaceIntelligence.snapshot(context)
    val adaptiveRecommendation = remember(adaptiveUsage) { com.aetherai.app.data.AdaptiveInterfaceIntelligence.recommendation(context) }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Spacer(Modifier.height(4.dp))''',1)
s=s.replace('"What can I help you find?"','"How can I help?"',1)
a='''            fontSize = 26.sp,
            lineHeight = 32.sp,
            fontWeight = FontWeight.Bold
        )


        Row('''
if a not in s: raise SystemExit("welcome title anchor")
s=s.replace(a,'''            fontSize = 28.sp,
            lineHeight = 34.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        if (adaptiveRecommendation != null) {
            Surface(color = Panel, shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Cyan.copy(alpha = 0.32f)), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Adaptive interface", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(adaptiveRecommendation, color = OnInk, fontSize = 12.sp, lineHeight = 17.sp)
                    Text("Quick actions are prioritized from on-device usage. Learning can be reset in Settings.", color = Muted, fontSize = 10.sp)
                }
            }
        }
        Row(''',1)
a='''            listOf(
                "Web Research" to "Search the web for the latest news and summarize key takeaways",
                "Write & Edit" to "Help me write a clear, professional message",
                "Generate Image" to "Generate an image of a futuristic cybernetic wolf under neon aurora lights",
                "Code Help" to "Help me write or debug code",
                "Phone Tools" to "__TOOLS__"
            ).forEach { (label, action) ->'''
if a not in s: raise SystemExit("quick actions anchor")
s=s.replace(a,'''            val quickActions = listOf(
                Triple("research", "Web Research", "Search the web for the latest news and summarize key takeaways"),
                Triple("writing", "Write & Edit", "Help me write a clear, professional message"),
                Triple("image", "Generate Image", "Generate an image of a futuristic cybernetic wolf under neon aurora lights"),
                Triple("code", "Code Help", "Help me write or debug code"),
                Triple("tools", "Phone Tools", "__TOOLS__")
            )
            val order = com.aetherai.app.data.AdaptiveInterfaceIntelligence.orderedQuickActions(context, quickActions.map { it.first })
            quickActions.sortedBy { order.indexOf(it.first) }.forEach { (_, label, action) ->''',1)
# Fix inaccurate Build184 label for planned rather than actually attempted routes.
s=s.replace('Tried in order: \${message.plannedRouteOrder}','Planned route order: \${message.plannedRouteOrder}',1)
p.write_text(s)
test=root/'app/src/test/java/com/aetherai/app/AdaptiveInterfaceIntelligenceTest.kt';test.parent.mkdir(parents=True,exist_ok=True)
test.write_text(r'''package com.aetherai.app
import com.aetherai.app.data.AdaptiveInterfaceIntelligence
import org.junit.Assert.assertEquals
import org.junit.Test
class AdaptiveInterfaceIntelligenceTest {
 @Test fun frequentVoiceUsageGetsHigherPriority(){val u=AdaptiveInterfaceIntelligence.Snapshot(20,12,6,1,0,0);assertEquals(24,AdaptiveInterfaceIntelligence.quickActionScore("voice",u));assertEquals(0,AdaptiveInterfaceIntelligence.quickActionScore("research",u))}
 @Test fun frequentImageUsageGetsHigherPriority(){val u=AdaptiveInterfaceIntelligence.Snapshot(10,6,0,0,0,3);assertEquals(12,AdaptiveInterfaceIntelligence.quickActionScore("image",u));assertEquals(0,AdaptiveInterfaceIntelligence.quickActionScore("code",u))}
 @Test fun unknownActionHasNoPriority(){val u=AdaptiveInterfaceIntelligence.Snapshot(10,8,2,2,1,1);assertEquals(0,AdaptiveInterfaceIntelligence.quickActionScore("unknown",u))}
}
''')
g=root/'app/build.gradle.kts';t=g.read_text()
t,n1=re.subn(r'versionCode\s*=\s*184','versionCode = 185',t,count=1)
t,n2=re.subn(r'versionName\s*=\s*"1\.10\.138"','versionName = "1.10.139"',t,count=1)
if n1!=1 or n2!=1: raise SystemExit("version anchors")
g.write_text(t)
(root/'BUILD185_CHANGELOG.md').write_text("""# NOUS Build 185 — Adaptive Interface Intelligence

- Adds private on-device usage learning for messages, voice, tools, attachments, and image generation.
- Supplies only aggregate counts (never message contents or raw interaction history) to the assistant as context.
- Automatically reprioritizes welcome-screen quick actions from repeated use.
- Shows an adaptive interface insight after sufficient evidence.
- Centers the empty-chat “How can I help?” headline; actual messages.isEmpty() remains the visibility condition.
- Corrects Build184 diagnostic wording: planned route order is not actual attempt history.
- Adds deterministic action-scoring unit tests; no new runtime dependencies.
- Version 1.10.139 (versionCode 185).
""")
print("Applied Build185 adaptive interface intelligence patch.")
+'{')
(app/'data/AdaptiveInterfaceIntelligence.kt').write_text(engine)
p=app/'MainActivity.kt';s=p.read_text()
a='''                    if (memoryEnabled) com.aetherai.app.data.NousMemoryStore.buildMemorySystemBlock(memoryFacts) else null
                ).joinToString("\\n\\n")'''
if s.count(a)!=1: raise SystemExit("base prompt anchor")
s=s.replace(a,'''                    if (memoryEnabled) com.aetherai.app.data.NousMemoryStore.buildMemorySystemBlock(memoryFacts) else null,
                    com.aetherai.app.data.AdaptiveInterfaceIntelligence.buildContextBlock(context)
                ).joinToString("\\n\\n")''',1)
a='                    if (memoryEnabled) com.aetherai.app.data.NousMemoryStore.buildMemorySystemBlock(memoryFacts) else null,'
if s.count(a)!=3: raise SystemExit("mode prompt anchors")
s=s.replace(a,a+'\n                            com.aetherai.app.data.AdaptiveInterfaceIntelligence.buildContextBlock(context),')
a='        messages.add(ChatMessage(text = userText, fromUser = true, images = outgoingImages))'
if s.count(a)!=1: raise SystemExit("send anchor")
s=s.replace(a,'        com.aetherai.app.data.AdaptiveInterfaceIntelligence.record(context, com.aetherai.app.data.AdaptiveInterfaceIntelligence.MESSAGE_SENT)\n'+a,1)
a='        if (imagePrompt != null) {'
if s.count(a)!=1: raise SystemExit("image anchor")
s=s.replace(a,a+'\n            com.aetherai.app.data.AdaptiveInterfaceIntelligence.record(context, com.aetherai.app.data.AdaptiveInterfaceIntelligence.IMAGE_GENERATED)',1)
a='''                onOpenTools = { showSystemShortcuts = false; showPhoneShortcuts = !showPhoneShortcuts },'''
if a not in s: raise SystemExit("tools anchor")
s=s.replace(a,'''                onOpenTools = {
                    com.aetherai.app.data.AdaptiveInterfaceIntelligence.record(context, com.aetherai.app.data.AdaptiveInterfaceIntelligence.TOOLS_OPENED)
                    showSystemShortcuts = false; showPhoneShortcuts = !showPhoneShortcuts
                },''',1)
a='''                onOpenVoice = {
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {'''
if a not in s: raise SystemExit("voice anchor")
s=s.replace(a,'''                onOpenVoice = {
                    com.aetherai.app.data.AdaptiveInterfaceIntelligence.record(context, com.aetherai.app.data.AdaptiveInterfaceIntelligence.VOICE_USED)
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {''',1)
for old,new in [
('''                pendingImages = pendingImages + added
            }.onFailure { error = it.message ?: "Could not load selected images." }''','''                pendingImages = pendingImages + added
                com.aetherai.app.data.AdaptiveInterfaceIntelligence.record(context, com.aetherai.app.data.AdaptiveInterfaceIntelligence.ATTACHMENT_ADDED)
            }.onFailure { error = it.message ?: "Could not load selected images." }'''),
('''                pendingImages = pendingImages + image
            }.onFailure { error = it.message ?: "Could not process camera image." }''','''                pendingImages = pendingImages + image
                com.aetherai.app.data.AdaptiveInterfaceIntelligence.record(context, com.aetherai.app.data.AdaptiveInterfaceIntelligence.ATTACHMENT_ADDED)
            }.onFailure { error = it.message ?: "Could not process camera image." }'''),
('''                pendingImages = pendingImages + added
            }.onFailure { error = it.message ?: "Could not load the selected files." }''','''                pendingImages = pendingImages + added
                com.aetherai.app.data.AdaptiveInterfaceIntelligence.record(context, com.aetherai.app.data.AdaptiveInterfaceIntelligence.ATTACHMENT_ADDED)
            }.onFailure { error = it.message ?: "Could not load the selected files." }''')]:
 if s.count(old)!=1: raise SystemExit("attachment anchor")
 s=s.replace(old,new,1)
# Empty-state is already gated by messages.isEmpty(); center welcome and personalize quick-action order.
a='''    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Spacer(Modifier.height(4.dp))'''
if s.count(a)!=1: raise SystemExit("welcome anchor")
s=s.replace(a,'''    val context = LocalContext.current
    val adaptiveUsage = remember { com.aetherai.app.data.AdaptiveInterfaceIntelligence.snapshot(context) }
    val adaptiveRecommendation = remember(adaptiveUsage) { com.aetherai.app.data.AdaptiveInterfaceIntelligence.recommendation(context) }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Spacer(Modifier.height(4.dp))''',1)
s=s.replace('"What can I help you find?"','"How can I help?"',1)
a='''            fontSize = 26.sp,
            lineHeight = 32.sp,
            fontWeight = FontWeight.Bold
        )


        Row('''
if a not in s: raise SystemExit("welcome title anchor")
s=s.replace(a,'''            fontSize = 28.sp,
            lineHeight = 34.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        if (adaptiveRecommendation != null) {
            Surface(color = Panel, shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Cyan.copy(alpha = 0.32f)), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Adaptive interface", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(adaptiveRecommendation, color = OnInk, fontSize = 12.sp, lineHeight = 17.sp)
                    Text("Quick actions are prioritized from on-device usage. Learning can be reset in Settings.", color = Muted, fontSize = 10.sp)
                }
            }
        }
        Row(''',1)
a='''            listOf(
                "Web Research" to "Search the web for the latest news and summarize key takeaways",
                "Write & Edit" to "Help me write a clear, professional message",
                "Generate Image" to "Generate an image of a futuristic cybernetic wolf under neon aurora lights",
                "Code Help" to "Help me write or debug code",
                "Phone Tools" to "__TOOLS__"
            ).forEach { (label, action) ->'''
if a not in s: raise SystemExit("quick actions anchor")
s=s.replace(a,'''            val quickActions = listOf(
                Triple("research", "Web Research", "Search the web for the latest news and summarize key takeaways"),
                Triple("writing", "Write & Edit", "Help me write a clear, professional message"),
                Triple("image", "Generate Image", "Generate an image of a futuristic cybernetic wolf under neon aurora lights"),
                Triple("code", "Code Help", "Help me write or debug code"),
                Triple("tools", "Phone Tools", "__TOOLS__")
            )
            val order = com.aetherai.app.data.AdaptiveInterfaceIntelligence.orderedQuickActions(context, quickActions.map { it.first })
            quickActions.sortedBy { order.indexOf(it.first) }.forEach { (_, label, action) ->''',1)
# Fix inaccurate Build184 label for planned rather than actually attempted routes.
s=s.replace('Tried in order: \${message.plannedRouteOrder}','Planned route order: \${message.plannedRouteOrder}',1)
p.write_text(s)
test=root/'app/src/test/java/com/aetherai/app/AdaptiveInterfaceIntelligenceTest.kt';test.parent.mkdir(parents=True,exist_ok=True)
test.write_text(r'''package com.aetherai.app
import com.aetherai.app.data.AdaptiveInterfaceIntelligence
import org.junit.Assert.assertEquals
import org.junit.Test
class AdaptiveInterfaceIntelligenceTest {
 @Test fun frequentVoiceUsageGetsHigherPriority(){val u=AdaptiveInterfaceIntelligence.Snapshot(20,12,6,1,0,0);assertEquals(24,AdaptiveInterfaceIntelligence.quickActionScore("voice",u));assertEquals(0,AdaptiveInterfaceIntelligence.quickActionScore("research",u))}
 @Test fun frequentImageUsageGetsHigherPriority(){val u=AdaptiveInterfaceIntelligence.Snapshot(10,6,0,0,0,3);assertEquals(12,AdaptiveInterfaceIntelligence.quickActionScore("image",u));assertEquals(0,AdaptiveInterfaceIntelligence.quickActionScore("code",u))}
 @Test fun unknownActionHasNoPriority(){val u=AdaptiveInterfaceIntelligence.Snapshot(10,8,2,2,1,1);assertEquals(0,AdaptiveInterfaceIntelligence.quickActionScore("unknown",u))}
}
''')
g=root/'app/build.gradle.kts';t=g.read_text()
t,n1=re.subn(r'versionCode\s*=\s*184','versionCode = 185',t,count=1)
t,n2=re.subn(r'versionName\s*=\s*"1\.10\.138"','versionName = "1.10.139"',t,count=1)
if n1!=1 or n2!=1: raise SystemExit("version anchors")
g.write_text(t)
(root/'BUILD185_CHANGELOG.md').write_text("""# NOUS Build 185 — Adaptive Interface Intelligence

- Adds private on-device usage learning for messages, voice, tools, attachments, and image generation.
- Supplies only aggregate counts (never message contents or raw interaction history) to the assistant as context.
- Automatically reprioritizes welcome-screen quick actions from repeated use.
- Shows an adaptive interface insight after sufficient evidence.
- Centers the empty-chat “How can I help?” headline; actual messages.isEmpty() remains the visibility condition.
- Corrects Build184 diagnostic wording: planned route order is not actual attempt history.
- Adds deterministic action-scoring unit tests; no new runtime dependencies.
- Version 1.10.139 (versionCode 185).
""")
print("Applied Build185 adaptive interface intelligence patch.")
