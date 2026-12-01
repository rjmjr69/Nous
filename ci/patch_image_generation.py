#!/usr/bin/env python3
"""Repair NOUS image intent and authenticated free-provider generation for Build 180."""
from pathlib import Path
import sys

def main(project: Path) -> None:
    service = project / "app/src/main/java/com/aetherai/app/data/ImageGeneratorService.kt"
    gradle = project / "app/build.gradle.kts"
    tests = project / "app/src/test/java/com/aetherai/app/data/ImageGeneratorServiceTest.kt"
    if not service.is_file() or not gradle.is_file():
        raise SystemExit(f"Expected NOUS Android project under {project}")
    s = service.read_text(encoding="utf-8")

    if "bareSubjectImageIntentRegex" not in s:
        anchor = '''    private val directDrawRegex = Regex(
        """^(?:draw|paint|sketch|illustrate)(?:\\s+me)?\\s+(.+)$""",
        RegexOption.IGNORE_CASE
    )
'''
        addition = anchor + '''
    // Natural-language image requests need not contain the words image or picture.
    private val bareSubjectImageIntentRegex = Regex(
        """^(?:generate|create)(?:\\s+me|\\s+us|\\s+for\\s+me)?\\s+(?:(?:a|an|the)\\s+)?(.+)$""",
        RegexOption.IGNORE_CASE
    )
    private val nonImageArtifactStarts = setOf(
        "list", "table", "plan", "schedule", "summary", "report", "email", "letter",
        "document", "code", "function", "app", "application", "website", "recipe",
        "poem", "story", "outline", "checklist", "spreadsheet", "presentation"
    )
'''
        if anchor not in s: raise SystemExit("Image intent insertion anchor missing")
        s=s.replace(anchor,addition,1)

    old='''        directDrawRegex.find(withoutLeadIn)?.let { match ->
            val subject = cleanExtractedSubject(match.groupValues[1])
            val blocked = setOf("conclusion", "conclusions", "attention", "comparison", "comparisons", "line", "the line")
            if (subject.length >= 2 && subject.lowercase() !in blocked) return subject
        }

        return null
'''
    new='''        directDrawRegex.find(withoutLeadIn)?.let { match ->
            val subject = cleanExtractedSubject(match.groupValues[1])
            val blocked = setOf("conclusion", "conclusions", "attention", "comparison", "comparisons", "line", "the line")
            if (subject.length >= 2 && subject.lowercase() !in blocked) return subject
        }

        bareSubjectImageIntentRegex.find(withoutLeadIn)?.let { match ->
            val subject = cleanExtractedSubject(match.groupValues[1])
            val firstWord = subject.substringBefore(' ').lowercase().trim(',', ':', ';')
            if (subject.length >= 2 && firstWord !in nonImageArtifactStarts) return subject
        }

        return null
'''
    if "bareSubjectImageIntentRegex.find(withoutLeadIn)" not in s:
        if old not in s: raise SystemExit("Image extraction insertion anchor missing")
        s=s.replace(old,new,1)

    if "private fun buildLocalFallbackCard(" in s:
        a=s.index("    private fun buildLocalFallbackCard(")
        b=s.index("    private fun bytesToAttachment(",a)
        s=s[:a]+s[b:]

    fn=s.index("    suspend fun generateImage(")
    a=s.index('        val pollKey = apiKeys["pollinations"].orEmpty().trim()',fn)
    b=s.index("\n    }\n\n    suspend fun generateImages(",a)
    body='''        val pollKey = apiKeys["pollinations"].orEmpty().trim()
        if (pollKey.isBlank()) {
            throw IllegalStateException(
                "Pollinations is not connected. Open Settings and tap Connect Pollinations (sign in) to enable free image generation."
            )
        }

        val encoded = URLEncoder.encode(styledPrompt, StandardCharsets.UTF_8.name())
        val seed = seedOverride ?: ((System.currentTimeMillis() xor parsed.subject.hashCode().toLong()) and 0x7FFFFFFFL).toInt()
        val w = parsed.aspect.width
        val h = parsed.aspect.height
        val metaSuffix = "${parsed.aspect.id} · ${parsed.style.label}"
        val url = "https://gen.pollinations.ai/image/$encoded?model=flux&width=$w&height=$h&seed=$seed&nologo=true"
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "NOUS-Android/1.10.134")
            .header("Authorization", "Bearer $pollKey")
            .get()
            .build()

        client.newCall(request).execute().use { response ->
            val contentType = response.header("Content-Type").orEmpty().substringBefore(';').trim().lowercase()
            if (!response.isSuccessful) {
                val detail = response.body?.string()?.take(240).orEmpty()
                val hint = when (response.code) {
                    401, 403 -> "Pollinations authentication failed. Reconnect Pollinations in Settings and try again."
                    429 -> "Pollinations free image-generation quota is temporarily exhausted. Try again later."
                    else -> "Pollinations image generation failed (HTTP ${response.code})."
                }
                throw IllegalStateException(if (detail.isBlank()) hint else "$hint $detail")
            }
            if (!contentType.startsWith("image/")) {
                val detail = response.body?.string()?.take(240).orEmpty()
                throw IllegalStateException("Pollinations returned a non-image response${if (detail.isBlank()) "." else ": $detail"}")
            }
            val bytes = response.body?.bytes()?.takeIf { it.isNotEmpty() }
                ?: throw IllegalStateException("Pollinations returned an empty image response.")
            val attachment = bytesToAttachment(bytes, "Pollinations Flux: ${parsed.subject.take(36)}")
            GeneratedImageOutcome(
                attachment = attachment,
                engineLabel = "Pollinations Flux",
                caption = "Generated with Pollinations Flux for ${parsed.subject} ($metaSuffix · seed $seed)",
                resolvedPrompt = parsed.subject
            )
        }
'''
    s=s[:a]+body+s[b:]
    for imp in [
        "import android.graphics.Bitmap\n",
        "import okhttp3.MediaType.Companion.toMediaType\n",
        "import okhttp3.RequestBody.Companion.toRequestBody\n",
        "import org.json.JSONArray\n",
        "import org.json.JSONObject\n",
    ]: s=s.replace(imp,"")
    if "import android.graphics.Bitmap\\n" not in s:
        s=s.replace("import android.graphics.BitmapFactory\\n", "import android.graphics.Bitmap\\nimport android.graphics.BitmapFactory\\n", 1)
    s=s.replace(".trimEnd('.', '!')",".trimEnd('.', '!', '?')")
    service.write_text(s,encoding="utf-8")

    g=gradle.read_text(encoding="utf-8")
    if 'versionCode = 179' in g and 'versionName = "1.10.133"' in g:
        g=g.replace("versionCode = 179","versionCode = 180",1).replace('versionName = "1.10.133"','versionName = "1.10.134"',1)
        gradle.write_text(g,encoding="utf-8")
    elif not ('versionCode = 180' in g and 'versionName = "1.10.134"' in g):
        raise SystemExit("Unexpected app version; refusing to overwrite it")

    tests.parent.mkdir(parents=True,exist_ok=True)
    if not tests.exists():
        tests.write_text("""package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ImageGeneratorServiceTest {
    @Test fun recognizesNaturalLanguageImageRequestsWithoutImageNoun() {
        assertEquals("horse on a cow", ImageGeneratorService.extractImagePrompt("generate a horse on a cow"))
        assertEquals("red vintage truck", ImageGeneratorService.extractImagePrompt("Please create a red vintage truck"))
        assertEquals("dragon flying over a castle", ImageGeneratorService.extractImagePrompt("Could you generate a dragon flying over a castle?"))
    }
    @Test fun recognizesExplicitImageAndDrawingRequests() {
        assertEquals("a horse", ImageGeneratorService.extractImagePrompt("generate an image of a horse"))
        assertEquals("a mountain lake", ImageGeneratorService.extractImagePrompt("draw a mountain lake"))
        assertEquals("an old barn", ImageGeneratorService.extractImagePrompt("create a photorealistic picture of an old barn"))
    }
    @Test fun doesNotRouteOrdinaryWritingRequestsToImageGeneration() {
        assertNull(ImageGeneratorService.extractImagePrompt("generate a report about sales"))
        assertNull(ImageGeneratorService.extractImagePrompt("create a list of weekend chores"))
        assertNull(ImageGeneratorService.extractImagePrompt("write a story about a horse"))
    }
}
""",encoding="utf-8")
    changelog=project/"BUILD180_CHANGELOG.md"
    if not changelog.exists():
        changelog.write_text("""# NOUS Build 180 — Image Generation Repair

- Recognize natural-language image requests such as “generate a horse on a cow”.
- Preserve explicit image/drawing commands and avoid routing common writing requests to image generation.
- Use authenticated free Pollinations Flux image generation only; never automatically invoke paid image providers.
- Require a connected Pollinations key and report actionable authentication, quota, and upstream errors.
- Remove synthetic placeholder-card fallback so failed requests are reported honestly.
- Add image-intent regression tests.
""",encoding="utf-8")
    print("Applied Build 180 image-generation repair")

if __name__ == "__main__":
    if len(sys.argv)!=2: raise SystemExit("Usage: patch_image_generation.py <project-dir>")
    main(Path(sys.argv[1]).resolve())
