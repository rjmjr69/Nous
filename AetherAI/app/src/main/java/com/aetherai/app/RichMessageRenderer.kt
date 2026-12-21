package com.aetherai.app

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink

private sealed interface MarkdownBlock {
    data class Paragraph(val text: String) : MarkdownBlock
    data class Heading(val level: Int, val text: String) : MarkdownBlock
    data class BulletItem(val marker: String, val text: String) : MarkdownBlock
    data class CodeBlock(val language: String, val code: String) : MarkdownBlock
    data class ImageBlock(val alt: String, val source: String) : MarkdownBlock
    data class QuoteBlock(val text: String) : MarkdownBlock
    data class TableBlock(val headers: List<String>, val rows: List<List<String>>) : MarkdownBlock
}

private fun parseMarkdownBlocks(raw: String): List<MarkdownBlock> {
    val blocks = mutableListOf<MarkdownBlock>()
    val lines = raw.replace("\r\n", "\n").replace("\r", "\n").split("\n")
    var i = 0
    val paraBuf = mutableListOf<String>()

    fun flushPara() {
        if (paraBuf.isNotEmpty()) {
            blocks.add(MarkdownBlock.Paragraph(paraBuf.joinToString("\n")))
            paraBuf.clear()
        }
    }

    while (i < lines.size) {
        val line = lines[i]
        val trimmed = line.trimStart()
        if (trimmed.startsWith("```")) {
            flushPara()
            val lang = trimmed.removePrefix("```").trim()
            val codeLines = mutableListOf<String>()
            i++
            while (i < lines.size && !lines[i].trimStart().startsWith("```")) {
                codeLines.add(lines[i])
                i++
            }
            blocks.add(MarkdownBlock.CodeBlock(lang, codeLines.joinToString("\n")))
            i++
            continue
        }
        if (trimmed.isEmpty()) {
            flushPara()
            i++
            continue
        }
        val headingMatch = Regex("^(#{1,3})\\s+(.+)$").find(trimmed)
        if (headingMatch != null) {
            flushPara()
            blocks.add(MarkdownBlock.Heading(headingMatch.groupValues[1].length, headingMatch.groupValues[2]))
            i++
            continue
        }
        val imageMatch = Regex("""^!\[([^\]]*)\]\(([^)\s]+)(?:\s+"[^"]*")?\)$""").find(trimmed)
        if (imageMatch != null) {
            flushPara()
            blocks.add(MarkdownBlock.ImageBlock(imageMatch.groupValues[1], imageMatch.groupValues[2]))
            i++
            continue
        }
        if (trimmed.startsWith(">")) {
            flushPara()
            val quoteLines = mutableListOf<String>()
            while (i < lines.size && lines[i].trimStart().startsWith(">")) {
                quoteLines.add(lines[i].trimStart().removePrefix(">").trim())
                i++
            }
            blocks.add(MarkdownBlock.QuoteBlock(quoteLines.joinToString("\n")))
            continue
        }
        if (trimmed.contains("|") && i + 1 < lines.size &&
            lines[i + 1].trim().matches(Regex("""^\|?\s*:?-+:?\s*(\|\s*:?-+:?\s*)+\|?$"""))
        ) {
            flushPara()
            fun splitRow(r: String): List<String> =
                r.trim().removePrefix("|").removeSuffix("|").split("|").map { it.trim() }
            val headers = splitRow(lines[i])
            i += 2
            val rows = mutableListOf<List<String>>()
            while (i < lines.size && lines[i].trim().contains("|") && !lines[i].trim().startsWith("```")) {
                rows.add(splitRow(lines[i]))
                i++
            }
            blocks.add(MarkdownBlock.TableBlock(headers, rows))
            continue
        }
        val bulletMatch = Regex("""^([*\-•]|\d+\.)\s+(.+)$""").find(trimmed)
        if (bulletMatch != null) {
            flushPara()
            val rawMarker = bulletMatch.groupValues[1]
            val marker = if (rawMarker in listOf("*", "-", "•")) "•" else rawMarker
            blocks.add(MarkdownBlock.BulletItem(marker, bulletMatch.groupValues[2]))
            i++
            continue
        }
        paraBuf.add(line)
        i++
    }
    flushPara()
    return blocks
}

private val inlineUrlRegex = Regex("https?://[^\\s<>\"')]+")
private val inlineCiteRegex = Regex("""\[(\d+)\]""")

private fun formatInlineStyles(text: String, baseColor: Color): AnnotatedString = buildAnnotatedString {
    var idx = 0
    while (idx < text.length) {
        val urlMatch = inlineUrlRegex.find(text, idx)
        val citeMatch = inlineCiteRegex.find(text, idx)
        when {
            urlMatch != null && urlMatch.range.first == idx -> {
                val cleanUrl = urlMatch.value.trimEnd('.', ',', ';', ':', ')', ']')
                withLink(
                    LinkAnnotation.Url(
                        url = cleanUrl,
                        styles = TextLinkStyles(
                            style = SpanStyle(
                                color = NousPalette.PearlGlow,
                                textDecoration = TextDecoration.Underline
                            )
                        )
                    )
                ) {
                    append(cleanUrl)
                }
                idx += cleanUrl.length
            }
            citeMatch != null && citeMatch.range.first == idx -> {
                withStyle(
                    SpanStyle(
                        color = NousPalette.NeonViolet,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                ) {
                    append(citeMatch.value)
                }
                idx += citeMatch.value.length
            }
            text.startsWith("**", idx) -> {
                val end = text.indexOf("**", idx + 2)
                if (end > idx + 2) {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = Color.White)) {
                        append(text.substring(idx + 2, end))
                    }
                    idx = end + 2
                } else {
                    append(text[idx])
                    idx++
                }
            }
            text[idx] == '`' -> {
                val end = text.indexOf('`', idx + 1)
                if (end > idx + 1) {
                    withStyle(
                        SpanStyle(
                            fontFamily = FontFamily.Monospace,
                            color = NousPalette.NeonViolet,
                            background = NousPalette.VoidBlack
                        )
                    ) {
                        append(" " + text.substring(idx + 1, end) + " ")
                    }
                    idx = end + 1
                } else {
                    append(text[idx])
                    idx++
                }
            }
            else -> {
                withStyle(SpanStyle(color = baseColor)) {
                    append(text[idx])
                }
                idx++
            }
        }
    }
}

@Composable
fun RichMessageText(
    text: String,
    textColor: Color = LocalNousUi.current.textBody,
    textScale: Float = 1f,
    onCopyCode: (String) -> Unit = {},
    onUseCode: ((String, String) -> Unit)? = null,
    onPreviewCode: ((String, String) -> Unit)? = null,
    onSaveCode: ((String, String) -> Unit)? = null,
    onOpenImage: ((ImageBitmap, String) -> Unit)? = null
) {
    val blocks = remember(text) { parseMarkdownBlocks(text) }
    val ui = LocalNousUi.current
    val fs = ui.fontScale * textScale.coerceIn(0.8f, 2.4f)
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        blocks.forEach { block ->
            when (block) {
                is MarkdownBlock.Heading -> {
                    val size = when (block.level) {
                        1 -> (17f * fs).sp
                        2 -> (15.5f * fs).sp
                        else -> (14.5f * fs).sp
                    }
                    Text(
                        text = formatInlineStyles(block.text, NousPalette.PearlSilver),
                        fontSize = size,
                        fontWeight = FontWeight.Bold,
                        lineHeight = (size.value + 5f).sp
                    )
                }

                is MarkdownBlock.BulletItem -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = block.marker,
                            color = NousPalette.NeonViolet,
                            fontSize = (14f * fs).sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = formatInlineStyles(block.text, textColor),
                            fontSize = (14f * fs).sp,
                            lineHeight = (20f * fs).sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                is MarkdownBlock.ImageBlock -> {
                    InlineMarkdownImage(
                        alt = block.alt,
                        source = block.source,
                        onOpenImage = onOpenImage
                    )
                }

                is MarkdownBlock.Paragraph -> {
                    Text(
                        text = formatInlineStyles(block.text, textColor),
                        fontSize = (14f * fs).sp,
                        lineHeight = (21f * fs).sp
                    )
                }

                is MarkdownBlock.QuoteBlock -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(NousPalette.VoidBlack.copy(alpha = 0.55f))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(36.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(NousPalette.NeonViolet)
                        )
                        Text(
                            text = formatInlineStyles(block.text, NousPalette.PearlSilver),
                            fontSize = (13.5f * fs).sp,
                            lineHeight = (19.5f * fs).sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                is MarkdownBlock.TableBlock -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, NousPalette.NeonViolet.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                            .background(NousPalette.VoidBlack.copy(alpha = 0.65f))
                    ) {
                        Row(
                            modifier = Modifier
                                .background(NousPalette.NeonViolet.copy(alpha = 0.22f))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            block.headers.forEach { h ->
                                Text(
                                    text = formatInlineStyles(h, Color.White),
                                    fontSize = (12.5f * fs).sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.widthIn(min = 84.dp, max = 180.dp)
                                )
                            }
                        }
                        block.rows.forEach { row ->
                            Row(
                                modifier = Modifier
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                block.headers.indices.forEach { colIdx ->
                                    val cell = row.getOrElse(colIdx) { "" }
                                    Text(
                                        text = formatInlineStyles(cell, textColor),
                                        fontSize = (12.5f * fs).sp,
                                        lineHeight = (17.5f * fs).sp,
                                        modifier = Modifier.widthIn(min = 84.dp, max = 180.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                is MarkdownBlock.CodeBlock -> {
                    var showLineNums by remember(block.code) { mutableStateOf(false) }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(NousPalette.VoidBlack, RoundedCornerShape(12.dp))
                            .border(1.dp, NousPalette.BorderPearl, RoundedCornerShape(12.dp))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(NousPalette.MidnightPearlDark, RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                                .padding(start = 10.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = block.language.ifBlank { "code" }.uppercase(),
                                color = NousPalette.SoftLavender,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = { showLineNums = !showLineNums },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                modifier = Modifier.heightIn(min = 40.dp)
                            ) {
                                Text(
                                    text = if (showLineNums) "1..N: ON" else "# Lines",
                                    color = if (showLineNums) NousPalette.PearlGlow else NousPalette.MutedPearl,
                                    fontSize = (10.5f * ui.fontScale).sp
                                )
                            }
                            if (onPreviewCode != null && com.aetherai.app.data.CodeCanvasExporter.isPreviewable(block.language, block.code)) {
                                TextButton(
                                    onClick = { onPreviewCode(block.language, block.code) },
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                    modifier = Modifier.heightIn(min = 40.dp)
                                ) {
                                    Text("Preview", color = NousPalette.NeonViolet, fontSize = (10.5f * ui.fontScale).sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            if (onSaveCode != null) {
                                TextButton(
                                    onClick = { onSaveCode(block.language, block.code) },
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                    modifier = Modifier.heightIn(min = 40.dp)
                                ) {
                                    Text("Save", color = NousPalette.SoftLavender, fontSize = (10.5f * ui.fontScale).sp)
                                }
                            }
                            if (onUseCode != null) {
                                TextButton(
                                    onClick = { onUseCode(block.language, block.code) },
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                    modifier = Modifier.heightIn(min = 40.dp)
                                ) {
                                    Text("Prompt", color = NousPalette.PearlGlow, fontSize = (10.5f * ui.fontScale).sp)
                                }
                            }
                            TextButton(
                                onClick = { onCopyCode(block.code) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.heightIn(min = 40.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    NousCustomIcon(type = NousIconType.COPY, tint = NousPalette.NeonViolet, size = 13.dp)
                                    Text("Copy", color = ui.accentColor, fontSize = (11f * ui.fontScale).sp)
                                }
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(10.dp)
                        ) {
                            val renderedCode = if (!showLineNums) {
                                block.code
                            } else {
                                val codeLines = block.code.lines()
                                val width = codeLines.size.toString().length.coerceAtLeast(2)
                                codeLines.mapIndexed { idx, ln ->
                                    "${(idx + 1).toString().padStart(width, ' ')} | $ln"
                                }.joinToString("\n")
                            }
                            Text(
                                text = renderedCode,
                                color = NousPalette.PearlSilver,
                                fontFamily = FontFamily.Monospace,
                                fontSize = (12f * fs).sp,
                                lineHeight = (17f * fs).sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InlineMarkdownImage(
    alt: String,
    source: String,
    onOpenImage: ((ImageBitmap, String) -> Unit)? = null
) {
    var loadedBitmap by remember(source) { mutableStateOf<ImageBitmap?>(null) }
    var failed by remember(source) { mutableStateOf(false) }

    LaunchedEffect(source) {
        failed = false
        loadedBitmap = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            runCatching {
                val bytes: ByteArray? = when {
                    source.startsWith("data:image/", ignoreCase = true) && source.contains("base64,") -> {
                        val b64 = source.substringAfter("base64,")
                        Base64.decode(b64, Base64.DEFAULT)
                    }
                    source.startsWith("https://", ignoreCase = true) || source.startsWith("http://", ignoreCase = true) -> {
                        val conn = (java.net.URL(source).openConnection() as java.net.HttpURLConnection).apply {
                            connectTimeout = 12_000
                            readTimeout = 20_000
                            instanceFollowRedirects = true
                            setRequestProperty("User-Agent", "NOUS-Android/1.10.36")
                        }
                        conn.inputStream.use { it.readBytes() }
                    }
                    else -> null
                }
                if (bytes != null && bytes.isNotEmpty()) {
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
                } else null
            }.getOrNull()
        }
        if (loadedBitmap == null) failed = true
    }

    val bmp = loadedBitmap
    if (bmp != null) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Image(
                bitmap = bmp,
                contentDescription = alt.ifBlank { "Chat image" },
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp, max = 320.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(NousPalette.VoidBlack)
                    .clickable(enabled = onOpenImage != null) {
                        onOpenImage?.invoke(bmp, alt.ifBlank { "Image" })
                    }
            )
            if (alt.isNotBlank()) {
                Text(
                    text = alt,
                    color = NousPalette.SoftLavender,
                    fontSize = 11.sp
                )
            }
        }
    } else if (!failed) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .background(NousPalette.VoidBlack, RoundedCornerShape(12.dp))
                .border(1.dp, NousPalette.BorderPearl, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Loading image${if (alt.isNotBlank()) ": $alt" else "…"}",
                color = NousPalette.SoftLavender,
                fontSize = 12.sp
            )
        }
    }
}