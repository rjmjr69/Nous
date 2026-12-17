package com.aetherai.app

import java.util.Locale

import androidx.compose.animation.core.animateFloat

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class NousAccentPreset(
    val id: String,
    val label: String,
    val primaryDark: Color,
    val accentDark: Color,
    val primaryLight: Color,
    val accentLight: Color
) {
    NOUS("nous", "NOUS Cyan-Violet", Color(0xFF6366F1), Color(0xFF38BDF8), Color(0xFF4F46E5), Color(0xFF0284C7)),
    VIOLET("violet", "Neon Violet", Color(0xFF9333EA), Color(0xFFC084FC), Color(0xFF7E22CE), Color(0xFF6D28D9)),
    CYAN("cyan", "Electric Cyan", Color(0xFF0284C7), Color(0xFF38BDF8), Color(0xFF0369A1), Color(0xFF0284C7)),
    EMERALD("emerald", "Emerald Pulse", Color(0xFF059669), Color(0xFF34D399), Color(0xFF047857), Color(0xFF059669)),
    AMBER("amber", "Solar Amber", Color(0xFFD97706), Color(0xFFFBBF24), Color(0xFFB45309), Color(0xFFD97706)),
    ROSE("rose", "Crimson Rose", Color(0xFFE11D48), Color(0xFFFB7185), Color(0xFFBE123C), Color(0xFFE11D48)),
    CRIMSON("crimson", "Crimson", Color(0xFFEF4444), Color(0xFFF87171), Color(0xFFB91C1C), Color(0xFFDC2626)),
    COBALT("cobalt", "Cobalt", Color(0xFF3B82F6), Color(0xFF60A5FA), Color(0xFF1D4ED8), Color(0xFF2563EB)),
    TEAL("teal", "Teal", Color(0xFF14B8A6), Color(0xFF2DD4BF), Color(0xFF0F766E), Color(0xFF0D9488)),
    LIME("lime", "Lime", Color(0xFF84CC16), Color(0xFFA3E635), Color(0xFF4D7C0F), Color(0xFF65A30D)),
    MAGENTA("magenta", "Magenta", Color(0xFFD946EF), Color(0xFFE879F9), Color(0xFFA21CAF), Color(0xFFC026D3)),
    GOLD("gold", "Gold", Color(0xFFEAB308), Color(0xFFFDE047), Color(0xFFA16207), Color(0xFFCA8A04)),
    SLATE("slate", "Steel Slate", Color(0xFF64748B), Color(0xFF94A3B8), Color(0xFF334155), Color(0xFF475569)),
    CORAL("coral", "Coral", Color(0xFFF97316), Color(0xFFFB923C), Color(0xFFC2410C), Color(0xFFEA580C)),
    INDIGO("indigo", "Indigo", Color(0xFF6366F1), Color(0xFF818CF8), Color(0xFF4338CA), Color(0xFF4F46E5)),
    ORANGE("orange", "Tangerine", Color(0xFFEA580C), Color(0xFFFDBA74), Color(0xFF9A3412), Color(0xFFC2410C)),
    MINT("mint", "Mint", Color(0xFF10B981), Color(0xFF6EE7B7), Color(0xFF047857), Color(0xFF059669)),
    PLUM("plum", "Plum", Color(0xFFA855F7), Color(0xFFD8B4FE), Color(0xFF6B21A8), Color(0xFF7E22CE)),
    BRONZE("bronze", "Bronze", Color(0xFFB45309), Color(0xFFD97706), Color(0xFF78350F), Color(0xFF92400E)),
    SKY("sky", "Sky Blue", Color(0xFF0EA5E9), Color(0xFF7DD3FC), Color(0xFF0369A1), Color(0xFF0284C7)),
    RUBY("ruby", "Ruby", Color(0xFFBE123C), Color(0xFFF43F5E), Color(0xFF881337), Color(0xFF9F1239));

    companion object {
        fun fromId(id: String?): NousAccentPreset {
            val cleaned = id?.trim().orEmpty()
            if (cleaned.startsWith("custom:", ignoreCase = true)) {
                val parsed = parseCustomColor(cleaned)
                if (parsed != null) {
                    val hsv = FloatArray(3)
                    android.graphics.Color.colorToHSV(android.graphics.Color.argb(255, (parsed.red * 255).toInt(), (parsed.green * 255).toInt(), (parsed.blue * 255).toInt()), hsv)
                    val hue = hsv[0]
                    return when {
                        hue < 18f || hue >= 342f -> CRIMSON
                        hue < 42f -> ORANGE
                        hue < 66f -> GOLD
                        hue < 95f -> LIME
                        hue < 165f -> EMERALD
                        hue < 190f -> TEAL
                        hue < 215f -> CYAN
                        hue < 250f -> COBALT
                        hue < 280f -> INDIGO
                        hue < 310f -> VIOLET
                        else -> MAGENTA
                    }
                }
            }
            return entries.firstOrNull { it.id.equals(cleaned, ignoreCase = true) } ?: NOUS
        }

        fun parseCustomColor(id: String?): Color? {
            val raw = id?.trim().orEmpty()
            if (!raw.startsWith("custom:", ignoreCase = true)) return null
            val hexPart = raw.substringAfter(":", "").trim().removePrefix("#")
            if (hexPart.length != 6) return null
            val rgb = hexPart.toLongOrNull(16) ?: return null
            return Color(0xFF000000L or rgb)
        }

        fun formatCustomId(color: Color): String {
            val r = (color.red.coerceIn(0f, 1f) * 255f).toInt().coerceIn(0, 255)
            val g = (color.green.coerceIn(0f, 1f) * 255f).toInt().coerceIn(0, 255)
            val b = (color.blue.coerceIn(0f, 1f) * 255f).toInt().coerceIn(0, 255)
            return String.format(Locale.ROOT, "custom:#%02X%02X%02X", r, g, b)
        }
    }
}

data class NousUiConfig(
    val isDark: Boolean = true,
    val fontScale: Float = 1.0f,
    val accent: NousAccentPreset = NousAccentPreset.NOUS,
    val customAccentColor: Color? = null
) {
    val bgColor: Color get() = if (isDark) Color(0xFF060913) else Color(0xFFF3F6FC)
    val panelColor: Color get() = if (isDark) Color(0xFF0D1324) else Color(0xFFFFFFFF)
    val highlightColor: Color get() = if (isDark) Color(0xFF16213B) else Color(0xFFE2E8F5)
    val barColor: Color get() = if (isDark) Color(0xFF03050B) else Color(0xFFE9EEF8)
    val textPrimary: Color get() = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val textBody: Color get() = if (isDark) Color(0xFFE2E8F0) else Color(0xFF1E293B)
    val textMuted: Color get() = if (isDark) Color(0xFF8B9DC3) else Color(0xFF475569)
    val borderColor: Color get() = if (isDark) Color(0xFF223052) else Color(0xFFCBD5E1)
    val primaryColor: Color get() = customAccentColor?.let { c ->
        if (isDark) c.copy(red = c.red * 0.85f, green = c.green * 0.85f, blue = c.blue * 0.85f)
        else c.copy(red = c.red * 0.72f, green = c.green * 0.72f, blue = c.blue * 0.72f)
    } ?: if (isDark) accent.primaryDark else accent.primaryLight
    val accentColor: Color get() = customAccentColor ?: if (isDark) accent.accentDark else accent.accentLight
    val userBubbleColor: Color get() = if (isDark) Color(0xFF172542) else Color(0xFFDBEAFE)
    val userBubbleHeaderColor: Color get() = if (isDark) Color(0xFF7DD3FC) else Color(0xFF1D4ED8)
}

val LocalNousUi = androidx.compose.runtime.staticCompositionLocalOf { NousUiConfig() }

object NousPalette {
    val VoidBlack = Color(0xFF03050B)
    val MidnightPearlDark = Color(0xFF060913)
    val MidnightPearlMid = Color(0xFF0D1324)
    val MidnightPearlHighlight = Color(0xFF16213B)
    val PearlSilver = Color(0xFFE0F2FE)
    val SoftLavender = Color(0xFFC084FC)
    val MutedPearl = Color(0xFF8B9DC3)
    val DeepPurple = Color(0xFF581C87)
    val ElectricPurple = Color(0xFF9333EA)
    val NeonViolet = Color(0xFFC084FC)
    val PearlGlow = Color(0xFF38BDF8)
    val BorderPearl = Color(0xFF223052)
}

enum class NousIconType {
    CHAT,
    EXPLORE,
    HISTORY,
    SETTINGS,
    TUNE,
    TOOLS,
    EXPORT,
    SEND,
    ATTACH,
    DOC,
    CAMERA,
    MIC,
    COPY,
    SPEAK,
    SHARE,
    RETRY,
    EDIT,
    DELETE,
    CHEVRON_DOWN,
    CLOSE,
    UPDATE
}

@Composable
fun NousLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    Image(
        painter = painterResource(id = R.drawable.ic_nous_brand_logo),
        contentDescription = "NOUS Logo",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
    )
}

@Composable
fun NousCustomIcon(
    type: NousIconType,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokeW = (w * 0.09f).coerceAtLeast(2f)
        val stroke = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)

        when (type) {
            NousIconType.CHAT -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.14f, h * 0.18f),
                    size = Size(w * 0.72f, h * 0.54f),
                    cornerRadius = CornerRadius(w * 0.16f, w * 0.16f),
                    style = stroke
                )
                val tail = Path().apply {
                    moveTo(w * 0.30f, h * 0.72f)
                    lineTo(w * 0.22f, h * 0.88f)
                    lineTo(w * 0.44f, h * 0.72f)
                }
                drawPath(tail, color = tint, style = stroke)
            }

            NousIconType.EXPLORE -> {
                val diamond = Path().apply {
                    moveTo(w * 0.50f, h * 0.12f)
                    lineTo(w * 0.62f, h * 0.38f)
                    lineTo(w * 0.88f, h * 0.50f)
                    lineTo(w * 0.62f, h * 0.62f)
                    lineTo(w * 0.50f, h * 0.88f)
                    lineTo(w * 0.38f, h * 0.62f)
                    lineTo(w * 0.12f, h * 0.50f)
                    lineTo(w * 0.38f, h * 0.38f)
                    close()
                }
                drawPath(diamond, color = tint, style = stroke)
                drawCircle(color = tint, radius = w * 0.07f, center = Offset(w * 0.50f, h * 0.50f))
            }

            NousIconType.HISTORY -> {
                drawArc(
                    color = tint,
                    startAngle = -60f,
                    sweepAngle = 295f,
                    useCenter = false,
                    topLeft = Offset(w * 0.16f, h * 0.16f),
                    size = Size(w * 0.68f, h * 0.68f),
                    style = stroke
                )
                drawLine(tint, Offset(w * 0.50f, h * 0.30f), Offset(w * 0.50f, h * 0.52f), strokeWidth = strokeW, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.50f, h * 0.52f), Offset(w * 0.66f, h * 0.60f), strokeWidth = strokeW, cap = StrokeCap.Round)
            }

            NousIconType.SETTINGS -> {
                drawCircle(color = tint, radius = w * 0.22f, center = Offset(w * 0.50f, h * 0.50f), style = stroke)
                for (i in 0 until 6) {
                    val angle = Math.toRadians((i * 60).toDouble())
                    val cos = Math.cos(angle).toFloat()
                    val sin = Math.sin(angle).toFloat()
                    drawLine(
                        color = tint,
                        start = Offset(w * 0.50f + cos * w * 0.26f, h * 0.50f + sin * h * 0.26f),
                        end = Offset(w * 0.50f + cos * w * 0.42f, h * 0.50f + sin * h * 0.42f),
                        strokeWidth = strokeW,
                        cap = StrokeCap.Round
                    )
                }
            }

            NousIconType.TUNE -> {
                val ys = listOf(0.26f, 0.50f, 0.74f)
                val knobs = listOf(0.68f, 0.32f, 0.60f)
                ys.forEachIndexed { idx, yFrac ->
                    val y = h * yFrac
                    val kx = w * knobs[idx]
                    drawLine(tint, Offset(w * 0.16f, y), Offset(w * 0.84f, y), strokeWidth = strokeW, cap = StrokeCap.Round)
                    drawCircle(color = tint, radius = w * 0.10f, center = Offset(kx, y))
                }
            }

            NousIconType.EXPORT -> {
                drawLine(tint, Offset(w * 0.50f, h * 0.56f), Offset(w * 0.50f, h * 0.14f), strokeWidth = strokeW, cap = StrokeCap.Round)
                val arrow = Path().apply {
                    moveTo(w * 0.32f, h * 0.32f)
                    lineTo(w * 0.50f, h * 0.14f)
                    lineTo(w * 0.68f, h * 0.32f)
                }
                drawPath(arrow, color = tint, style = stroke)
                val tray = Path().apply {
                    moveTo(w * 0.20f, h * 0.54f)
                    lineTo(w * 0.20f, h * 0.82f)
                    lineTo(w * 0.80f, h * 0.82f)
                    lineTo(w * 0.80f, h * 0.54f)
                }
                drawPath(tray, color = tint, style = stroke)
            }

            NousIconType.SEND -> {
                val plane = Path().apply {
                    moveTo(w * 0.16f, h * 0.20f)
                    lineTo(w * 0.88f, h * 0.50f)
                    lineTo(w * 0.16f, h * 0.80f)
                    lineTo(w * 0.30f, h * 0.50f)
                    close()
                }
                drawPath(plane, color = tint, style = stroke)
            }

            NousIconType.ATTACH -> {
                drawLine(tint, Offset(w * 0.50f, h * 0.20f), Offset(w * 0.50f, h * 0.80f), strokeWidth = strokeW * 1.1f, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.20f, h * 0.50f), Offset(w * 0.80f, h * 0.50f), strokeWidth = strokeW * 1.1f, cap = StrokeCap.Round)
            }

            NousIconType.DOC -> {
                val page = Path().apply {
                    moveTo(w * 0.24f, h * 0.14f)
                    lineTo(w * 0.60f, h * 0.14f)
                    lineTo(w * 0.76f, h * 0.30f)
                    lineTo(w * 0.76f, h * 0.86f)
                    lineTo(w * 0.24f, h * 0.86f)
                    close()
                }
                drawPath(page, color = tint, style = stroke)
                drawLine(tint, Offset(w * 0.36f, h * 0.48f), Offset(w * 0.64f, h * 0.48f), strokeWidth = strokeW * 0.8f, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.36f, h * 0.64f), Offset(w * 0.58f, h * 0.64f), strokeWidth = strokeW * 0.8f, cap = StrokeCap.Round)
            }

            NousIconType.CAMERA -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.14f, h * 0.28f),
                    size = Size(w * 0.72f, h * 0.52f),
                    cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                    style = stroke
                )
                drawCircle(color = tint, radius = w * 0.15f, center = Offset(w * 0.50f, h * 0.54f), style = stroke)
            }

            NousIconType.MIC -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.34f, h * 0.14f),
                    size = Size(w * 0.32f, h * 0.46f),
                    cornerRadius = CornerRadius(w * 0.16f, w * 0.16f),
                    style = stroke
                )
                drawArc(
                    color = tint,
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.22f, h * 0.36f),
                    size = Size(w * 0.56f, h * 0.36f),
                    style = stroke
                )
                drawLine(tint, Offset(w * 0.50f, h * 0.72f), Offset(w * 0.50f, h * 0.88f), strokeWidth = strokeW, cap = StrokeCap.Round)
            }

            NousIconType.COPY -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.32f, h * 0.28f),
                    size = Size(w * 0.50f, h * 0.54f),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
                    style = stroke
                )
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.18f, h * 0.16f),
                    size = Size(w * 0.50f, h * 0.54f),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
                    style = stroke
                )
            }

            NousIconType.SPEAK -> {
                val horn = Path().apply {
                    moveTo(w * 0.20f, h * 0.38f)
                    lineTo(w * 0.38f, h * 0.38f)
                    lineTo(w * 0.58f, h * 0.22f)
                    lineTo(w * 0.58f, h * 0.78f)
                    lineTo(w * 0.38f, h * 0.62f)
                    lineTo(w * 0.20f, h * 0.62f)
                    close()
                }
                drawPath(horn, color = tint, style = stroke)
                drawArc(
                    color = tint,
                    startAngle = -45f,
                    sweepAngle = 90f,
                    useCenter = false,
                    topLeft = Offset(w * 0.56f, h * 0.30f),
                    size = Size(w * 0.28f, h * 0.40f),
                    style = stroke
                )
            }

            NousIconType.SHARE -> {
                val n1 = Offset(w * 0.74f, h * 0.22f)
                val n2 = Offset(w * 0.26f, h * 0.50f)
                val n3 = Offset(w * 0.74f, h * 0.78f)
                drawLine(tint, n2, n1, strokeWidth = strokeW, cap = StrokeCap.Round)
                drawLine(tint, n2, n3, strokeWidth = strokeW, cap = StrokeCap.Round)
                drawCircle(color = tint, radius = w * 0.10f, center = n1)
                drawCircle(color = tint, radius = w * 0.10f, center = n2)
                drawCircle(color = tint, radius = w * 0.10f, center = n3)
            }

            NousIconType.RETRY -> {
                drawArc(
                    color = tint,
                    startAngle = 35f,
                    sweepAngle = 290f,
                    useCenter = false,
                    topLeft = Offset(w * 0.18f, h * 0.18f),
                    size = Size(w * 0.64f, h * 0.64f),
                    style = stroke
                )
                val tip = Path().apply {
                    moveTo(w * 0.68f, h * 0.16f)
                    lineTo(w * 0.80f, h * 0.34f)
                    lineTo(w * 0.60f, h * 0.38f)
                }
                drawPath(tip, color = tint, style = stroke)
            }

            NousIconType.EDIT -> {
                drawLine(tint, Offset(w * 0.22f, h * 0.78f), Offset(w * 0.74f, h * 0.22f), strokeWidth = strokeW * 1.15f, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.20f, h * 0.84f), Offset(w * 0.80f, h * 0.84f), strokeWidth = strokeW * 0.8f, cap = StrokeCap.Round)
            }

            NousIconType.DELETE -> {
                drawLine(tint, Offset(w * 0.20f, h * 0.26f), Offset(w * 0.80f, h * 0.26f), strokeWidth = strokeW, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.38f, h * 0.16f), Offset(w * 0.62f, h * 0.16f), strokeWidth = strokeW, cap = StrokeCap.Round)
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.28f, h * 0.26f),
                    size = Size(w * 0.44f, h * 0.58f),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
                    style = stroke
                )
            }

            NousIconType.CHEVRON_DOWN -> {
                val chev = Path().apply {
                    moveTo(w * 0.24f, h * 0.38f)
                    lineTo(w * 0.50f, h * 0.64f)
                    lineTo(w * 0.76f, h * 0.38f)
                }
                drawPath(chev, color = tint, style = stroke)
            }

            NousIconType.CLOSE -> {
                drawLine(tint, Offset(w * 0.24f, h * 0.24f), Offset(w * 0.76f, h * 0.76f), strokeWidth = strokeW, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.76f, h * 0.24f), Offset(w * 0.24f, h * 0.76f), strokeWidth = strokeW, cap = StrokeCap.Round)
            }


            NousIconType.TOOLS -> {
                // Diagonal wrench beam + jaw & screwdriver shaft
                drawLine(
                    color = tint,
                    start = Offset(w * 0.24f, h * 0.76f),
                    end = Offset(w * 0.68f, h * 0.32f),
                    strokeWidth = strokeW * 1.15f,
                    cap = StrokeCap.Round
                )
                drawArc(
                    color = tint,
                    startAngle = 215f,
                    sweepAngle = 250f,
                    useCenter = false,
                    topLeft = Offset(w * 0.56f, h * 0.14f),
                    size = Size(w * 0.30f, h * 0.30f),
                    style = stroke
                )
                drawLine(
                    color = tint,
                    start = Offset(w * 0.22f, h * 0.24f),
                    end = Offset(w * 0.44f, h * 0.46f),
                    strokeWidth = strokeW,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = tint,
                    start = Offset(w * 0.54f, h * 0.56f),
                    end = Offset(w * 0.76f, h * 0.78f),
                    strokeWidth = strokeW * 1.25f,
                    cap = StrokeCap.Round
                )
            }

            NousIconType.UPDATE -> {
                drawLine(tint, Offset(w * 0.50f, h * 0.16f), Offset(w * 0.50f, h * 0.62f), strokeWidth = strokeW, cap = StrokeCap.Round)
                val down = Path().apply {
                    moveTo(w * 0.32f, h * 0.44f)
                    lineTo(w * 0.50f, h * 0.62f)
                    lineTo(w * 0.68f, h * 0.44f)
                }
                drawPath(down, color = tint, style = stroke)
                drawLine(tint, Offset(w * 0.20f, h * 0.80f), Offset(w * 0.80f, h * 0.80f), strokeWidth = strokeW, cap = StrokeCap.Round)
            }
        }
    }
}

enum class NousExtraIcon {
    BACK,
    STOP,
    CLEAR,
    ADD
}

@Composable
fun NousVectorIcon(
    icon: NousExtraIcon,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 18.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = (w * 0.10f).coerceAtLeast(2f)
        val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (icon) {
            NousExtraIcon.BACK -> {
                val chevron = Path().apply {
                    moveTo(w * 0.62f, h * 0.22f)
                    lineTo(w * 0.32f, h * 0.50f)
                    lineTo(w * 0.62f, h * 0.78f)
                }
                drawPath(chevron, color = tint, style = stroke)
                drawLine(tint, Offset(w * 0.34f, h * 0.50f), Offset(w * 0.80f, h * 0.50f), strokeWidth = sw, cap = StrokeCap.Round)
            }
            NousExtraIcon.STOP -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.26f, h * 0.26f),
                    size = Size(w * 0.48f, h * 0.48f),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
                )
            }
            NousExtraIcon.CLEAR -> {
                drawLine(tint, Offset(w * 0.28f, h * 0.28f), Offset(w * 0.72f, h * 0.72f), strokeWidth = sw, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.72f, h * 0.28f), Offset(w * 0.28f, h * 0.72f), strokeWidth = sw, cap = StrokeCap.Round)
            }
            NousExtraIcon.ADD -> {
                drawLine(tint, Offset(w * 0.50f, h * 0.22f), Offset(w * 0.50f, h * 0.78f), strokeWidth = sw * 1.1f, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.22f, h * 0.50f), Offset(w * 0.78f, h * 0.50f), strokeWidth = sw * 1.1f, cap = StrokeCap.Round)
            }
        }
    }
}

@Composable
fun NousChamferButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accent: Color = LocalNousUi.current.accentColor,
    compact: Boolean = false
) {
    val ui = LocalNousUi.current
    val cut = if (compact) 7.dp else 9.dp
    val hPad = if (compact) 11.dp else 14.dp
    val vPad = if (compact) 6.dp else 8.dp
    val fontSize = ((if (compact) 11f else 12f) * ui.fontScale).sp
    androidx.compose.foundation.layout.Box(
        contentAlignment = androidx.compose.ui.Alignment.Center,
        modifier = modifier
            .androidx_graphics_clip(cut)
            .background(
                if (enabled) Brush.horizontalGradient(
                    listOf(accent.copy(alpha = 0.28f), ui.highlightColor.copy(alpha = 0.92f))
                ) else Brush.horizontalGradient(
                    listOf(ui.bgColor.copy(alpha = 0.45f), ui.bgColor.copy(alpha = 0.45f))
                )
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = hPad, vertical = vPad)
    ) {
        androidx.compose.material3.Text(
            text = label,
            color = if (enabled) ui.textPrimary else ui.textMuted.copy(alpha = 0.5f),
            fontSize = fontSize,
            fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

private fun Modifier.androidx_clip_chamfer(cut: Dp): Modifier = this.then(
    Modifier.androidx_graphics_clip(cut)
)

private fun Modifier.androidx_graphics_clip(cut: Dp): Modifier {
    val chamferShape = object : androidx.compose.ui.graphics.Shape {
        override fun createOutline(
            size: Size,
            layoutDirection: androidx.compose.ui.unit.LayoutDirection,
            density: androidx.compose.ui.unit.Density
        ): androidx.compose.ui.graphics.Outline {
            val c = with(density) { cut.toPx() }.coerceAtMost(minOf(size.width, size.height) * 0.4f)
            val p = Path().apply {
                moveTo(c, 0f)
                lineTo(size.width - c, 0f)
                lineTo(size.width, c)
                lineTo(size.width, size.height - c)
                lineTo(size.width - c, size.height)
                lineTo(c, size.height)
                lineTo(0f, size.height - c)
                lineTo(0f, c)
                close()
            }
            return androidx.compose.ui.graphics.Outline.Generic(p)
        }
    }
    return this.then(Modifier.clip(chamferShape))
}


/**
 * Original NOUS identity mark: the Aether Sigil.
 *
 * Drawn from vector primitives at runtime (no stock icon/font/image dependency).
 * Motion is intentionally low-frequency and confined to the idle welcome state.
 */
/**
 * Original NOUS identity artwork: a luminous Aether Orb.
 *
 * Built from Compose vector primitives at runtime; no stock icon, font or bitmap dependency.
 * Motion is low-frequency and confined to the idle welcome surface.
 */
@Composable
fun NousAetherSigil(
    modifier: Modifier = Modifier,
    size: Dp = 116.dp,
    accent: Color = Color(0xFF58E6F2),
    secondary: Color = Color(0xFFB58CFF),
    animated: Boolean = true
) {
    val motion = androidx.compose.animation.core.rememberInfiniteTransition(label = "nous-aether-orb")
    val motionEnabled = animated && android.animation.ValueAnimator.areAnimatorsEnabled()
    val orbit = if (motionEnabled) {
        val animated by motion.animateFloat(
            initialValue = -24f,
            targetValue = 336f,
            animationSpec = androidx.compose.animation.core.infiniteRepeatable(
                animation = androidx.compose.animation.core.tween(28000, easing = androidx.compose.animation.core.LinearEasing),
                repeatMode = androidx.compose.animation.core.RepeatMode.Restart
            ),
            label = "orb-orbit"
        )
        animated
    } else -24f
    val breathe = if (motionEnabled) {
        val animated by motion.animateFloat(
            initialValue = 0.90f,
            targetValue = 1f,
            animationSpec = androidx.compose.animation.core.infiniteRepeatable(
                animation = androidx.compose.animation.core.tween(3600, easing = androidx.compose.animation.core.FastOutSlowInEasing),
                repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
            ),
            label = "orb-breathe"
        )
        animated
    } else 1f
    // A small phase shift bends the ribbons rather than spinning the whole mark.
    // This creates a living, liquid-glass effect without moving the layout or text.
    val flow = if (motionEnabled) {
        val animated by motion.animateFloat(
            initialValue = -1f,
            targetValue = 1f,
            animationSpec = androidx.compose.animation.core.infiniteRepeatable(
                animation = androidx.compose.animation.core.tween(5200, easing = androidx.compose.animation.core.FastOutSlowInEasing),
                repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
            ),
            label = "orb-flow"
        )
        animated
    } else 0f

    Canvas(modifier = modifier.size(size)) {
        val center = Offset(this.size.width * 0.5f, this.size.height * 0.5f)
        val unit = minOf(this.size.width, this.size.height)
        val radius = unit * 0.355f
        val halo = radius * 1.62f

        // Ambient field and the glass sphere's deep, internally lit body.
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accent.copy(alpha = 0.22f * breathe), secondary.copy(alpha = 0.09f * breathe), Color.Transparent),
                center = center,
                radius = halo
            ),
            radius = halo,
            center = center
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFBDFBFF).copy(alpha = 0.98f), Color(0xFF2D9AB8), Color(0xFF123B60), Color(0xFF071321)),
                center = Offset(center.x - radius * 0.30f, center.y - radius * 0.42f),
                radius = radius * 1.55f
            ),
            radius = radius,
            center = center
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.22f),
            radius = radius,
            center = center,
            style = Stroke(width = unit * 0.007f)
        )

        // A soft glass reflection, offset from the center to suggest depth.
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.36f * breathe), accent.copy(alpha = 0.08f), Color.Transparent),
                center = Offset(center.x - radius * 0.30f, center.y - radius * 0.56f),
                radius = radius * 0.74f
            ),
            topLeft = Offset(center.x - radius * 0.73f, center.y - radius * 0.94f),
            size = androidx.compose.ui.geometry.Size(radius * 1.12f, radius * 0.66f)
        )

        // Two original fluid ribbons flow across the sphere like light moving through liquid glass.
        val upperFlow = Path().apply {
            moveTo(center.x - radius * 0.92f, center.y - radius * 0.10f)
            cubicTo(
                center.x - radius * (0.54f + flow * 0.07f), center.y - radius * (1.02f - flow * 0.035f),
                center.x + radius * (0.16f - flow * 0.06f), center.y - radius * (0.70f + flow * 0.06f),
                center.x + radius * 0.91f, center.y - radius * (0.20f - flow * 0.045f)
            )
        }
        drawPath(
            path = upperFlow,
            brush = Brush.linearGradient(
                listOf(Color.White.copy(alpha = 0.92f), accent.copy(alpha = 0.96f), secondary.copy(alpha = 0.78f), Color.White.copy(alpha = 0.50f)),
                start = Offset(center.x - radius, center.y - radius),
                end = Offset(center.x + radius, center.y + radius * 0.2f)
            ),
            style = Stroke(width = unit * 0.075f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        val lowerFlow = Path().apply {
            moveTo(center.x - radius * 0.88f, center.y + radius * 0.24f)
            cubicTo(
                center.x - radius * (0.28f - flow * 0.055f), center.y - radius * (0.20f + flow * 0.04f),
                center.x + radius * (0.16f + flow * 0.065f), center.y + radius * (1.00f - flow * 0.035f),
                center.x + radius * 0.90f, center.y + radius * (0.12f + flow * 0.05f)
            )
        }
        drawPath(
            path = lowerFlow,
            brush = Brush.linearGradient(
                listOf(secondary.copy(alpha = 0.62f), accent.copy(alpha = 0.96f), Color.White.copy(alpha = 0.82f), accent.copy(alpha = 0.36f)),
                start = Offset(center.x - radius, center.y + radius),
                end = Offset(center.x + radius, center.y - radius * 0.1f)
            ),
            style = Stroke(width = unit * 0.095f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        val innerGlint = Path().apply {
            moveTo(center.x - radius * 0.58f, center.y + radius * 0.03f)
            cubicTo(center.x - radius * 0.08f, center.y - radius * 0.38f, center.x + radius * 0.28f, center.y + radius * 0.56f, center.x + radius * 0.63f, center.y + radius * 0.06f)
        }
        drawPath(
            path = innerGlint,
            color = Color.White.copy(alpha = 0.62f * breathe),
            style = Stroke(width = unit * 0.009f, cap = StrokeCap.Round)
        )

        // A slow, partial outer orbit and three small glints provide the signature sparkle.
        drawArc(
            brush = Brush.sweepGradient(
                listOf(accent.copy(alpha = 0.04f), accent.copy(alpha = 0.90f), Color.White.copy(alpha = 0.86f), secondary.copy(alpha = 0.22f), accent.copy(alpha = 0.04f)),
                center
            ),
            startAngle = orbit,
            sweepAngle = 246f,
            useCenter = false,
            topLeft = Offset(center.x - radius * 1.18f, center.y - radius * 1.18f),
            size = androidx.compose.ui.geometry.Size(radius * 2.36f, radius * 2.36f),
            style = Stroke(width = unit * 0.014f, cap = StrokeCap.Round)
        )
        val sparkAngles = listOf(orbit + 22f, orbit + 151f, orbit + 260f)
        sparkAngles.forEachIndexed { index, angle ->
            val radians = Math.toRadians(angle.toDouble())
            val distance = radius * if (index == 1) 1.24f else 1.10f
            val point = Offset(
                center.x + kotlin.math.cos(radians).toFloat() * distance,
                center.y + kotlin.math.sin(radians).toFloat() * distance
            )
            val dot = unit * if (index == 1) 0.020f else 0.014f
            drawCircle(
                color = if (index == 1) Color.White.copy(alpha = 0.90f * breathe) else accent.copy(alpha = 0.82f * breathe),
                radius = dot,
                center = point
            )
            drawLine(Color.White.copy(alpha = 0.40f * breathe), Offset(point.x - dot * 1.9f, point.y), Offset(point.x + dot * 1.9f, point.y), unit * 0.004f, cap = StrokeCap.Round)
            drawLine(Color.White.copy(alpha = 0.40f * breathe), Offset(point.x, point.y - dot * 1.9f), Offset(point.x, point.y + dot * 1.9f), unit * 0.004f, cap = StrokeCap.Round)
        }
    }
}

enum class NousOriginalGlyphType { CHAT, TASKS, SEARCH, MORE }

/** A small original glyph family for NOUS navigation; not a Material/Lucide icon wrapper. */
@Composable
fun NousOriginalGlyph(
    type: NousOriginalGlyphType,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 21.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = (w * 0.085f).coerceAtLeast(1.6f)
        val line = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (type) {
            NousOriginalGlyphType.CHAT -> {
                val shell = Path().apply {
                    moveTo(w * 0.18f, h * 0.24f)
                    cubicTo(w * 0.18f, h * 0.14f, w * 0.30f, h * 0.10f, w * 0.42f, h * 0.10f)
                    lineTo(w * 0.72f, h * 0.10f)
                    cubicTo(w * 0.84f, h * 0.10f, w * 0.90f, h * 0.22f, w * 0.90f, h * 0.34f)
                    lineTo(w * 0.90f, h * 0.58f)
                    cubicTo(w * 0.90f, h * 0.72f, w * 0.80f, h * 0.80f, w * 0.66f, h * 0.80f)
                    lineTo(w * 0.40f, h * 0.80f)
                    lineTo(w * 0.22f, h * 0.94f)
                    lineTo(w * 0.27f, h * 0.76f)
                    cubicTo(w * 0.18f, h * 0.70f, w * 0.12f, h * 0.62f, w * 0.12f, h * 0.48f)
                    close()
                }
                drawPath(shell, tint, style = line)
                drawCircle(tint, w * 0.045f, Offset(w * 0.38f, h * 0.46f))
                drawCircle(tint, w * 0.045f, Offset(w * 0.55f, h * 0.46f))
                drawCircle(tint, w * 0.045f, Offset(w * 0.72f, h * 0.46f))
            }
            NousOriginalGlyphType.TASKS -> {
                val spine = Path().apply {
                    moveTo(w * 0.24f, h * 0.18f)
                    cubicTo(w * 0.10f, h * 0.32f, w * 0.10f, h * 0.68f, w * 0.24f, h * 0.82f)
                    moveTo(w * 0.76f, h * 0.18f)
                    cubicTo(w * 0.90f, h * 0.32f, w * 0.90f, h * 0.68f, w * 0.76f, h * 0.82f)
                }
                drawPath(spine, tint.copy(alpha = 0.72f), style = line)
                listOf(0.30f, 0.50f, 0.70f).forEachIndexed { i, y ->
                    val x = if (i == 1) 0.50f else 0.46f
                    drawCircle(tint, w * 0.075f, Offset(w * x, h * y))
                    drawLine(tint, Offset(w * 0.60f, h * y), Offset(w * 0.78f, h * y), sw, cap = StrokeCap.Round)
                }
            }
            NousOriginalGlyphType.SEARCH -> {
                drawArc(tint, 38f, 286f, false, Offset(w * 0.12f, h * 0.10f), androidx.compose.ui.geometry.Size(w * 0.68f, h * 0.68f), style = line)
                drawLine(tint, Offset(w * 0.68f, h * 0.68f), Offset(w * 0.90f, h * 0.90f), sw * 1.35f, cap = StrokeCap.Round)
                drawCircle(tint.copy(alpha = 0.82f), w * 0.055f, Offset(w * 0.42f, h * 0.43f))
            }
            NousOriginalGlyphType.MORE -> {
                val centers = listOf(Offset(w * 0.22f, h * 0.50f), Offset(w * 0.50f, h * 0.50f), Offset(w * 0.78f, h * 0.50f))
                drawLine(tint.copy(alpha = 0.52f), centers.first(), centers.last(), sw, cap = StrokeCap.Round)
                centers.forEachIndexed { i, point -> drawCircle(if (i == 1) tint else tint.copy(alpha = 0.76f), w * if (i == 1) 0.095f else 0.075f, point) }
            }
        }
    }
}
